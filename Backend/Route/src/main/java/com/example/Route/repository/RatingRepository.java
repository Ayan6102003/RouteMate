
package com.example.Route.repository;

import com.example.Route.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    // Find all ratings received by a user
    List<Rating> findByRevieweeId(Long revieweeId);

    // Find all ratings submitted by a user
    List<Rating> findByReviewerId(Long reviewerId);

    // Find ratings associated with a particular booking
    List<Rating> findByBookingId(Long bookingId);

    // Find a user's rating for a particular booking
    Optional<Rating> findByBookingIdAndReviewerId(
            Long bookingId,
            Long reviewerId
    );

    // Check whether a user has already rated a booking
    boolean existsByBookingIdAndReviewerId(
            Long bookingId,
            Long reviewerId
    );
}
