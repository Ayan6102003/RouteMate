
package com.example.Route.entity;

import com.example.Route.BookingStatus;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Booking {

    // Primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Passenger who requests the booking
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "passenger_id", nullable = false)
    @ToString.Exclude
    private User passenger;

    // Ride for which the passenger is requesting a seat
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ride_id", nullable = false)
    @ToString.Exclude
    private Ride ride;

    // Exactly one passenger seat per booking
    @Builder.Default
    @NotNull
    @Min(1)
    @Max(1)
    @Column(name = "seats_booked", nullable = false)
    private Integer seatsBooked = 1;

    // Base fare recorded when the passenger submits the request
    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 8, fraction = 2)
    @Column(
            name = "base_fare_at_request",
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal baseFareAtRequest;

    // Optional extra amount offered by the passenger
    @Builder.Default
    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 8, fraction = 2)
    @Column(
            name = "extra_offer",
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal extraOffer = BigDecimal.ZERO;

    // Final fare fixed when the driver accepts the request
    @DecimalMin("0.01")
    @Digits(integer = 8, fraction = 2)
    @Column(
            name = "final_fare",
            precision = 10,
            scale = 2
    )
    private BigDecimal finalFare;

    // Current booking status
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    // Hashed OTP used by the driver to start the ride
    @Column(name = "start_otp_hash")
    private String startOtpHash;

    // OTP expiry time
    @Column(name = "start_otp_expires_at")
    private LocalDateTime startOtpExpiresAt;

    // Time when OTP was successfully verified
    @Column(name = "start_otp_used_at")
    private LocalDateTime startOtpUsedAt;

    // Booking creation time
    @Builder.Default
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt = LocalDateTime.now();

    // Last update time
    @Builder.Default
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Automatically set values before inserting a record
    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;

        if (status == null) {
            status = BookingStatus.PENDING;
        }

        if (seatsBooked == null) {
            seatsBooked = 1;
        }

        if (extraOffer == null) {
            extraOffer = BigDecimal.ZERO;
        }
    }

    // Automatically update timestamp when record changes
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
