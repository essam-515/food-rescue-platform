package com.foodrescue.orders;

import com.foodrescue.auth.Role;
import com.foodrescue.auth.User;
import com.foodrescue.auth.UserRepository;
import com.foodrescue.common.exception.BusinessException;
import com.foodrescue.common.exception.ResourceNotFoundException;
import com.foodrescue.events.OrderStateChangedEvent;
import com.foodrescue.orders.OrderStateFactory;
import com.foodrescue.routing.VolunteerProfile;
import com.foodrescue.routing.VolunteerRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepo;
    private final VolunteerRepository volunteerRepo;
    private final UserRepository userRepo;
    private final ApplicationEventPublisher eventPublisher;

    public OrderService(OrderRepository orderRepo,
                        VolunteerRepository volunteerRepo,
                        UserRepository userRepo,
                        ApplicationEventPublisher eventPublisher) {
        this.orderRepo = orderRepo;
        this.volunteerRepo = volunteerRepo;
        this.userRepo = userRepo;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Order acceptOrder(Long orderId, String volunteerEmail, Long beneficiaryId) {
        Order order = findOrder(orderId);
        VolunteerProfile volunteer = volunteerRepo.findByUserEmail(volunteerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Volunteer not found: " + volunteerEmail));
        if (!order.getMeal().getExpiresAt().isAfter(java.time.Instant.now()))
            throw new BusinessException("This meal has expired.");
        if (!volunteer.isAvailable()) throw new BusinessException("Volunteer is unavailable.");
        if (beneficiaryId == null) {
            throw new BusinessException("A beneficiary ID is required.");
        }
        User beneficiary = userRepo.findById(beneficiaryId)
                .filter(user -> user.isActive() && user.getRole() == Role.BENEFICIARY)
                .orElseThrow(() -> new BusinessException("Invalid beneficiary ID."));

        OrderStatus prev = order.getStatus();
        OrderStateFactory.from(prev).reserve(order, volunteer, beneficiary);
        return saveChange(order, prev);
    }

    @Transactional
    public Order startDelivery(Long orderId, String actorEmail) {
        Order order = findAssignedOrder(orderId, actorEmail);
        OrderStatus prev = order.getStatus();
        OrderStateFactory.from(prev).startDelivery(order);
        return saveChange(order, prev);
    }

    @Transactional
    public Order completeDelivery(Long orderId, String actorEmail) {
        Order order = findAssignedOrder(orderId, actorEmail);
        OrderStatus prev = order.getStatus();
        OrderStateFactory.from(prev).completeDelivery(order);
        return saveChange(order, prev);
    }

    @Transactional
    public Order cancelOrder(Long orderId, String actorEmail, String reason) {
        Order order = findOrder(orderId);
        if (reason != null && reason.length() > 300) throw new BusinessException("Cancellation reason is too long.");
        User actor = activeUser(actorEmail);
        if (actor.getRole() != Role.ADMIN && !order.participants().contains(actorEmail)) {
            throw new AccessDeniedException("This order belongs to a different account.");
        }
        OrderStatus prev = order.getStatus();
        OrderStateFactory.from(prev).cancel(order, reason != null ? reason : "Cancelled by user");
        return saveChange(order, prev);
    }

    public List<Order> listAvailable() {
        return orderRepo.findByStatusOrderByIdDesc(OrderStatus.AVAILABLE).stream()
                .filter(o -> o.getMeal().getExpiresAt().isAfter(java.time.Instant.now())).toList();
    }

    public List<Order> listVisibleOrders(String email) {
        return switch (activeUser(email).getRole()) {
            case BENEFICIARY -> orderRepo.findByBeneficiaryEmailOrderByIdDesc(email);
            case VOLUNTEER -> listByVolunteer(email);
            case DONOR -> orderRepo.findByMealDonorUserEmailOrderByIdDesc(email);
            case ADMIN -> orderRepo.findAll();
        };
    }

    public List<Order> listByVolunteer(String email) {
        return orderRepo.findByVolunteerUserEmailOrderByIdDesc(email);
    }

    private User activeUser(String email) {
        return userRepo.findByEmail(email).filter(User::isActive)
                .orElseThrow(() -> new AccessDeniedException("An active account is required."));
    }

    private Order findAssignedOrder(Long id, String email) {
        Order order = findOrder(id);
        if (order.getVolunteer() == null || !email.equals(order.getVolunteer().getUser().getEmail())) {
            throw new AccessDeniedException("Only the assigned volunteer can update delivery.");
        }
        return order;
    }

    private Order saveChange(Order order, OrderStatus previous) {
        Order saved = orderRepo.save(order);
        eventPublisher.publishEvent(new OrderStateChangedEvent(
                saved.getId(), previous, saved.getStatus(), saved.participants()));
        return saved;
    }

    private Order findOrder(Long id) {
        return orderRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }
}
