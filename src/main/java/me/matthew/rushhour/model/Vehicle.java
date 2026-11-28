package me.matthew.rushhour.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.util.ArrayList;
import java.util.List;

@Value
@Builder(toBuilder = true)
@Jacksonized
@AllArgsConstructor
public class Vehicle {

    char id;
    Coordinate start;
    int length;
    Orientation orientation;

    @JsonIgnore
    public List<Coordinate> getOccupiedCoordinates() {
        List<Coordinate> coords = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            int r = orientation == Orientation.HORIZONTAL ? start.getRow() : start.getRow() + i;
            int c = orientation == Orientation.HORIZONTAL ? start.getCol() + i : start.getCol();
            coords.add(new Coordinate(r, c));
        }
        return List.copyOf(coords);
    }

    public Vehicle movedBy(Direction direction, int steps) {
        Coordinate newStart = new Coordinate(start.getRow() + direction.getDeltaRow() * steps, start.getCol() + direction.getDeltaCol() * steps);
        return this.toBuilder().start(newStart).build();
    }
}
