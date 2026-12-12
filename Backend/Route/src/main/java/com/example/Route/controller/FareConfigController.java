
package com.example.Route.controller;

import com.example.Route.entity.FareConfig;
import com.example.Route.repository.FareConfigRepository;
import com.example.Route.service.FareCalculationService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/fare-config")
public class FareConfigController {

    private final FareConfigRepository fareConfigRepository;
    private final FareCalculationService fareCalculationService;

    public FareConfigController(
            FareConfigRepository fareConfigRepository,
            FareCalculationService fareCalculationService) {

        this.fareConfigRepository = fareConfigRepository;
        this.fareCalculationService = fareCalculationService;
    }

    // Response DTO
    public record FareConfigResponse(
            Long id,
            BigDecimal ratePerKm,
            LocalDateTime updatedAt
    ) {}

    // Request DTO
    public record FareRateRequest(

            @NotNull(message = "Rate per kilometre is required")
            @DecimalMin(
                    value = "0.01",
                    message = "Rate must be greater than zero"
            )
            @Digits(integer = 8, fraction = 2,
                    message = "Rate can have up to 8 integer digits and 2 decimal places")
            BigDecimal ratePerKm

    ) {}

    // Admin configures or updates the rate per kilometre
    @PutMapping("/rate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FareConfigResponse> updateRate(
            @Valid @RequestBody FareRateRequest request) {

        FareConfig config = fareConfigRepository
                .findFirstByOrderByUpdatedAtDesc()
                .orElseGet(FareConfig::new);

        config.setRatePerKm(request.ratePerKm());

        FareConfig savedConfig = fareConfigRepository.save(config);

        return ResponseEntity.ok(mapToResponse(savedConfig));
    }

    // View the current configured rate
    @GetMapping("/rate")
    @PreAuthorize("hasAnyRole('ADMIN', 'DRIVER', 'PASSENGER')")
    public ResponseEntity<BigDecimal> getCurrentRate() {

        return ResponseEntity.ok(
                fareCalculationService.getCurrentRatePerKm()
        );
    }

    // Convert entity to response DTO
    private FareConfigResponse mapToResponse(FareConfig config) {

        return new FareConfigResponse(
                config.getId(),
                config.getRatePerKm(),
                config.getUpdatedAt()
        );
    }
}
