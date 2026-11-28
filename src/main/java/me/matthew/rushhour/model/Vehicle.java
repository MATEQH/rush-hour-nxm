package me.matthew.rushhour.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

import java.util.ArrayList;
import java.util.List;

@Builder(toBuilder = true)
@Jacksonized
public record Vehicle(char id, Coordinate start, int length, Orientation orientation) {

    @JsonIgnore
    public List<Coordinate> getOccupiedCoordinates() {
        List<Coordinate> coords = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            int r = orientation == Orientation.HORIZONTAL ? start.row() : start.row() + i;
            int c = orientation == Orientation.HORIZONTAL ? start.col() + i : start.col();
            coords.add(new Coordinate(r, c));
        }
        return List.copyOf(coords);
    }

    public Vehicle movedBy(Direction direction, int steps) {
        Coordinate newStart = new Coordinate(start.row() + direction.getDeltaRow() * steps, start.col() + direction.getDeltaCol() * steps);
        return this.toBuilder().start(newStart).build();
    }
}
