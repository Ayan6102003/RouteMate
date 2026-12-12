
package com.example.Route.service;

import com.example.Route.RideStatus;
import com.example.Route.Role;
import com.example.Route.BookingStatus;
import com.example.Route.entity.Booking;
import com.example.Route.entity.Ride;
import com.example.Route.entity.User;
import com.example.Route.repository.BookingRepository;
import com.example.Route.repository.RideRepository;
import com.example.Route.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class RideService {

    private static final int MINIMUM_ADVANCE_HOURS = 16;
    private static final int PASSENGER_SEATS = 1;

    private final RideRepository rideRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final RouteDistanceService routeDistanceService;
    private final FareCalculationService fareCalculationService;
    private final WalletService walletService;
    private final PasswordEncoder passwordEncoder;

    public RideService(
            RideRepository rideRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository,
            CurrentUserService currentUserService,
            RouteDistanceService routeDistanceService,
            FareCalculationService fareCalculationService,
            WalletService walletService,
            PasswordEncoder passwordEncoder) {

        this.rideRepository = rideRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.routeDistanceService = routeDistanceService;
        this.fareCalculationService = fareCalculationService;
        this.walletService = walletService;
        this.passwordEncoder = passwordEncoder;
    }

    // Create a new ride
    public Ride createRide(Ride ride) {

        validateDriverRole();

        Long driverId = currentUserService.getCurrentUserId();

        User driver = userRepository.findById(driverId)
                .orElseThrow(() ->
                        new RuntimeException("Driver not found"));

        if (driver.getRole() != Role.DRIVER) {
            throw new RuntimeException(
                    "Only drivers can create rides");
        }

        validateDepartureTime(ride.getDepartureTime());

        ride.setTotalSeats(PASSENGER_SEATS);
        ride.setAvailableSeats(PASSENGER_SEATS);

        ride.setDriver(driver);

        ride.setDistanceKm(null);
        ride.setBaseFare(null);

        ride.setStatus(RideStatus.SCHEDULED);

        validateRouteCoordinates(ride);

        BigDecimal distance = routeDistanceService.calculateDistance(
                ride.getSourceLatitude(),
                ride.getSourceLongitude(),
                ride.getDestinationLatitude(),
                ride.getDestinationLongitude()
        );

        ride.setDistanceKm(distance);

        Ride savedRide = rideRepository.save(ride);

        fareCalculationService.calculateBaseFare(savedRide);

        return savedRide;
    }

    // Get all rides
    @Transactional(readOnly = true)
    public List<Ride> getAllRides() {

        return rideRepository.findAll();
    }

    // Get ride by ID
    @Transactional(readOnly = true)
    public Ride getRideById(Long rideId) {

        return rideRepository.findById(rideId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Ride not found with ID: " + rideId));
    }

    // Get rides created by a driver
    @Transactional(readOnly = true)
    public List<Ride> getRidesByDriver(Long driverId) {

        return rideRepository.findByDriverId(driverId);
    }

    // Get rides by status
    @Transactional(readOnly = true)
    public List<Ride> getRidesByStatus(RideStatus status) {

        return rideRepository.findByStatus(status);
    }

    // Get upcoming scheduled rides
    @Transactional(readOnly = true)
    public List<Ride> getUpcomingRides() {

        return rideRepository.findByStatusAndDepartureTimeAfter(
                RideStatus.SCHEDULED,
                LocalDateTime.now()
        );
    }

    // Get rides available for passenger booking
    @Transactional(readOnly = true)
    public List<Ride> getAvailableRidesForPassengers() {

        return rideRepository.findAvailableRidesForPassengers(
                RideStatus.SCHEDULED,
                BookingStatus.CONFIRMED,
                LocalDateTime.now()
        );
    }

    // Update ride details
    public Ride updateRide(Long rideId, Ride updatedRide) {

        validateDriverRole();

        Ride existingRide = rideRepository.findByIdForUpdate(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found"));

        validateRideOwnership(existingRide);

        if (existingRide.getStatus() != RideStatus.SCHEDULED) {
            throw new RuntimeException(
                    "Only scheduled rides can be updated");
        }

        if (updatedRide.getDepartureTime() != null) {
            validateDepartureTime(updatedRide.getDepartureTime());
        }

        boolean routeChanged = false;

        boolean departureTimeChanged =
                updatedRide.getDepartureTime() != null
                        && !updatedRide.getDepartureTime()
                        .equals(existingRide.getDepartureTime());

        if (updatedRide.getSource() != null) {
            existingRide.setSource(updatedRide.getSource());
            routeChanged = true;
        }

        if (updatedRide.getSourceLatitude() != null) {
            existingRide.setSourceLatitude(
                    updatedRide.getSourceLatitude());
            routeChanged = true;
        }

        if (updatedRide.getSourceLongitude() != null) {
            existingRide.setSourceLongitude(
                    updatedRide.getSourceLongitude());
            routeChanged = true;
        }

        if (updatedRide.getDestination() != null) {
            existingRide.setDestination(
                    updatedRide.getDestination());
            routeChanged = true;
        }

        if (updatedRide.getDestinationLatitude() != null) {
            existingRide.setDestinationLatitude(
                    updatedRide.getDestinationLatitude());
            routeChanged = true;
        }

        if (updatedRide.getDestinationLongitude() != null) {
            existingRide.setDestinationLongitude(
                    updatedRide.getDestinationLongitude());
            routeChanged = true;
        }

        if ((routeChanged || departureTimeChanged)
                && hasActiveBookingRequests(rideId)) {

            throw new RuntimeException(
                    "Route and departure time cannot be changed while booking requests are active");
        }

        if (updatedRide.getDepartureTime() != null) {
            existingRide.setDepartureTime(
                    updatedRide.getDepartureTime());
        }

        if (updatedRide.getRouteGeometry() != null) {
            existingRide.setRouteGeometry(
                    updatedRide.getRouteGeometry());
        }

        existingRide.setTotalSeats(PASSENGER_SEATS);

        if (existingRide.getAvailableSeats() == null ||
                existingRide.getAvailableSeats() < 0 ||
                existingRide.getAvailableSeats() > PASSENGER_SEATS) {

            throw new RuntimeException(
                    "Invalid passenger seat availability");
        }

        if (routeChanged) {

            validateRouteCoordinates(existingRide);

            BigDecimal distance =
                    routeDistanceService.calculateDistance(
                            existingRide.getSourceLatitude(),
                            existingRide.getSourceLongitude(),
                            existingRide.getDestinationLatitude(),
                            existingRide.getDestinationLongitude()
                    );

            existingRide.setDistanceKm(distance);
            existingRide.setBaseFare(null);

            rideRepository.save(existingRide);

            fareCalculationService.calculateBaseFare(existingRide);
        }

        return rideRepository.save(existingRide);
    }

    // Start a ride only after successful OTP verification
    public Ride startRide(Long rideId, String otp) {

        validateDriverRole();

        Ride ride = rideRepository.findByIdForUpdate(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found"));

        validateRideOwnership(ride);

        if (ride.getStatus() != RideStatus.SCHEDULED) {
            throw new RuntimeException(
                    "Only scheduled rides can be started");
        }

        if (otp == null || !otp.matches("\\d{6}")) {
            throw new RuntimeException(
                    "A valid six-digit OTP is required");
        }

        List<Booking> confirmedBookings =
                bookingRepository.findByRideIdAndStatus(
                        rideId,
                        BookingStatus.CONFIRMED
                );

        if (confirmedBookings.isEmpty()) {
            throw new RuntimeException(
                    "A ride cannot be started without a confirmed passenger");
        }

        if (confirmedBookings.size() != 1) {
            throw new RuntimeException(
                    "Exactly one confirmed passenger is required");
        }

        Booking booking = confirmedBookings.get(0);

        if (booking.getStartOtpHash() == null) {
            throw new RuntimeException(
                    "Ride-start OTP has not been generated");
        }

        if (booking.getStartOtpUsedAt() != null) {
            throw new RuntimeException(
                    "This OTP has already been used");
        }

        if (booking.getStartOtpExpiresAt() == null ||
                !LocalDateTime.now().isBefore(
                        booking.getStartOtpExpiresAt())) {

            throw new RuntimeException(
                    "Ride-start OTP has expired");
        }

        if (!passwordEncoder.matches(
                otp,
                booking.getStartOtpHash())) {

            throw new RuntimeException(
                    "Incorrect ride-start OTP");
        }

        // Mark OTP as used
        booking.setStartOtpUsedAt(LocalDateTime.now());
        bookingRepository.save(booking);

        // Start ride after successful verification
        ride.setStatus(RideStatus.STARTED);

        return rideRepository.save(ride);
    }

    // Complete a ride and release driver's held fare
    public Ride completeRide(Long rideId) {

        validateDriverRole();

        Ride ride = rideRepository.findByIdForUpdate(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found"));

        validateRideOwnership(ride);

        if (ride.getStatus() != RideStatus.STARTED) {
            throw new RuntimeException(
                    "Only started rides can be completed");
        }

        List<Booking> confirmedBookings =
                bookingRepository.findByRideIdAndStatus(
                        rideId,
                        BookingStatus.CONFIRMED
                );

        if (confirmedBookings.isEmpty()) {
            throw new RuntimeException(
                    "No confirmed booking found for this ride");
        }

        Long driverId = ride.getDriver().getId();

        for (Booking booking : confirmedBookings) {

            BigDecimal finalFare = booking.getFinalFare();

            if (finalFare == null ||
                    finalFare.compareTo(BigDecimal.ZERO) <= 0) {

                throw new RuntimeException(
                        "Invalid confirmed booking fare");
            }

            walletService.releaseHeldFare(
                    driverId,
                    finalFare,
                    booking
            );
        }

        ride.setStatus(RideStatus.COMPLETED);

        return rideRepository.save(ride);
    }

    // Cancel a ride and refund confirmed passenger
    public Ride cancelRide(Long rideId) {

        validateDriverRole();

        Ride ride = rideRepository.findByIdForUpdate(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found"));

        validateRideOwnership(ride);

        if (ride.getStatus() == RideStatus.COMPLETED) {
            throw new RuntimeException(
                    "Completed rides cannot be cancelled");
        }

        if (ride.getStatus() == RideStatus.CANCELLED) {
            throw new RuntimeException(
                    "Ride is already cancelled");
        }

        List<Booking> confirmedBookings =
                bookingRepository.findByRideIdAndStatus(
                        rideId,
                        BookingStatus.CONFIRMED
                );

        Long driverId = ride.getDriver().getId();

        for (Booking booking : confirmedBookings) {

            BigDecimal finalFare = booking.getFinalFare();

            if (finalFare == null ||
                    finalFare.compareTo(BigDecimal.ZERO) <= 0) {

                throw new RuntimeException(
                        "Invalid confirmed booking fare");
            }

            walletService.refundHeldFare(
                    booking.getPassenger().getId(),
                    driverId,
                    finalFare,
                    booking
            );

            booking.setStatus(BookingStatus.CANCELLED);
        }

        bookingRepository.saveAll(confirmedBookings);

        List<Booking> pendingBookings =
                bookingRepository.findByRideIdAndStatus(
                        rideId,
                        BookingStatus.PENDING
                );

        for (Booking booking : pendingBookings) {
            booking.setStatus(BookingStatus.CANCELLED);
        }

        bookingRepository.saveAll(pendingBookings);

        ride.setStatus(RideStatus.CANCELLED);

        return rideRepository.save(ride);
    }

    // Check whether pending or confirmed booking requests exist
    private boolean hasActiveBookingRequests(Long rideId) {

        return bookingRepository.existsByRideIdAndStatus(
                rideId,
                BookingStatus.PENDING
        ) || bookingRepository.existsByRideIdAndStatus(
                rideId,
                BookingStatus.CONFIRMED
        );
    }

    // Validate driver role
    private void validateDriverRole() {

        if (!Role.DRIVER.name().equals(
                currentUserService.getCurrentUserRole())) {

            throw new RuntimeException(
                    "Only drivers can perform this operation");
        }
    }

    // Verify that authenticated driver owns the ride
    private void validateRideOwnership(Ride ride) {

        Long currentDriverId =
                currentUserService.getCurrentUserId();

        if (!ride.getDriver().getId().equals(currentDriverId)) {
            throw new RuntimeException(
                    "You can only manage your own rides");
        }
    }

    // Validate route coordinates
    private void validateRouteCoordinates(Ride ride) {

        if (ride.getSourceLatitude() == null ||
                ride.getSourceLongitude() == null ||
                ride.getDestinationLatitude() == null ||
                ride.getDestinationLongitude() == null) {

            throw new IllegalArgumentException(
                    "Source and destination coordinates are required");
        }
    }

    // Validate minimum 16-hour advance scheduling rule
    private void validateDepartureTime(LocalDateTime departureTime) {

        if (departureTime == null) {
            throw new RuntimeException(
                    "Departure time is required");
        }

        LocalDateTime minimumDepartureTime =
                LocalDateTime.now().plusHours(
                        MINIMUM_ADVANCE_HOURS);

        if (departureTime.isBefore(minimumDepartureTime)) {
            throw new RuntimeException(
                    "A ride must be published at least 16 hours before departure");
        }
    }
}
