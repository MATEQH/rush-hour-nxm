package me.matthew.rushhour.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Value;

@Value
public class ExitPoint {

    char targetVehicleId;
    Coordinate exitCoordinate;

    @JsonCreator
    public ExitPoint(@JsonProperty("targetVehicleId") char targetVehicleId, @JsonProperty("exitCoordinate") Coordinate exitCoordinate) {
        this.targetVehicleId = targetVehicleId;
        this.exitCoordinate = exitCoordinate;
    }
}
