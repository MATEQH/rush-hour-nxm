package me.matthew.rushhour.model;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Value
@Builder(toBuilder = true)
@Jacksonized
public class BoardState {

    int rows;
    int cols;
    Map<Character, Vehicle> vehicles;
    ExitPoint humanExit;
    ExitPoint aiExit;

    public Map<Character, Vehicle> getVehicles() {
        return vehicles == null ? Collections.emptyMap() : Collections.unmodifiableMap(new LinkedHashMap<>(vehicles));
    }
}
