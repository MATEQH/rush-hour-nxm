package me.matthew.rushhour.service;

import lombok.extern.slf4j.Slf4j;
import me.matthew.rushhour.model.*;

import java.util.*;

@Slf4j
public class GameEngine {

    public boolean isValidMove(BoardState state, char vehicleId, Direction direction, int steps) {
        if (steps <= 0) {
            return false;
        }

        Vehicle vehicle = state.getVehicles().get(Character.toUpperCase(vehicleId));
        if (vehicle == null) {
            return false;
        }
        if (!isDirectionAllowed(vehicle.orientation(), direction)) {
            return false;
        }

        for (int step = 1; step <= steps; step++) {
            Vehicle candidate = vehicle.movedBy(direction, step);
            if (isOutOfBounds(state, candidate) || collidesWithOthers(state, candidate)) {
                return false;
            }
        }

        return true;
    }

    public BoardState applyMove(BoardState state, char vehicleId, Direction direction, int steps) {
        char normalizedId = Character.toUpperCase(vehicleId);
        if (!isValidMove(state, normalizedId, direction, steps)) {
            log.warn("Érvénytelen csúsztatás: vehicle={}, direction={}, steps={}", normalizedId, direction, steps);
            throw new IllegalArgumentException("Érvénytelen csúsztatás!");
        }

        Map<Character, Vehicle> updated = new LinkedHashMap<>(state.getVehicles());
        Vehicle moved = updated.get(normalizedId).movedBy(direction, steps);
        updated.put(normalizedId, moved);

        log.info("Lépés végrehajtva: vehicle={}, direction={}, steps={}", normalizedId, direction, steps);
        return state.toBuilder().vehicles(updated).build();
    }

    public List<MoveOption> getValidMovesForVehicle(BoardState state, char vehicleId) {
        Vehicle vehicle = state.getVehicles().get(Character.toUpperCase(vehicleId));
        if (vehicle == null) {
            return List.of();
        }

        List<Direction> dirs = vehicle.orientation() == Orientation.HORIZONTAL ? List.of(Direction.LEFT, Direction.RIGHT) : List.of(Direction.UP, Direction.DOWN);
        int maxSteps = Math.max(state.getRows(), state.getCols());
        List<MoveOption> validMoves = new ArrayList<>();

        for (Direction dir : dirs) {
            for (int step = 1; step <= maxSteps; step++) {
                if (isValidMove(state, vehicle.id(), dir, step)) {
                    validMoves.add(new MoveOption(vehicle.id(), dir, step));
                } else {
                    break;
                }
            }
        }

        return validMoves;
    }

    public Optional<String> checkWinner(BoardState state, String humanName) {
        if (hasReachedExit(state, state.getHumanExit())) {
            return Optional.of(humanName);
        }
        if (hasReachedExit(state, state.getAiExit())) {
            return Optional.of("AI");
        }
        return Optional.empty();
    }

    private boolean hasReachedExit(BoardState state, ExitPoint exitPoint) {
        if (exitPoint == null) {
            return false;
        }

        Vehicle target = state.getVehicles().get(exitPoint.targetVehicleId());
        if (target == null) {
            return false;
        }

        return target.getOccupiedCoordinates().contains(exitPoint.exitCoordinate());
    }

    private boolean isDirectionAllowed(Orientation orientation, Direction direction) {
        if (orientation == Orientation.HORIZONTAL) {
            return direction == Direction.LEFT || direction == Direction.RIGHT;
        }
        return direction == Direction.UP || direction == Direction.DOWN;
    }

    private boolean isOutOfBounds(BoardState state, Vehicle vehicle) {
        for (Coordinate coord : vehicle.getOccupiedCoordinates()) {
            if (coord.row() < 0 || coord.row() >= state.getRows() || coord.col() < 0 || coord.col() >= state.getCols()) {
                return true;
            }
        }
        return false;
    }

    private boolean collidesWithOthers(BoardState state, Vehicle vehicle) {
        List<Coordinate> movingCoords = vehicle.getOccupiedCoordinates();
        for (Vehicle other : state.getVehicles().values()) {
            if (other.id() == vehicle.id()) {
                continue;
            }

            for (Coordinate c : other.getOccupiedCoordinates()) {
                if (movingCoords.contains(c)) {
                    return true;
                }
            }
        }
        return false;
    }

    public record MoveOption(char vehicleId, Direction direction, int steps) {}
}
