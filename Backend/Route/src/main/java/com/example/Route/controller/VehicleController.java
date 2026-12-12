
package com.example.Route.controller;

import com.example.Route.dto.VehicleResponse;
import com.example.Route.entity.Vehicle;
import com.example.Route.service.VehicleService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    // Register a vehicle - DRIVER only
    @PreAuthorize("hasRole('DRIVER')")
    @PostMapping
    public ResponseEntity<VehicleResponse> registerVehicle(
            @RequestBody Vehicle vehicle) {

        Vehicle savedVehicle = vehicleService.registerVehicle(vehicle);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(VehicleResponse.from(savedVehicle));
    }

    // Get all vehicles
    @PreAuthorize("hasAnyRole('DRIVER', 'PASSENGER', 'ADMIN')")
    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getAllVehicles() {

        List<VehicleResponse> response = vehicleService.getAllVehicles()
                .stream()
                .map(VehicleResponse::from)
                .toList();

        return ResponseEntity.ok(response);
    }

    // Get vehicle by ID
    @PreAuthorize("hasAnyRole('DRIVER', 'PASSENGER', 'ADMIN')")
    @GetMapping("/{vehicleId}")
    public ResponseEntity<VehicleResponse> getVehicleById(
            @PathVariable Long vehicleId) {

        return ResponseEntity.ok(
                VehicleResponse.from(
                        vehicleService.getVehicleById(vehicleId)
                )
        );
    }

    // Get vehicles belonging to a driver
    @PreAuthorize("hasAnyRole('DRIVER', 'PASSENGER', 'ADMIN')")
    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByDriver(
            @PathVariable Long driverId) {

        List<VehicleResponse> response =
                vehicleService.getVehiclesByDriver(driverId)
                        .stream()
                        .map(VehicleResponse::from)
                        .toList();

        return ResponseEntity.ok(response);
    }

    // Get verified vehicles belonging to a driver
    @PreAuthorize("hasAnyRole('DRIVER', 'PASSENGER', 'ADMIN')")
    @GetMapping("/driver/{driverId}/verified")
    public ResponseEntity<List<VehicleResponse>> getVerifiedVehiclesByDriver(
            @PathVariable Long driverId) {

        List<VehicleResponse> response =
                vehicleService.getVerifiedVehiclesByDriver(driverId)
                        .stream()
                        .map(VehicleResponse::from)
                        .toList();

        return ResponseEntity.ok(response);
    }

    // Update vehicle details - DRIVER only
    @PreAuthorize("hasRole('DRIVER')")
    @PutMapping("/{vehicleId}")
    public ResponseEntity<VehicleResponse> updateVehicle(
            @PathVariable Long vehicleId,
            @RequestBody Vehicle vehicle) {

        Vehicle updatedVehicle =
                vehicleService.updateVehicle(vehicleId, vehicle);

        return ResponseEntity.ok(VehicleResponse.from(updatedVehicle));
    }

    // Delete a vehicle - DRIVER only
    @PreAuthorize("hasRole('DRIVER')")
    @DeleteMapping("/{vehicleId}")
    public ResponseEntity<Void> deleteVehicle(
            @PathVariable Long vehicleId) {

        vehicleService.deleteVehicle(vehicleId);

        return ResponseEntity.noContent().build();
    }

    // ADMIN: View pending vehicle verification requests
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/pending")
    public ResponseEntity<List<VehicleResponse>> getPendingVehicles() {

        List<VehicleResponse> response =
                vehicleService.getPendingVehicles()
                        .stream()
                        .map(VehicleResponse::from)
                        .toList();

        return ResponseEntity.ok(response);
    }

    // ADMIN: Approve vehicle
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/{vehicleId}/approve")
    public ResponseEntity<VehicleResponse> approveVehicle(
            @PathVariable Long vehicleId) {

        Vehicle vehicle = vehicleService.approveVehicle(vehicleId);

        return ResponseEntity.ok(VehicleResponse.from(vehicle));
    }

    // ADMIN: Reject vehicle
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/{vehicleId}/reject")
    public ResponseEntity<VehicleResponse> rejectVehicle(
            @PathVariable Long vehicleId) {

        Vehicle vehicle = vehicleService.rejectVehicle(vehicleId);

        return ResponseEntity.ok(VehicleResponse.from(vehicle));
    }
}
