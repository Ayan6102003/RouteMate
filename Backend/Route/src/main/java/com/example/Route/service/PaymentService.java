
package com.example.Route.service;

import com.example.Route.PaymentStatus;
import com.example.Route.Role;
import com.example.Route.entity.Booking;
import com.example.Route.entity.Payment;
import com.example.Route.repository.BookingRepository;
import com.example.Route.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository) {

        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }

    // Get all payment records - ADMIN
    @Transactional(readOnly = true)
    public List<Payment> getAllPayments() {

        return paymentRepository.findAll();
    }

    // Get payment by ID - ADMIN
    @Transactional(readOnly = true)
    public Payment getPaymentById(Long paymentId) {

        if (paymentId == null) {
            throw new IllegalArgumentException(
                    "Payment ID is required");
        }

        return paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));
    }

    // Get payments associated with a booking
    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByBooking(
            Long bookingId,
            Long currentUserId,
            String currentUserRole) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        boolean authorized = false;

        if (Role.ADMIN.name().equals(currentUserRole)) {

            authorized = true;

        } else if (Role.PASSENGER.name().equals(currentUserRole)) {

            authorized = booking.getPassenger().getId()
                    .equals(currentUserId);

        } else if (Role.DRIVER.name().equals(currentUserRole)) {

            authorized = booking.getRide().getDriver().getId()
                    .equals(currentUserId);
        }

        if (!authorized) {
            throw new RuntimeException(
                    "You are not authorized to view these payments");
        }

        return paymentRepository.findByBookingId(bookingId);
    }

    // Get payments by status - ADMIN
    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByStatus(
            PaymentStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Payment status is required");
        }

        return paymentRepository.findByPaymentStatus(status);
    }

    // Find payment using gateway order ID - ADMIN
    @Transactional(readOnly = true)
    public Payment getPaymentByGatewayOrderId(String orderId) {

        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException(
                    "Gateway order ID is required");
        }

        return paymentRepository.findByGatewayOrderId(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Payment order not found"));
    }
}
