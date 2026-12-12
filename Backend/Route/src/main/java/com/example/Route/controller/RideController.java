
package com.example.Route.controller;

import com.example.Route.RideStatus;
import com.example.Route.dto.RideResponse;
import com.example.Route.entity.Ride;
import com.example.Route.service.RideService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rides")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    private RideResponse toResponse(Ride ride) {
        return RideResponse.from(ride);
    }

    private List<RideResponse> toResponseList(List<Ride> rides) {
        return rides.stream()
                .map(this::toResponse)
                .toList();
    }

    // Create a ride - DRIVER only
    @PreAuthorize("hasRole('DRIVER')")
    @PostMapping
    public ResponseEntity<RideResponse> createRide(
            @RequestBody Ride ride) {

        Ride createdRide = rideService.createRide(ride);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(createdRide));
    }

    // Get all rides
    @GetMapping
    public ResponseEntity<List<RideResponse>> getAllRides() {

        return ResponseEntity.ok(
                toResponseList(rideService.getAllRides())
        );
    }

    // Get ride by ID
    @GetMapping("/{rideId}")
    public ResponseEntity<RideResponse> getRideById(
            @PathVariable Long rideId) {

        return ResponseEntity.ok(
                toResponse(rideService.getRideById(rideId))
        );
    }

    // Get rides created by a particular driver
    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<RideResponse>> getRidesByDriver(
            @PathVariable Long driverId) {

        return ResponseEntity.ok(
                toResponseList(rideService.getRidesByDriver(driverId))
        );
    }

    // Get upcoming rides
    @GetMapping("/upcoming")
    public ResponseEntity<List<RideResponse>> getUpcomingRides() {

        return ResponseEntity.ok(
                toResponseList(rideService.getUpcomingRides())
        );
    }

    // Get rides available for passenger booking
    @PreAuthorize("hasRole('PASSENGER')")
    @GetMapping("/available")
    public ResponseEntity<List<RideResponse>> getAvailableRidesForPassengers() {

        return ResponseEntity.ok(
                toResponseList(
                        rideService.getAvailableRidesForPassengers()
                )
        );
    }

    // Get rides by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<RideResponse>> getRidesByStatus(
            @PathVariable RideStatus status) {

        return ResponseEntity.ok(
                toResponseList(rideService.getRidesByStatus(status))
        );
    }

    // Update a ride - DRIVER only
    @PreAuthorize("hasRole('DRIVER')")
    @PutMapping("/{rideId}")
    public ResponseEntity<RideResponse> updateRide(
            @PathVariable Long rideId,
            @RequestBody Ride updatedRide) {

        return ResponseEntity.ok(
                toResponse(rideService.updateRide(rideId, updatedRide))
        );
    }

    // Cancel a ride - DRIVER only
    @PreAuthorize("hasRole('DRIVER')")
    @PatchMapping("/{rideId}/cancel")
    public ResponseEntity<RideResponse> cancelRide(
            @PathVariable Long rideId) {

        return ResponseEntity.ok(
                toResponse(rideService.cancelRide(rideId))
        );
    }

    // Start a ride - DRIVER only, OTP required
    @PreAuthorize("hasRole('DRIVER')")
    @PatchMapping("/{rideId}/start")
    public ResponseEntity<RideResponse> startRide(
            @PathVariable Long rideId,
            @RequestBody StartRideRequest request) {

        return ResponseEntity.ok(
                toResponse(
                        rideService.startRide(rideId, request.otp())
                )
        );
    }

    // Complete a ride - DRIVER only
    @PreAuthorize("hasRole('DRIVER')")
    @PatchMapping("/{rideId}/complete")
    public ResponseEntity<RideResponse> completeRide(
            @PathVariable Long rideId) {

        return ResponseEntity.ok(
                toResponse(rideService.completeRide(rideId))
        );
    }

    // Request body for starting a ride
    public record StartRideRequest(String otp) {
    }
}
