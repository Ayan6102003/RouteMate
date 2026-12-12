
package com.example.Route.service;

import com.example.Route.entity.FareConfig;
import com.example.Route.entity.Ride;
import com.example.Route.repository.FareConfigRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Transactional
public class FareCalculationService {

    private final FareConfigRepository fareConfigRepository;

    public FareCalculationService(
            FareConfigRepository fareConfigRepository) {

        this.fareConfigRepository = fareConfigRepository;
    }

    // Calculate base fare using distance and admin-configured rate
    public BigDecimal calculateBaseFare(Ride ride) {

        if (ride == null || ride.getId() == null) {
            throw new IllegalArgumentException(
                    "A saved ride is required for fare calculation"
            );
        }

        BigDecimal distance = ride.getDistanceKm();

        if (distance == null
                || distance.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Valid route distance is not available"
            );
        }

        BigDecimal rate = getCurrentRatePerKm();

        BigDecimal baseFare = distance
                .multiply(rate)
                .setScale(2, RoundingMode.HALF_UP);

        if (baseFare.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException(
                    "Calculated fare must be greater than zero"
            );
        }

        // Update the managed Ride entity
        ride.setBaseFare(baseFare);

        return baseFare;
    }

    // Retrieve the current configured rate
    @Transactional(readOnly = true)
    public BigDecimal getCurrentRatePerKm() {

        FareConfig fareConfig = fareConfigRepository
                .findFirstByOrderByUpdatedAtDesc()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Fare rate has not been configured by admin"
                        )
                );

        BigDecimal rate = fareConfig.getRatePerKm();

        if (rate == null
                || rate.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalStateException(
                    "Configured fare rate is invalid"
            );
        }

        return rate;
    }
}
