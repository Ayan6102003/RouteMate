
package com.example.Route.dto;

import com.example.Route.StopType;
import com.example.Route.entity.RideStop;

public record RideStopResponse(

        Long id,
        String locationName,
        Double latitude,
        Double longitude,
        Integer stopOrder,
        StopType stopType

) {
    public static RideStopResponse from(RideStop stop) {
        return new RideStopResponse(
                stop.getId(),
                stop.getLocationName(),
                stop.getLatitude(),
                stop.getLongitude(),
                stop.getStopOrder(),
                stop.getStopType()
        );
    }
}
