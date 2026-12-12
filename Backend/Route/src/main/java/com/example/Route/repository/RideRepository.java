
package com.example.Route.repository;

import com.example.Route.RideStatus;
import com.example.Route.BookingStatus;
import com.example.Route.entity.Ride;
import com.example.Route.entity.User;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RideRepository extends JpaRepository<Ride, Long> {

    // Find all rides created by a particular driver
    List<Ride> findByDriver(User driver);

    // Find rides using driver ID
    List<Ride> findByDriverId(Long driverId);

    // Find rides according to their status
    List<Ride> findByStatus(RideStatus status);

    // Find scheduled rides
    List<Ride> findByStatusAndDepartureTimeAfter(
            RideStatus status,
            LocalDateTime departureTime
    );

    // Find rides created by a driver with a particular status
    List<Ride> findByDriverIdAndStatus(
            Long driverId,
            RideStatus status
    );

    // Find rides with available seats
    List<Ride> findByAvailableSeatsGreaterThan(Integer seats);

    // Lock a ride row during booking confirmation
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Ride r WHERE r.id = :rideId")
    Optional<Ride> findByIdForUpdate(
            @Param("rideId") Long rideId
    );

    // Passenger public ride search
    // Pending booking requests do not hide a ride.
    // A confirmed booking makes the ride unavailable.
    // Distance and base fare must be calculated.
    @Query("""
            SELECT r
            FROM Ride r
            WHERE r.status = :status
            AND r.availableSeats > 0
            AND r.departureTime > :currentTime
            AND r.distanceKm IS NOT NULL
            AND r.distanceKm > 0
            AND r.baseFare IS NOT NULL
            AND r.baseFare > 0
            AND NOT EXISTS (
                SELECT b.id
                FROM Booking b
                WHERE b.ride = r
                AND b.status = :confirmedStatus
            )
            ORDER BY r.departureTime ASC
            """)
    List<Ride> findAvailableRidesForPassengers(
            @Param("status") RideStatus status,
            @Param("confirmedStatus") BookingStatus confirmedStatus,
            @Param("currentTime") LocalDateTime currentTime
    );
}
