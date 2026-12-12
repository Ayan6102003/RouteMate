
package com.example.Route.service;

import com.example.Route.Role;
import com.example.Route.VehicleType;
import com.example.Route.VehicleVerificationStatus;
import com.example.Route.entity.User;
import com.example.Route.entity.Vehicle;
import com.example.Route.repository.UserRepository;
import com.example.Route.repository.VehicleRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    public VehicleService(
            VehicleRepository vehicleRepository,
            UserRepository userRepository,
            CurrentUserService currentUserService) {

        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
    }

    // Register a vehicle for the authenticated driver
    public Vehicle registerVehicle(Vehicle vehicle) {

        validateDriver();

        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle details are required");
        }

        if (vehicle.getRegistrationNumber() == null
                || vehicle.getRegistrationNumber().isBlank()) {
            throw new IllegalArgumentException(
                    "Vehicle registration number is required");
        }

        if (vehicle.getVehicleType() != VehicleType.BIKE) {
            throw new IllegalArgumentException(
                    "Only bikes are allowed on RouteMate");
        }

        Long driverId = currentUserService.getCurrentUserId();

        User driver = userRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found"));

        String registrationNumber = vehicle.getRegistrationNumber().trim();

        if (vehicleRepository.existsByRegistrationNumber(registrationNumber)) {
            throw new IllegalArgumentException(
                    "This vehicle is already registered");
        }

        vehicle.setRegistrationNumber(registrationNumber);
        vehicle.setDriver(driver);
        vehicle.setVerificationStatus(VehicleVerificationStatus.PENDING);

        return vehicleRepository.save(vehicle);
    }

    // Get all registered vehicles
    @Transactional(readOnly = true)
    public List<Vehicle> getAllVehicles() {
        validateReadAccess();
        return vehicleRepository.findAll();
    }

    // Get vehicle by ID
    @Transactional(readOnly = true)
    public Vehicle getVehicleById(Long vehicleId) {
        validateReadAccess();

        return vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));
    }

    // Get vehicles belonging to a driver
    @Transactional(readOnly = true)
    public List<Vehicle> getVehiclesByDriver(Long driverId) {
        validateDriverReadAccess(driverId);
        return vehicleRepository.findByDriverId(driverId);
    }

    // Get only verified vehicles belonging to a driver
    @Transactional(readOnly = true)
    public List<Vehicle> getVerifiedVehiclesByDriver(Long driverId) {
        validateDriverReadAccess(driverId);

        return vehicleRepository.findByDriverIdAndVerificationStatus(
                driverId,
                VehicleVerificationStatus.VERIFIED);
    }

    // Update vehicle information - owner only
    public Vehicle updateVehicle(Long vehicleId, Vehicle updatedVehicle) {

        validateDriver();

        if (updatedVehicle == null) {
            throw new IllegalArgumentException(
                    "Vehicle details are required");
        }

        Vehicle existingVehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        validateVehicleOwnership(existingVehicle);

        if (updatedVehicle.getVehicleType() != null
                && updatedVehicle.getVehicleType() != VehicleType.BIKE) {
            throw new IllegalArgumentException(
                    "Only bikes are allowed on RouteMate");
        }

        if (updatedVehicle.getRegistrationNumber() != null
                && !updatedVehicle.getRegistrationNumber().isBlank()) {

            String newRegistrationNumber =
                    updatedVehicle.getRegistrationNumber().trim();

            if (!newRegistrationNumber.equalsIgnoreCase(
                    existingVehicle.getRegistrationNumber())) {

                if (vehicleRepository.existsByRegistrationNumber(
                        newRegistrationNumber)) {
                    throw new IllegalArgumentException(
                            "This registration number is already registered");
                }

                existingVehicle.setRegistrationNumber(newRegistrationNumber);
                existingVehicle.setVerificationStatus(
                        VehicleVerificationStatus.PENDING);
            }
        }

        if (updatedVehicle.getManufacturer() != null) {
            existingVehicle.setManufacturer(updatedVehicle.getManufacturer());
        }

        if (updatedVehicle.getModel() != null) {
            existingVehicle.setModel(updatedVehicle.getModel());
        }

        if (updatedVehicle.getColor() != null) {
            existingVehicle.setColor(updatedVehicle.getColor());
        }

        return vehicleRepository.save(existingVehicle);
    }

    // Delete a vehicle - owner only
    public void deleteVehicle(Long vehicleId) {

        validateDriver();

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        validateVehicleOwnership(vehicle);
        vehicleRepository.delete(vehicle);
    }

    // ADMIN: View all pending vehicle verification requests
    @Transactional(readOnly = true)
    public List<Vehicle> getPendingVehicles() {

        validateAdmin();

        return vehicleRepository.findByVerificationStatus(
                VehicleVerificationStatus.PENDING);
    }

    // ADMIN: Approve a pending vehicle
    public Vehicle approveVehicle(Long vehicleId) {

        validateAdmin();

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        if (vehicle.getVerificationStatus()
                != VehicleVerificationStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending vehicles can be approved");
        }

        vehicle.setVerificationStatus(VehicleVerificationStatus.VERIFIED);

        return vehicleRepository.save(vehicle);
    }

    // ADMIN: Reject a pending vehicle
    public Vehicle rejectVehicle(Long vehicleId) {

        validateAdmin();

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        if (vehicle.getVerificationStatus()
                != VehicleVerificationStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending vehicles can be rejected");
        }

        vehicle.setVerificationStatus(VehicleVerificationStatus.REJECTED);

        return vehicleRepository.save(vehicle);
    }

    // Validate authenticated driver
    private void validateDriver() {

        if (!Role.DRIVER.name().equals(
                currentUserService.getCurrentUserRole())) {

            throw new AccessDeniedException(
                    "Only drivers can manage vehicles");
        }
    }

    // Validate authenticated admin
    private void validateAdmin() {

        if (!Role.ADMIN.name().equals(
                currentUserService.getCurrentUserRole())) {

            throw new AccessDeniedException(
                    "Only admins can verify vehicles");
        }
    }

    // Validate vehicle ownership
    private void validateVehicleOwnership(Vehicle vehicle) {

        Long currentUserId = currentUserService.getCurrentUserId();

        if (vehicle.getDriver() == null
                || !currentUserId.equals(vehicle.getDriver().getId())) {

            throw new AccessDeniedException(
                    "You can only manage your own vehicles");
        }
    }

    // Validate access to vehicle browsing endpoints
    private void validateReadAccess() {

        String role = currentUserService.getCurrentUserRole();

        if (!Role.DRIVER.name().equals(role)
                && !Role.PASSENGER.name().equals(role)
                && !Role.ADMIN.name().equals(role)) {

            throw new AccessDeniedException(
                    "You are not authorized to view vehicles");
        }
    }

    // Drivers can view only their own vehicles.
    // Passengers and admins can view any driver's vehicles.
    private void validateDriverReadAccess(Long driverId) {

        validateReadAccess();

        if (driverId == null) {
            throw new IllegalArgumentException("Driver ID is required");
        }

        if (Role.DRIVER.name().equals(
                currentUserService.getCurrentUserRole())
                && !currentUserService.getCurrentUserId().equals(driverId)) {

            throw new AccessDeniedException(
                    "Drivers can only view their own vehicles");
        }
    }
}
