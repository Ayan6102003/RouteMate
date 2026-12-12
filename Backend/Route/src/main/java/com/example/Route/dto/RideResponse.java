
package com.example.Route.dto;

import com.example.Route.RideStatus;
import com.example.Route.entity.Ride;
import com.example.Route.entity.RideStop;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public record RideResponse(

        Long id,
        DriverSummary driver,

        String source,
        Double sourceLatitude,
        Double sourceLongitude,

        String destination,
        Double destinationLatitude,
        Double destinationLongitude,

        LocalDateTime departureTime,

        Integer totalSeats,
        Integer availableSeats,

        String routeGeometry,
        BigDecimal distanceKm,
        BigDecimal baseFare,

        RideStatus status,

        LocalDateTime createdAt,
        LocalDateTime updatedAt,

        List<RideStopResponse> stops

) {

    public record DriverSummary(
            Long id,
            String name,
            Double ratingAverage
    ) {}

    public static RideResponse from(Ride ride) {

        DriverSummary driver = ride.getDriver() == null
                ? null
                : new DriverSummary(
                ride.getDriver().getId(),
                ride.getDriver().getName(),
                ride.getDriver().getRatingAverage()
        );

        List<RideStopResponse> stops = ride.getStops() == null
                ? List.of()
                : ride.getStops().stream()
                .sorted(Comparator.comparing(
                        RideStop::getStopOrder,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ))
                .map(RideStopResponse::from)
                .toList();

        return new RideResponse(
                ride.getId(),
                driver,
                ride.getSource(),
                ride.getSourceLatitude(),
                ride.getSourceLongitude(),
                ride.getDestination(),
                ride.getDestinationLatitude(),
                ride.getDestinationLongitude(),
                ride.getDepartureTime(),
                ride.getTotalSeats(),
                ride.getAvailableSeats(),
                ride.getRouteGeometry(),
                ride.getDistanceKm(),
                ride.getBaseFare(),
                ride.getStatus(),
                ride.getCreatedAt(),
                ride.getUpdatedAt(),
                stops
        );
    }
}
