
package com.example.Route.repository;

import com.example.Route.PaymentStatus;
import com.example.Route.entity.Payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // Find all payments associated with a booking
    List<Payment> findByBookingId(Long bookingId);

    // Find payments according to their status
    List<Payment> findByPaymentStatus(PaymentStatus paymentStatus);

    // Find a payment using gateway order ID
    Optional<Payment> findByGatewayOrderId(String gatewayOrderId);

    // Find a payment using gateway transaction ID
    Optional<Payment> findByGatewayTransactionId(
            String gatewayTransactionId
    );

    // Check whether a gateway order ID already exists
    boolean existsByGatewayOrderId(String gatewayOrderId);

    // Find successful payments for a particular booking
    List<Payment> findByBookingIdAndPaymentStatus(
            Long bookingId,
            PaymentStatus paymentStatus
    );
}
