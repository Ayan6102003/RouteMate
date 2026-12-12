
package com.example.Route.dto;

import com.example.Route.VehicleType;
import com.example.Route.VehicleVerificationStatus;
import com.example.Route.entity.Vehicle;

import java.time.LocalDateTime;

public record VehicleResponse(
        Long id,
        VehicleType vehicleType,
        String registrationNumber,
        String manufacturer,
        String model,
        String color,
        VehicleVerificationStatus verificationStatus,
        LocalDateTime createdAt
) {
    public static VehicleResponse from(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getVehicleType(),
                vehicle.getRegistrationNumber(),
                vehicle.getManufacturer(),
                vehicle.getModel(),
                vehicle.getColor(),
                vehicle.getVerificationStatus(),
                vehicle.getCreatedAt()
        );
    }
}
