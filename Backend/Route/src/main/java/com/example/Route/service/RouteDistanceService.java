
package com.example.Route.service;

import java.math.BigDecimal;

public interface RouteDistanceService {

    /**
     * Calculates the actual road-route distance between
     * the supplied source and destination coordinates.
     *
     * @return distance in kilometres
     */
    BigDecimal calculateDistance(
            Double sourceLatitude,
            Double sourceLongitude,
            Double destinationLatitude,
            Double destinationLongitude
    );
}
