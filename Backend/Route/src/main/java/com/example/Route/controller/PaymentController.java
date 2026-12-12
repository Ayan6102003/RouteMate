
package com.example.Route.controller;

import com.example.Route.PaymentStatus;
import com.example.Route.entity.Payment;
import com.example.Route.service.CurrentUserService;
import com.example.Route.service.PaymentService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final CurrentUserService currentUserService;

    public PaymentController(
            PaymentService paymentService,
            CurrentUserService currentUserService) {

        this.paymentService = paymentService;
        this.currentUserService = currentUserService;
    }

    // Get all payment records - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {

        return ResponseEntity.ok(
                paymentService.getAllPayments()
        );
    }

    // Get payment by ID - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{paymentId}")
    public ResponseEntity<Payment> getPaymentById(
            @PathVariable Long paymentId) {

        return ResponseEntity.ok(
                paymentService.getPaymentById(paymentId)
        );
    }

    // Get payments associated with a booking
    @PreAuthorize("hasAnyRole('PASSENGER', 'DRIVER', 'ADMIN')")
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<Payment>> getPaymentsByBooking(
            @PathVariable Long bookingId) {

        Long currentUserId =
                currentUserService.getCurrentUserId();

        String currentUserRole =
                currentUserService.getCurrentUserRole();

        return ResponseEntity.ok(
                paymentService.getPaymentsByBooking(
                        bookingId,
                        currentUserId,
                        currentUserRole
                )
        );
    }

    // Get payments by status - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Payment>> getPaymentsByStatus(
            @PathVariable PaymentStatus status) {

        return ResponseEntity.ok(
                paymentService.getPaymentsByStatus(status)
        );
    }

    // Find payment by gateway order ID - ADMIN only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/gateway-order/{orderId}")
    public ResponseEntity<Payment> getPaymentByGatewayOrderId(
            @PathVariable String orderId) {

        return ResponseEntity.ok(
                paymentService.getPaymentByGatewayOrderId(orderId)
        );
    }
}
