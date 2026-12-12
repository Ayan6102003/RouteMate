
package com.example.Route.dto;

import com.example.Route.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(
        Long id,
        PassengerSummary passenger,
        RideSummary ride,
        Integer seatsBooked,
        BigDecimal baseFareAtRequest,
        BigDecimal extraOffer,
        BigDecimal finalFare,
        BookingStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public record PassengerSummary(
            Long id,
            String name,
            String email,
            String phone,
            Double ratingAverage
    ) {}

    public record DriverSummary(
            Long id,
            String name,
            Double ratingAverage
    ) {}

    public record RideSummary(
            Long id,
            DriverSummary driver,
            String source,
            String destination,
            LocalDateTime departureTime,
            BigDecimal distanceKm,
            BigDecimal baseFare,
            List<RideStopResponse> stops
    ) {}
}
