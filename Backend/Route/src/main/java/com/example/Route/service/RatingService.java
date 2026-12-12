
package com.example.Route.service;

import com.example.Route.BookingStatus;
import com.example.Route.RideStatus;
import com.example.Route.Role;
import com.example.Route.entity.Booking;
import com.example.Route.entity.Rating;
import com.example.Route.entity.User;
import com.example.Route.repository.BookingRepository;
import com.example.Route.repository.RatingRepository;
import com.example.Route.repository.UserRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RatingService {

    private final RatingRepository ratingRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    public RatingService(
            RatingRepository ratingRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository,
            CurrentUserService currentUserService) {

        this.ratingRepository = ratingRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
    }

    // Submit a rating after a completed ride
    public Rating submitRating(
            Long bookingId,
            Long revieweeId,
            Integer ratingValue,
            String comment) {

        Long reviewerId = currentUserService.getCurrentUserId();
        String role = currentUserService.getCurrentUserRole();

        if (!Role.PASSENGER.name().equals(role)
                && !Role.DRIVER.name().equals(role)) {
            throw new AccessDeniedException(
                    "Only drivers and passengers can submit ratings");
        }

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found"));

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Only confirmed bookings can be rated");
        }

        if (booking.getRide().getStatus() != RideStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "Ratings are allowed only after ride completion");
        }

        Long passengerId = booking.getPassenger().getId();
        Long driverId = booking.getRide().getDriver().getId();

        // Verify reviewer is part of this booking
        boolean isPassenger = passengerId.equals(reviewerId);
        boolean isDriver = driverId.equals(reviewerId);

        if (!isPassenger && !isDriver) {
            throw new AccessDeniedException(
                    "You are not part of this booking");
        }

        // Determine the other participant automatically
        Long expectedRevieweeId = isPassenger ? driverId : passengerId;

        if (!expectedRevieweeId.equals(revieweeId)) {
            throw new IllegalArgumentException(
                    "You can only rate the other participant");
        }

        if (ratingValue == null || ratingValue < 1 || ratingValue > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5");
        }

        if (comment != null && comment.length() > 1000) {
            throw new IllegalArgumentException(
                    "Rating comment cannot exceed 1000 characters");
        }

        if (ratingRepository.existsByBookingIdAndReviewerId(
                bookingId, reviewerId)) {
            throw new IllegalArgumentException(
                    "You have already rated this booking");
        }

        User reviewer = isPassenger
                ? booking.getPassenger()
                : booking.getRide().getDriver();

        User reviewee = isPassenger
                ? booking.getRide().getDriver()
                : booking.getPassenger();

        Rating rating = new Rating();
        rating.setBooking(booking);
        rating.setReviewer(reviewer);
        rating.setReviewee(reviewee);
        rating.setRatingValue(ratingValue);
        rating.setComment(
                comment == null || comment.isBlank()
                        ? null
                        : comment.trim()
        );

        Rating savedRating = ratingRepository.save(rating);

        updateUserAverageRating(reviewee);

        return savedRating;
    }

    // Get ratings received by a user
    @Transactional(readOnly = true)
    public List<Rating> getRatingsReceived(Long userId) {

        validateRatingHistoryAccess(userId);

        return ratingRepository.findByRevieweeId(userId);
    }

    // Get ratings submitted by a user
    @Transactional(readOnly = true)
    public List<Rating> getRatingsGiven(Long userId) {

        validateRatingHistoryAccess(userId);

        return ratingRepository.findByReviewerId(userId);
    }

    // Get ratings associated with a booking
    @Transactional(readOnly = true)
    public List<Rating> getRatingsByBooking(Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found"));

        String role = currentUserService.getCurrentUserRole();
        Long currentUserId = currentUserService.getCurrentUserId();

        boolean authorized =
                Role.ADMIN.name().equals(role)
                        || (Role.PASSENGER.name().equals(role)
                        && booking.getPassenger().getId().equals(currentUserId))
                        || (Role.DRIVER.name().equals(role)
                        && booking.getRide().getDriver().getId().equals(currentUserId));

        if (!authorized) {
            throw new AccessDeniedException(
                    "You are not authorized to view these ratings");
        }

        return ratingRepository.findByBookingId(bookingId);
    }

    // Validate access to a user's rating history
    private void validateRatingHistoryAccess(Long userId) {

        String role = currentUserService.getCurrentUserRole();
        Long currentUserId = currentUserService.getCurrentUserId();

        if (Role.ADMIN.name().equals(role)) {
            return;
        }

        if (!currentUserId.equals(userId)) {
            throw new AccessDeniedException(
                    "You can only view your own rating history");
        }
    }

    // Calculate and update a user's average rating
    private void updateUserAverageRating(User user) {

        List<Rating> ratings =
                ratingRepository.findByRevieweeId(user.getId());

        double average = ratings.stream()
                .mapToInt(Rating::getRatingValue)
                .average()
                .orElse(0.0);

        user.setRatingAverage(
                Math.round(average * 100.0) / 100.0
        );

        userRepository.save(user);
    }
}
