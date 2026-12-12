
package com.example.Route.controller;

import com.example.Route.entity.Rating;
import com.example.Route.service.RatingService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    // Request DTO for submitting a rating
    public record RatingRequest(

            @NotNull
            @Positive
            Long revieweeId,

            @NotNull
            @Min(1)
            @Max(5)
            Integer ratingValue,

            @Size(max = 1000)
            String comment

    ) {}

    // Response DTO
    public record RatingResponse(
            Long id,
            Long bookingId,
            Long reviewerId,
            Long revieweeId,
            Integer ratingValue,
            String comment,
            LocalDateTime createdAt
    ) {}

    // Submit a rating - DRIVER or PASSENGER only
    @PostMapping("/booking/{bookingId}")
    @PreAuthorize("hasAnyRole('DRIVER', 'PASSENGER')")
    public ResponseEntity<RatingResponse> submitRating(
            @PathVariable @Positive Long bookingId,
            @Valid @RequestBody RatingRequest request) {

        Rating rating = ratingService.submitRating(
                bookingId,
                request.revieweeId(),
                request.ratingValue(),
                request.comment()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(mapToResponse(rating));
    }

    // Get ratings received by a user
    @GetMapping("/received/{userId}")
    @PreAuthorize("hasAnyRole('DRIVER', 'PASSENGER', 'ADMIN')")
    public ResponseEntity<List<RatingResponse>> getRatingsReceived(
            @PathVariable @Positive Long userId) {

        List<RatingResponse> ratings =
                ratingService.getRatingsReceived(userId)
                        .stream()
                        .map(this::mapToResponse)
                        .toList();

        return ResponseEntity.ok(ratings);
    }

    // Get ratings given by a user
    @GetMapping("/given/{userId}")
    @PreAuthorize("hasAnyRole('DRIVER', 'PASSENGER', 'ADMIN')")
    public ResponseEntity<List<RatingResponse>> getRatingsGiven(
            @PathVariable @Positive Long userId) {

        List<RatingResponse> ratings =
                ratingService.getRatingsGiven(userId)
                        .stream()
                        .map(this::mapToResponse)
                        .toList();

        return ResponseEntity.ok(ratings);
    }

    // Get ratings associated with a booking
    @GetMapping("/booking/{bookingId}")
    @PreAuthorize("hasAnyRole('DRIVER', 'PASSENGER', 'ADMIN')")
    public ResponseEntity<List<RatingResponse>> getRatingsByBooking(
            @PathVariable @Positive Long bookingId) {

        List<RatingResponse> ratings =
                ratingService.getRatingsByBooking(bookingId)
                        .stream()
                        .map(this::mapToResponse)
                        .toList();

        return ResponseEntity.ok(ratings);
    }

    // Convert Rating entity to response DTO
    private RatingResponse mapToResponse(Rating rating) {

        return new RatingResponse(
                rating.getId(),
                rating.getBooking().getId(),
                rating.getReviewer().getId(),
                rating.getReviewee().getId(),
                rating.getRatingValue(),
                rating.getComment(),
                rating.getCreatedAt()
        );
    }
}
