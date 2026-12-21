package com.foodrescue.events;

import com.foodrescue.auth.User;
import com.foodrescue.common.realtime.RealTimeStreamController;
import com.foodrescue.donors.DonorProfile;
import com.foodrescue.meals.Meal;
import com.foodrescue.notifications.NotificationRepository;
import com.foodrescue.routing.VolunteerMatchingContext;
import com.foodrescue.routing.VolunteerProfile;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MealObserverTest {

    @Test
    void shouldNotifyMatchedVolunteersOnMealCreatedEvent() {
        VolunteerMatchingContext context = mock(VolunteerMatchingContext.class);
        NotificationRepository notifRepo = mock(NotificationRepository.class);
        RealTimeStreamController stream = mock(RealTimeStreamController.class);

        User volUser = new User();
        volUser.setEmail("vol@test.com");
        VolunteerProfile vp = new VolunteerProfile();
        vp.setUser(volUser);

        when(context.matchVolunteers(eq("NEAREST"), anyDouble(), anyDouble())).thenReturn(List.of(vp));

        DonorProfile donor = new DonorProfile();
        donor.setBusinessName("Al-Baik Surplus");
        donor.setLatitude(21.42);
        donor.setLongitude(39.82);

        Meal meal = new Meal();
        meal.setDonor(donor);
        meal.setTitle("Chicken Meals");
        meal.setQuantity(10);

        MealNotificationObserver observer = new MealNotificationObserver(context, notifRepo, stream);
        observer.onMealCreated(new MealCreatedEvent(this, meal, 1L, "NEAREST"));

        verify(notifRepo, times(1)).save(any());
        verify(stream).sendTo(eq("vol@test.com"), eq("MEAL_CREATED"), anyMap());
    }
}
