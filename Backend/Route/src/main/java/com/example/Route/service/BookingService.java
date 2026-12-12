
package com.example.Route.service;

import com.example.Route.BookingStatus;
import com.example.Route.RideStatus;
import com.example.Route.Role;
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
import java.security.SecureRandom;
import java.util.List;

@Service
@Transactional
public class BookingService {

    private static final int PASSENGER_SEATS = 1;

    private static final SecureRandom SECURE_RANDOM =
            new SecureRandom();

    private final BookingRepository bookingRepository;
    private final RideRepository rideRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final WalletService walletService;
    private final NotificationService notificationService;
    private final PasswordEncoder passwordEncoder;

    public BookingService(
            BookingRepository bookingRepository,
            RideRepository rideRepository,
            UserRepository userRepository,
            CurrentUserService currentUserService,
            WalletService walletService,
            NotificationService notificationService,
            PasswordEncoder passwordEncoder) {

        this.bookingRepository = bookingRepository;
        this.rideRepository = rideRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.walletService = walletService;
        this.notificationService = notificationService;
        this.passwordEncoder = passwordEncoder;
    }

    // Create a booking request with no extra offer
    public Booking createBooking(
            Long passengerId,
            Long rideId,
            Integer seatsBooked) {

        return createBooking(
                passengerId,
                rideId,
                seatsBooked,
                BigDecimal.ZERO
        );
    }

    // Create a booking request with an optional extra offer
    public Booking createBooking(
            Long passengerId,
            Long rideId,
            Integer seatsBooked,
            BigDecimal extraOffer) {

        if (!currentUserService.getCurrentUserId().equals(passengerId)) {
            throw new RuntimeException(
                    "You cannot create a booking for another passenger");
        }

        if (!Role.PASSENGER.name().equals(
                currentUserService.getCurrentUserRole())) {

            throw new RuntimeException(
                    "Only passengers can request bookings");
        }

        User passenger = userRepository.findById(passengerId)
                .orElseThrow(() ->
                        new RuntimeException("Passenger not found"));

        if (passenger.getRole() != Role.PASSENGER) {
            throw new RuntimeException(
                    "Only passengers can request bookings");
        }

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found"));

        if (ride.getStatus() != RideStatus.SCHEDULED) {
            throw new RuntimeException(
                    "Bookings are only allowed for scheduled rides");
        }

        if (seatsBooked == null || seatsBooked != PASSENGER_SEATS) {
            throw new IllegalArgumentException(
                    "Exactly one passenger seat can be booked");
        }

        if (ride.getAvailableSeats() == null ||
                ride.getAvailableSeats() < PASSENGER_SEATS) {

            throw new RuntimeException(
                    "This ride is no longer available");
        }

        if (ride.getDriver().getId().equals(passengerId)) {
            throw new RuntimeException(
                    "A driver cannot book their own ride");
        }

        if (ride.getBaseFare() == null ||
                ride.getBaseFare().compareTo(BigDecimal.ZERO) <= 0) {

            throw new RuntimeException(
                    "The ride fare has not been calculated");
        }

        if (extraOffer == null) {
            extraOffer = BigDecimal.ZERO;
        }

        if (extraOffer.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Extra offer cannot be negative");
        }

        boolean alreadyPending =
                bookingRepository.findByPassengerIdAndRideIdAndStatus(
                        passengerId,
                        rideId,
                        BookingStatus.PENDING
                ).isPresent();

        boolean alreadyConfirmed =
                bookingRepository.findByPassengerIdAndRideIdAndStatus(
                        passengerId,
                        rideId,
                        BookingStatus.CONFIRMED
                ).isPresent();

        if (alreadyPending || alreadyConfirmed) {
            throw new RuntimeException(
                    "You already have an active booking for this ride");
        }

        BigDecimal proposedFare = ride.getBaseFare().add(extraOffer);

        BigDecimal availableBalance =
                walletService.getAvailableBalance(passengerId);

        if (availableBalance == null ||
                availableBalance.compareTo(proposedFare) <= 0) {

            throw new RuntimeException(
                    "Insufficient wallet balance. Your balance must be greater than the proposed fare");
        }

        Booking booking = new Booking();

        booking.setPassenger(passenger);
        booking.setRide(ride);
        booking.setSeatsBooked(PASSENGER_SEATS);
        booking.setBaseFareAtRequest(ride.getBaseFare());
        booking.setExtraOffer(extraOffer);
        booking.setFinalFare(null);
        booking.setStatus(BookingStatus.PENDING);

        return bookingRepository.save(booking);
    }

