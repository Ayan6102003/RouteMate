
package com.example.Route.entity;

import com.example.Route.VehicleType;
import com.example.Route.VehicleVerificationStatus;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "vehicles",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_vehicle_registration",
                        columnNames = "registration_number"
                )
        },
        indexes = {
                @Index(
                        name = "idx_vehicle_driver",
                        columnList = "driver_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Driver who owns this vehicle
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "driver_id", nullable = false)
    @ToString.Exclude
    private User driver;

    // Only bikes are supported
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false)
    private VehicleType vehicleType;

    // Vehicle registration number
    @NotBlank
    @Size(max = 30)
    @Column(
            name = "registration_number",
            nullable = false,
            length = 30
    )
    private String registrationNumber;

    @Size(max = 100)
    @Column(length = 100)
    private String manufacturer;

    @Size(max = 100)
    @Column(length = 100)
    private String model;

    @Size(max = 50)
    @Column(length = 50)
    private String color;

    // Admin verification status
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    private VehicleVerificationStatus verificationStatus =
            VehicleVerificationStatus.PENDING;

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (verificationStatus == null) {
            verificationStatus = VehicleVerificationStatus.PENDING;
        }
    }
}
