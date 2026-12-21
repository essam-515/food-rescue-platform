package com.foodrescue.orders;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodrescue.auth.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:access;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class OrderAccessIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private UserRepository users;

    private String registration(String name, String role) throws Exception {
        return json.writeValueAsString(Map.of(
                "fullName", name, "role", role, "email", name + "@example.test",
                "password", "sample-only", "organizationName", name));
    }

    private record Account(long id, String authorization) {}

    private Account register(String name, String role) throws Exception {
        String result = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registration(name, role)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        JsonNode data = json.readTree(result);
        return new Account(data.get("userId").asLong(), "Bearer " + data.get("token").asText());
    }

    @Test
    void publicRegistrationCannotCreateAdministrators() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registration("manager", "ADMIN")))
                .andExpect(status().isForbidden());
        assertFalse(users.existsByEmail("manager@example.test"));
    }

    @Test
    void anonymousVisitorsCannotSubscribeToPrivateUpdates() throws Exception {
        mvc.perform(get("/api/stream/events")).andExpect(status().isForbidden());
    }

    @Test
    void onlyAssignedAccountsCanReadOrChangeTheDelivery() throws Exception {
        Account donor = register("kitchen", "DONOR");
        Account driver = register("driver", "VOLUNTEER");
        Account otherDriver = register("other-driver", "VOLUNTEER");
        Account recipient = register("recipient", "BENEFICIARY");
        Account otherRecipient = register("other-recipient", "BENEFICIARY");

        String meal = json.writeValueAsString(Map.of("title", "Dinner", "description", "Rice",
                "quantity", 15, "expiresAt", Instant.now().plusSeconds(3600).toString()));
        mvc.perform(post("/api/meals").header("Authorization", donor.authorization())
                        .contentType(MediaType.APPLICATION_JSON).content(meal))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.donor.user").doesNotExist());

        String available = mvc.perform(get("/api/orders/available").header("Authorization", driver.authorization()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String order = "/api/orders/" + json.readTree(available).get(0).get("id").asLong();
        mvc.perform(get("/api/orders/available").header("Authorization", otherRecipient.authorization()))
                .andExpect(status().isForbidden());
        mvc.perform(post(order + "/accept").header("Authorization", driver.authorization()))
                .andExpect(status().isBadRequest());
        mvc.perform(post(order + "/accept").param("beneficiaryId", Long.toString(donor.id()))
                        .header("Authorization", driver.authorization()))
                .andExpect(status().isBadRequest());
        mvc.perform(post(order + "/accept").param("beneficiaryId", Long.toString(recipient.id()))
                        .header("Authorization", driver.authorization()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("RESERVED"));

        mvc.perform(get("/api/orders").header("Authorization", otherRecipient.authorization()))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mvc.perform(post(order + "/cancel").header("Authorization", otherRecipient.authorization()))
                .andExpect(status().isForbidden());
        mvc.perform(post(order + "/pickup").header("Authorization", otherDriver.authorization()))
                .andExpect(status().isForbidden());
        mvc.perform(post(order + "/pickup").header("Authorization", driver.authorization()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("IN_DELIVERY"));
        mvc.perform(post(order + "/deliver").header("Authorization", otherDriver.authorization()))
                .andExpect(status().isForbidden());
        mvc.perform(post(order + "/deliver").header("Authorization", driver.authorization()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DELIVERED"));
        mvc.perform(get("/api/orders").header("Authorization", recipient.authorization()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("DELIVERED"))
                .andExpect(jsonPath("$..passwordHash").isEmpty())
                .andExpect(jsonPath("$..email").isEmpty());
    }
}
