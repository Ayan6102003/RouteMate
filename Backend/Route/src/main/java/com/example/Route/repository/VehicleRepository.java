
package com.example.Route.repository;

import com.example.Route.VehicleVerificationStatus;
import com.example.Route.entity.Vehicle;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    // Find all vehicles registered by a particular driver
    List<Vehicle> findByDriverId(Long driverId);

    // Find a vehicle using its registration number
    Optional<Vehicle> findByRegistrationNumber(String registrationNumber);

    // Check whether a registration number is already registered
    boolean existsByRegistrationNumber(String registrationNumber);

    // Find vehicles belonging to a particular driver with a specific verification status
    List<Vehicle> findByDriverIdAndVerificationStatus(
            Long driverId,
            VehicleVerificationStatus verificationStatus
    );

    // Find all vehicles with a specific verification status
    List<Vehicle> findByVerificationStatus(
            VehicleVerificationStatus verificationStatus
    );
}
