package com.foodrescue.events;

import com.foodrescue.common.realtime.RealTimeStreamController;
import com.foodrescue.notifications.Notification;
import com.foodrescue.notifications.NotificationRepository;
import com.foodrescue.routing.VolunteerMatchingContext;
import com.foodrescue.routing.VolunteerProfile;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class MealNotificationObserver {

    private final VolunteerMatchingContext matchingContext;
    private final NotificationRepository notificationRepo;
    private final RealTimeStreamController streamController;

    public MealNotificationObserver(VolunteerMatchingContext matchingContext,
                                    NotificationRepository notificationRepo,
                                    RealTimeStreamController streamController) {
        this.matchingContext = matchingContext;
        this.notificationRepo = notificationRepo;
        this.streamController = streamController;
    }

    @Async
    @TransactionalEventListener
    public void onMealCreated(MealCreatedEvent event) {
        var meal = event.getMeal();
        List<VolunteerProfile> matched = matchingContext.matchVolunteers(
                event.getMatchingStrategy(),
                meal.getDonor().getLatitude(),
                meal.getDonor().getLongitude()
        );

        for (VolunteerProfile volunteer : matched) {
            Notification n = new Notification();
            n.setRecipient(volunteer.getUser());
            n.setTitle(meal.getTitle());
            n.setMessage(String.format("Donor %s posted %d portions. Order #%d is AVAILABLE.",
                    meal.getDonor().getBusinessName(), meal.getQuantity(), event.getOrderId()));
            notificationRepo.save(n);
            streamController.sendTo(volunteer.getUser().getEmail(), "MEAL_CREATED", Map.of(
                    "orderId", event.getOrderId(),
                    "mealTitle", meal.getTitle(),
                    "quantity", meal.getQuantity(),
                    "donor", meal.getDonor().getBusinessName()
            ));
        }
    }

    @Async
    @TransactionalEventListener
    public void onOrderStateChanged(OrderStateChangedEvent event) {
        Map<String, Object> update = Map.of(
                "orderId", event.orderId(),
                "previousStatus", event.previousStatus().name(),
                "newStatus", event.newStatus().name()
        );
        for (String email : event.recipients()) {
            streamController.sendTo(email, "ORDER_STATE_CHANGED", update);
        }
    }
}
