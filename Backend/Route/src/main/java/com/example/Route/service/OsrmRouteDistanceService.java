
package com.example.Route.service;

import tools.jackson.databind.JsonNode;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class OsrmRouteDistanceService
        implements RouteDistanceService {

    private final RestClient restClient;

    public OsrmRouteDistanceService(
            RestClient.Builder restClientBuilder,
            @Value("${routemate.routing.base-url:https://router.project-osrm.org}")
            String baseUrl) {

        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(5000);
        requestFactory.setReadTimeout(10000);

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    @Override
    public BigDecimal calculateDistance(
            Double sourceLatitude,
            Double sourceLongitude,
            Double destinationLatitude,
            Double destinationLongitude) {

        validateCoordinates(
                sourceLatitude,
                sourceLongitude,
                destinationLatitude,
                destinationLongitude
        );

        if (sourceLatitude.equals(destinationLatitude)
                && sourceLongitude.equals(destinationLongitude)) {

            throw new IllegalArgumentException(
                    "Source and destination cannot be identical"
            );
        }

        try {
            // OSRM coordinate order: longitude,latitude
            String coordinates =
                    sourceLongitude + "," + sourceLatitude + ";"
                            + destinationLongitude + "," + destinationLatitude;

            JsonNode response = restClient.get()
                    .uri("/route/v1/driving/" + coordinates
                            + "?overview=false&steps=false")
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null
                    || !"Ok".equals(response.path("code").asText())) {

                throw new IllegalStateException(
                        "Unable to calculate route distance"
                );
            }

            JsonNode routes = response.path("routes");

            if (!routes.isArray() || routes.isEmpty()) {
                throw new IllegalStateException(
                        "No valid road route was found"
                );
            }

            JsonNode distanceNode =
                    routes.get(0).path("distance");

            if (!distanceNode.isNumber()) {
                throw new IllegalStateException(
                        "Invalid distance received from routing provider"
                );
            }

            // OSRM returns distance in metres
            BigDecimal distanceMetres =
                    distanceNode.decimalValue();

            if (distanceMetres.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalStateException(
                        "Calculated route distance is invalid"
                );
            }

            // Convert metres to kilometres
            BigDecimal distanceKm = distanceMetres
                    .divide(
                            BigDecimal.valueOf(1000),
                            2,
                            RoundingMode.HALF_UP
                    );

            if (distanceKm.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalStateException(
                        "Calculated distance is too small"
                );
            }

            return distanceKm;

        } catch (RestClientException exception) {

            throw new IllegalStateException(
                    "Routing service is currently unavailable",
                    exception
            );
        }
    }

    private void validateCoordinates(
            Double sourceLatitude,
            Double sourceLongitude,
            Double destinationLatitude,
            Double destinationLongitude) {

        if (!isValidLatitude(sourceLatitude)
                || !isValidLatitude(destinationLatitude)) {

            throw new IllegalArgumentException(
                    "Latitude must be between -90 and 90"
            );
        }

        if (!isValidLongitude(sourceLongitude)
                || !isValidLongitude(destinationLongitude)) {

            throw new IllegalArgumentException(
                    "Longitude must be between -180 and 180"
            );
        }
    }

    private boolean isValidLatitude(Double latitude) {

        return latitude != null
                && Double.isFinite(latitude)
                && latitude >= -90
                && latitude <= 90;
    }

    private boolean isValidLongitude(Double longitude) {

        return longitude != null
                && Double.isFinite(longitude)
                && longitude >= -180
                && longitude <= 180;
    }
}
