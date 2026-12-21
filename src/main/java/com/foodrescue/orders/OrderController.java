package com.foodrescue.orders;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('VOLUNTEER', 'ADMIN')")
    public ResponseEntity<List<Order>> getAvailable() {
        return ResponseEntity.ok(orderService.listAvailable());
    }

    @GetMapping("/my-deliveries")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ResponseEntity<List<Order>> getMyDeliveries(Authentication auth) {
        return ResponseEntity.ok(orderService.listByVolunteer(auth.getName()));
    }

    @GetMapping
    public ResponseEntity<List<Order>> getMyOrders(Authentication auth) {
        return ResponseEntity.ok(orderService.listVisibleOrders(auth.getName()));
    }

    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ResponseEntity<Order> acceptOrder(@PathVariable Long id,
                                                   Authentication auth,
                                                   @RequestParam(required = false) Long beneficiaryId) {
        return ResponseEntity.ok(orderService.acceptOrder(id, auth.getName(), beneficiaryId));
    }

    @PostMapping("/{id}/pickup")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ResponseEntity<Order> startDelivery(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(orderService.startDelivery(id, auth.getName()));
    }

    @PostMapping("/{id}/deliver")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ResponseEntity<Order> completeDelivery(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(orderService.completeDelivery(id, auth.getName()));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Order> cancelOrder(@PathVariable Long id,
                                                   Authentication auth,
                                                   @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        return ResponseEntity.ok(orderService.cancelOrder(id, auth.getName(), reason));
    }
}
