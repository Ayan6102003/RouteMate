
package com.example.Route.repository;

import com.example.Route.entity.RideStop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RideStopRepository extends JpaRepository<RideStop, Long> {

    // Find all stops belonging to a particular ride
    List<RideStop> findByRideIdOrderByStopOrderAsc(Long rideId);

    // Find a particular stop within a ride
    Optional<RideStop> findByIdAndRideId(Long id, Long rideId);

    // Find stops belonging to multiple rides
    List<RideStop> findByRideIdIn(List<Long> rideIds);

    // Check whether a stop order already exists for a ride
    boolean existsByRideIdAndStopOrder(Long rideId, Integer stopOrder);

    // Delete all stops associated with a ride
    void deleteByRideId(Long rideId);
}
