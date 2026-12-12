
package com.example.Route.entity;

import com.example.Route.RideStatus;
import java.util.List;
import java.util.ArrayList;
import java.math.BigDecimal;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "rides")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Ride {

    // Primary Key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // Driver Relationship
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "driver_id", nullable = false)
    @ToString.Exclude
    private User driver;


    // Source Location
    @NotBlank
    @Column(nullable = false)
    private String source;

    @NotNull
    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    @Column(nullable = false)
    private Double sourceLatitude;

    @NotNull
    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    @Column(nullable = false)
    private Double sourceLongitude;


    // Destination Location
    @NotBlank
    @Column(nullable = false)
    private String destination;

    @NotNull
    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    @Column(nullable = false)
    private Double destinationLatitude;

    @NotNull
    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    @Column(nullable = false)
    private Double destinationLongitude;


    // Journey Date and Time
    @NotNull
    @Column(nullable = false)
    private LocalDateTime departureTime;


    // Seat Management - One Passenger Only
    @Builder.Default
    @NotNull
    @Min(1)
    @Max(1)
    @Column(nullable = false)
    private Integer totalSeats = 1;

    @Builder.Default
    @NotNull
    @Min(0)
    @Max(1)
    @Column(nullable = false)
    private Integer availableSeats = 1;


    // Route Geometry
    @Column(columnDefinition = "TEXT")
    private String routeGeometry;


    // Route Distance (calculated by backend)
    @Column(precision = 10, scale = 2)
    private BigDecimal distanceKm;


    // Base Fare (calculated by backend)
    @Column(precision = 10, scale = 2)
    private BigDecimal baseFare;


    // Ride Status
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RideStatus status = RideStatus.SCHEDULED;


    // Timestamps
    @Builder.Default
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();


    // Relationship with intermediate stops
    @OneToMany(
            mappedBy = "ride",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @Builder.Default
    @ToString.Exclude
    private List<RideStop> stops = new ArrayList<>();


    // Optimistic Locking
    @Version
    private Long version;


    // Lifecycle Methods
    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;

        if (status == null) {
            status = RideStatus.SCHEDULED;
        }

        totalSeats = 1;

        if (availableSeats == null) {
            availableSeats = 1;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }


    // Stop Management
    public void addStop(RideStop stop) {
        stops.add(stop);
        stop.setRide(this);
    }

    public void removeStop(RideStop stop) {
        stops.remove(stop);
        stop.setRide(null);
    }
}
