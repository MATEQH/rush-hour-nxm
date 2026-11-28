package me.matthew.rushhour.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public record ExitPoint(char targetVehicleId, Coordinate exitCoordinate) {

    @JsonCreator
    public ExitPoint(@JsonProperty("targetVehicleId") char targetVehicleId, @JsonProperty("exitCoordinate") Coordinate exitCoordinate) {
        this.targetVehicleId = targetVehicleId;
        this.exitCoordinate = exitCoordinate;
    }
}
