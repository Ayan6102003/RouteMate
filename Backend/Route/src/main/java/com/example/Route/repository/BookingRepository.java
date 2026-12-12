
package com.example.Route.repository;

import com.example.Route.BookingStatus;
import com.example.Route.entity.Booking;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Find all bookings made by a passenger
    List<Booking> findByPassengerId(Long passengerId);

    // Find all bookings associated with a particular ride
    List<Booking> findByRideId(Long rideId);

    // Find bookings by their status
    List<Booking> findByStatus(BookingStatus status);

    // Find bookings made by a passenger with a particular status
    List<Booking> findByPassengerIdAndStatus(
            Long passengerId,
            BookingStatus status
    );

    // Find bookings for a ride with a particular status
    List<Booking> findByRideIdAndStatus(
            Long rideId,
            BookingStatus status
    );

    // Find a specific booking belonging to a passenger
    Optional<Booking> findByIdAndPassengerId(
            Long bookingId,
            Long passengerId
    );

    // Check whether a passenger has already booked a particular ride
    boolean existsByPassengerIdAndRideId(
            Long passengerId,
            Long rideId
    );

    // Get pending requests ordered by highest extra offer first,
    // then by earliest request time
    List<Booking> findByRideIdAndStatusOrderByExtraOfferDescCreatedAtAsc(
            Long rideId,
            BookingStatus status
    );

    // Find pending requests for a ride
    List<Booking> findByRideIdAndStatusOrderByCreatedAtAsc(
            Long rideId,
            BookingStatus status
    );

    // Check whether a ride already has a confirmed booking
    boolean existsByRideIdAndStatus(
            Long rideId,
            BookingStatus status
    );

    // Find a passenger's booking for a particular ride and status
    Optional<Booking> findByPassengerIdAndRideIdAndStatus(
            Long passengerId,
            Long rideId,
            BookingStatus status
    );

    // Lock a booking row while processing confirmation or rejection
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :bookingId")
    Optional<Booking> findByIdForUpdate(
            @Param("bookingId") Long bookingId
    );
}
