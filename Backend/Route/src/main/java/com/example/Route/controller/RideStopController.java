
package com.example.Route.controller;

import com.example.Route.entity.RideStop;
import com.example.Route.service.RideStopService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rides/{rideId}/stops")
public class RideStopController {

    private final RideStopService rideStopService;

    public RideStopController(RideStopService rideStopService) {
        this.rideStopService = rideStopService;
    }

    // Add a stop to a ride
    @PostMapping
    public ResponseEntity<RideStop> addStop(
            @PathVariable Long rideId,
            @RequestBody RideStop stop) {

        RideStop savedStop = rideStopService.addStop(rideId, stop);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedStop);
    }

    // Get all stops of a ride
    @GetMapping
    public ResponseEntity<List<RideStop>> getStopsByRide(
            @PathVariable Long rideId) {

        return ResponseEntity.ok(
                rideStopService.getStopsByRide(rideId)
        );
    }

    // Get a particular stop
    @GetMapping("/{stopId}")
    public ResponseEntity<RideStop> getStopById(
            @PathVariable Long rideId,
            @PathVariable Long stopId) {

        return ResponseEntity.ok(
                rideStopService.getStopById(rideId, stopId)
        );
    }

    // Update a stop
    @PutMapping("/{stopId}")
    public ResponseEntity<RideStop> updateStop(
            @PathVariable Long rideId,
            @PathVariable Long stopId,
            @RequestBody RideStop updatedStop) {

        return ResponseEntity.ok(
                rideStopService.updateStop(
                        rideId, stopId, updatedStop)
        );
    }

    // Delete a stop
    @DeleteMapping("/{stopId}")
    public ResponseEntity<Void> deleteStop(
            @PathVariable Long rideId,
            @PathVariable Long stopId) {

        rideStopService.deleteStop(rideId, stopId);

        return ResponseEntity.noContent().build();
    }
}
