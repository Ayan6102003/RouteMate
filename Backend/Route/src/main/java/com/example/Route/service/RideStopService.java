
package com.example.Route.service;

import com.example.Route.entity.Ride;
import com.example.Route.entity.RideStop;
import com.example.Route.repository.RideRepository;
import com.example.Route.repository.RideStopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RideStopService {

    private final RideStopRepository rideStopRepository;
    private final RideRepository rideRepository;

    public RideStopService(RideStopRepository rideStopRepository,
                           RideRepository rideRepository) {
        this.rideStopRepository = rideStopRepository;
        this.rideRepository = rideRepository;
    }

    // Add a stop to a ride
    public RideStop addStop(Long rideId, RideStop stop) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found"));

        if (ride.getStatus() != com.example.Route.RideStatus.SCHEDULED) {
            throw new RuntimeException(
                    "Stops can only be added to scheduled rides");
        }

        if (stop.getStopOrder() == null || stop.getStopOrder() <= 0) {
            throw new RuntimeException(
                    "Stop order must be greater than zero");
        }

        if (rideStopRepository.existsByRideIdAndStopOrder(
                rideId, stop.getStopOrder())) {
            throw new RuntimeException(
                    "A stop with this order already exists");
        }

        stop.setRide(ride);

        return rideStopRepository.save(stop);
    }

    // Get all stops of a ride in ascending order
    @Transactional(readOnly = true)
    public List<RideStop> getStopsByRide(Long rideId) {

        if (!rideRepository.existsById(rideId)) {
            throw new RuntimeException("Ride not found");
        }

        return rideStopRepository.findByRideIdOrderByStopOrderAsc(rideId);
    }

    // Get a particular stop
    @Transactional(readOnly = true)
    public RideStop getStopById(Long rideId, Long stopId) {

        return rideStopRepository.findByIdAndRideId(stopId, rideId)
                .orElseThrow(() ->
                        new RuntimeException("Stop not found for this ride"));
    }

    // Update a stop
    public RideStop updateStop(Long rideId,
                               Long stopId,
                               RideStop updatedStop) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found"));

        if (ride.getStatus() != com.example.Route.RideStatus.SCHEDULED) {
            throw new RuntimeException(
                    "Stops can only be updated for scheduled rides");
        }

        RideStop existingStop = getStopById(rideId, stopId);

        if (updatedStop.getLocationName() != null) {
            existingStop.setLocationName(updatedStop.getLocationName());
        }

        if (updatedStop.getLatitude() != null) {
            existingStop.setLatitude(updatedStop.getLatitude());
        }

        if (updatedStop.getLongitude() != null) {
            existingStop.setLongitude(updatedStop.getLongitude());
        }

        if (updatedStop.getStopType() != null) {
            existingStop.setStopType(updatedStop.getStopType());
        }

        if (updatedStop.getStopOrder() != null) {

            if (updatedStop.getStopOrder() <= 0) {
                throw new RuntimeException(
                        "Stop order must be greater than zero");
            }

            if (!updatedStop.getStopOrder()
                    .equals(existingStop.getStopOrder())
                    && rideStopRepository.existsByRideIdAndStopOrder(
                    rideId, updatedStop.getStopOrder())) {

                throw new RuntimeException(
                        "A stop with this order already exists");
            }

            existingStop.setStopOrder(updatedStop.getStopOrder());
        }

        return rideStopRepository.save(existingStop);
    }

    // Delete a stop
    public void deleteStop(Long rideId, Long stopId) {

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found"));

        if (ride.getStatus() != com.example.Route.RideStatus.SCHEDULED) {
            throw new RuntimeException(
                    "Stops can only be deleted from scheduled rides");
        }

        RideStop stop = getStopById(rideId, stopId);

        rideStopRepository.delete(stop);
    }
}
