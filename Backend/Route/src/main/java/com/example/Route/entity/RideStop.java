package com.example.Route.entity;

import com.example.Route.StopType;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import lombok.*;

@Entity
@Table(
        name = "ride_stops",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_ride_stop_order",
                        columnNames = {"ride_id", "stop_order"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class RideStop {

    // Primary Key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // Relationship with Ride
    // Multiple stops can belong to one ride
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ride_id", nullable = false)
    @ToString.Exclude
    private Ride ride;


    // Stop Location Name
    @NotBlank(message = "Location name is required")
    @Column(nullable = false)
    private String locationName;


    // Geographic Coordinates
    @NotNull(message = "Latitude is required")
    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    @Column(nullable = false)
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    @Column(nullable = false)
    private Double longitude;


    // Sequence of the stop in the journey
    @NotNull
    @Min(1)
    @Column(name = "stop_order", nullable = false)
    private Integer stopOrder;


    // Pickup or Drop-off
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StopType stopType;

}
