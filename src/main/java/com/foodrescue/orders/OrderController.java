package com.foodrescue.orders;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody CreateOrderRequest request) {
        Order created = orderService.createOrder(
                request.getMealId(),
                request.getBeneficiaryId(),
                request.getPortions()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public ResponseEntity<List<Order>> getOrdersByBeneficiary(@PathVariable Long beneficiaryId) {
        return ResponseEntity.ok(orderService.getOrdersByBeneficiary(beneficiaryId));
    }

    @GetMapping("/volunteer/{volunteerId}")
    public ResponseEntity<List<Order>> getOrdersByVolunteer(@PathVariable Long volunteerId) {
        return ResponseEntity.ok(orderService.getOrdersByVolunteer(volunteerId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable OrderStatus status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    @PatchMapping("/{id}/pickup")
    public ResponseEntity<Order> pickupOrder(@PathVariable Long id, @RequestBody PickupRequest request) {
        return ResponseEntity.ok(orderService.pickupOrder(id, request.getVolunteerId()));
    }

    @PatchMapping("/{id}/deliver")
    public ResponseEntity<Order> deliverOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.deliverOrder(id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Order> cancelOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.cancelOrder(id));
    }

    public static class CreateOrderRequest {
        private Long mealId;
        private Long beneficiaryId;
        private Integer portions;

        public Long getMealId() {
            return mealId;
        }

        public void setMealId(Long mealId) {
            this.mealId = mealId;
        }

        public Long getBeneficiaryId() {
            return beneficiaryId;
        }

        public void setBeneficiaryId(Long beneficiaryId) {
            this.beneficiaryId = beneficiaryId;
        }

        public Integer getPortions() {
            return portions;
        }

        public void setPortions(Integer portions) {
            this.portions = portions;
        }
    }

    public static class PickupRequest {
        private Long volunteerId;

        public Long getVolunteerId() {
            return volunteerId;
        }

        public void setVolunteerId(Long volunteerId) {
            this.volunteerId = volunteerId;
        }
    }
}
