
package com.example.Route.controller;

import com.example.Route.dto.BookingResponse;
import com.example.Route.dto.RideStopResponse;
import com.example.Route.entity.Booking;
import com.example.Route.entity.RideStop;
import com.example.Route.entity.User;
import com.example.Route.entity.Ride;
import com.example.Route.service.BookingService;
import com.example.Route.service.CurrentUserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final CurrentUserService currentUserService;

    public BookingController(
            BookingService bookingService,
            CurrentUserService currentUserService) {
        this.bookingService = bookingService;
        this.currentUserService = currentUserService;
    }

    private BookingResponse mapToResponse(Booking booking) {

        User passenger = booking.getPassenger();
        Ride ride = booking.getRide();
        User driver = ride.getDriver();

        BookingResponse.PassengerSummary passengerSummary =
                new BookingResponse.PassengerSummary(
                        passenger.getId(),
                        passenger.getName(),
                        passenger.getEmail(),
                        passenger.getPhone(),
                        passenger.getRatingAverage()
                );

        BookingResponse.DriverSummary driverSummary =
                new BookingResponse.DriverSummary(
                        driver.getId(),
                        driver.getName(),
                        driver.getRatingAverage()
                );

        List<RideStopResponse> stops = ride.getStops()
                .stream()
                .sorted((a, b) -> a.getStopOrder().compareTo(b.getStopOrder()))
                .map(RideStopResponse::from)
                .toList();

        BookingResponse.RideSummary rideSummary =
                new BookingResponse.RideSummary(
                        ride.getId(),
                        driverSummary,
                        ride.getSource(),
                        ride.getDestination(),
                        ride.getDepartureTime(),
                        ride.getDistanceKm(),
                        ride.getBaseFare(),
                        stops
                );

        return new BookingResponse(
                booking.getId(),
                passengerSummary,
                rideSummary,
                booking.getSeatsBooked(),
                booking.getBaseFareAtRequest(),
                booking.getExtraOffer(),
                booking.getFinalFare(),
                booking.getStatus(),
                booking.getCreatedAt(),
                booking.getUpdatedAt()
        );
    }

    @PreAuthorize("hasRole('PASSENGER')")
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @RequestParam Long rideId,
            @RequestParam Integer seatsBooked,
            @RequestParam(defaultValue = "0.00") BigDecimal extraOffer) {

        Long passengerId = currentUserService.getCurrentUserId();

        Booking booking = bookingService.createBooking(
                passengerId, rideId, seatsBooked, extraOffer
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapToResponse(booking));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        return ResponseEntity.ok(
                bookingService.getAllBookings()
                        .stream()
                        .map(this::mapToResponse)
                        .toList()
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getBookingById(
            @PathVariable Long bookingId) {
        return ResponseEntity.ok(
                mapToResponse(bookingService.getBookingById(bookingId))
        );
    }

    @PreAuthorize("hasAnyRole('PASSENGER', 'ADMIN')")
    @GetMapping("/passenger/{passengerId}")
    public ResponseEntity<List<BookingResponse>> getBookingsByPassenger(
            @PathVariable Long passengerId) {

        if ("PASSENGER".equals(currentUserService.getCurrentUserRole())
                && !passengerId.equals(currentUserService.getCurrentUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                bookingService.getBookingsByPassenger(passengerId)
                        .stream()
                        .map(this::mapToResponse)
                        .toList()
        );
    }

    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    @GetMapping("/ride/{rideId}")
    public ResponseEntity<List<BookingResponse>> getBookingsByRide(
            @PathVariable Long rideId) {
        return ResponseEntity.ok(
                bookingService.getBookingsByRide(rideId)
                        .stream()
                        .map(this::mapToResponse)
                        .toList()
        );
    }

    @PreAuthorize("hasRole('DRIVER')")
    @GetMapping("/ride/{rideId}/pending")
    public ResponseEntity<List<BookingResponse>> getPendingBookingsByRide(
            @PathVariable Long rideId) {
        return ResponseEntity.ok(
                bookingService.getPendingBookingsByRide(rideId)
                        .stream()
                        .map(this::mapToResponse)
                        .toList()
        );
    }

    @PreAuthorize("hasRole('DRIVER')")
    @PatchMapping("/{bookingId}/confirm")
    public ResponseEntity<BookingResponse> confirmBooking(
            @PathVariable Long bookingId) {
        return ResponseEntity.ok(
                mapToResponse(bookingService.confirmBooking(bookingId))
        );
    }

    @PreAuthorize("hasRole('DRIVER')")
    @PatchMapping("/{bookingId}/reject")
    public ResponseEntity<BookingResponse> rejectBooking(
            @PathVariable Long bookingId) {
        return ResponseEntity.ok(
                mapToResponse(bookingService.rejectBooking(bookingId))
        );
    }

    @PreAuthorize("hasRole('PASSENGER')")
    @PatchMapping("/{bookingId}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long bookingId) {
        return ResponseEntity.ok(
                mapToResponse(bookingService.cancelBooking(bookingId))
        );
    }
}