    // Get all bookings
    @Transactional(readOnly = true)
    public List<Booking> getAllBookings() {

        return bookingRepository.findAll();
    }

    // Get booking by ID
    @Transactional(readOnly = true)
    public Booking getBookingById(Long bookingId) {

        return bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));
    }

    // Get bookings made by a passenger
    @Transactional(readOnly = true)
    public List<Booking> getBookingsByPassenger(Long passengerId) {

        String role = currentUserService.getCurrentUserRole();
        Long currentUserId = currentUserService.getCurrentUserId();

        if (Role.PASSENGER.name().equals(role)
                && !currentUserId.equals(passengerId)) {

            throw new RuntimeException(
                    "You cannot view another passenger's bookings");
        }

        if (!Role.PASSENGER.name().equals(role)
                && !Role.ADMIN.name().equals(role)) {

            throw new RuntimeException(
                    "You are not authorized to view these bookings");
        }

        return bookingRepository.findByPassengerId(passengerId);
    }

    // Get bookings associated with a ride
    @Transactional(readOnly = true)
    public List<Booking> getBookingsByRide(Long rideId) {

        String role = currentUserService.getCurrentUserRole();

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found"));

        if (Role.DRIVER.name().equals(role)) {

            if (!ride.getDriver().getId().equals(
                    currentUserService.getCurrentUserId())) {

                throw new RuntimeException(
                        "You can only view bookings for your own rides");
            }

        } else if (!Role.ADMIN.name().equals(role)) {

            throw new RuntimeException(
                    "You are not authorized to view these bookings");
        }

        return bookingRepository.findByRideId(rideId);
    }

    // Get pending booking requests, highest extra offer first
    @Transactional(readOnly = true)
    public List<Booking> getPendingBookingsByRide(Long rideId) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found"));

        validateDriverOwnershipForRide(ride);

        return bookingRepository
                .findByRideIdAndStatusOrderByExtraOfferDescCreatedAtAsc(
                        rideId,
                        BookingStatus.PENDING
                );
    }

    // Confirm a booking with ride-level and booking-level locking
    public Booking confirmBooking(Long bookingId) {

        Booking initialBooking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        Long rideId = initialBooking.getRide().getId();

        Ride ride = rideRepository.findByIdForUpdate(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found"));

        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found"));

        if (!booking.getRide().getId().equals(rideId)) {
            throw new RuntimeException(
                    "Booking ride information has changed");
        }

        validateDriverOwnershipForRide(ride);

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new RuntimeException(
                    "Only pending bookings can be confirmed");
        }

        if (ride.getStatus() != RideStatus.SCHEDULED) {
            throw new RuntimeException(
                    "This ride is no longer available for booking");
        }

        if (ride.getAvailableSeats() == null ||
                ride.getAvailableSeats() < PASSENGER_SEATS) {

            throw new RuntimeException(
                    "Not enough seats available");
        }

        if (bookingRepository.existsByRideIdAndStatus(
                rideId,
                BookingStatus.CONFIRMED)) {

            throw new RuntimeException(
                    "Another passenger has already been confirmed for this ride");
        }

        BigDecimal finalFare = booking.getBaseFareAtRequest()
                .add(booking.getExtraOffer());

        if (finalFare.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid booking fare");
        }

        Long passengerId = booking.getPassenger().getId();
        Long driverId = ride.getDriver().getId();

        booking.setFinalFare(finalFare);
        bookingRepository.save(booking);

        // Hold passenger fare in the driver's wallet
        walletService.holdBookingFare(
                passengerId,
                driverId,
                finalFare,
                booking
        );

        // Confirm the selected booking
        booking.setStatus(BookingStatus.CONFIRMED);

        // Generate a secure six-digit OTP
        String otp = String.format(
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000)
        );

        // Store only the hashed OTP
        booking.setStartOtpHash(
                passwordEncoder.encode(otp)
        );

        // OTP expires two hours after scheduled departure
        booking.setStartOtpExpiresAt(
                ride.getDepartureTime().plusHours(2)
        );

        booking.setStartOtpUsedAt(null);

        // One passenger seat is now occupied
        ride.setAvailableSeats(
                ride.getAvailableSeats() - PASSENGER_SEATS
        );

        rideRepository.save(ride);

        Booking confirmedBooking = bookingRepository.save(booking);

        // Notify the passenger with the OTP
        notificationService.sendRideStartOtp(
                passengerId,
                confirmedBooking.getId(),
                otp
        );

        // Automatically reject every other pending request
        List<Booking> otherPendingBookings =
                bookingRepository.findByRideIdAndStatus(
                        rideId,
                        BookingStatus.PENDING
                );

        for (Booking otherBooking : otherPendingBookings) {
            otherBooking.setStatus(BookingStatus.REJECTED);
        }

        bookingRepository.saveAll(otherPendingBookings);

        return confirmedBooking;
    }

    // Reject a booking
    public Booking rejectBooking(Long bookingId) {

        Booking booking = getBookingById(bookingId);

        validateDriverOwnership(booking);

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new RuntimeException(
                    "Only pending bookings can be rejected");
        }

        booking.setStatus(BookingStatus.REJECTED);

        return bookingRepository.save(booking);
    }

    // Cancel a booking
    public Booking cancelBooking(Long bookingId) {

        Booking booking = getBookingById(bookingId);

        if (!Role.PASSENGER.name().equals(
                currentUserService.getCurrentUserRole())) {

            throw new RuntimeException(
                    "Only passengers can cancel their bookings");
        }

        if (!booking.getPassenger().getId().equals(
                currentUserService.getCurrentUserId())) {

            throw new RuntimeException(
                    "You cannot cancel another passenger's bookings");
        }

        if (booking.getStatus() == BookingStatus.PENDING) {

            booking.setStatus(BookingStatus.CANCELLED);

            return bookingRepository.save(booking);
        }

        if (booking.getStatus() == BookingStatus.CONFIRMED) {

            throw new UnsupportedOperationException(
                    "Confirmed booking cancellation requires the cancellation refund policy integration");
        }

        throw new RuntimeException(
                "This booking cannot be cancelled");
    }

    // Verify authenticated driver owns the booking's ride
    private void validateDriverOwnership(Booking booking) {

        if (!Role.DRIVER.name().equals(
                currentUserService.getCurrentUserRole())) {

            throw new RuntimeException(
                    "Only drivers can manage booking requests");
        }

        Long currentDriverId =
                currentUserService.getCurrentUserId();

        Long rideDriverId =
                booking.getRide().getDriver().getId();

        if (!currentDriverId.equals(rideDriverId)) {
            throw new RuntimeException(
                    "You can only manage bookings for your own rides");
        }
    }

    // Verify authenticated driver owns a ride
    private void validateDriverOwnershipForRide(Ride ride) {

        if (!Role.DRIVER.name().equals(
                currentUserService.getCurrentUserRole())) {

            throw new RuntimeException(
                    "Only drivers can manage booking requests");
        }

        if (!ride.getDriver().getId().equals(
                currentUserService.getCurrentUserId())) {

            throw new RuntimeException(
                    "You can only manage bookings for your own rides");
        }
    }
}
