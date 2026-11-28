package me.matthew.rushhour.service;

import lombok.extern.slf4j.Slf4j;
import me.matthew.rushhour.model.*;

import java.util.*;

@Slf4j
public class GameEngine {

    public boolean isValidMove(BoardState state, char vehicleId, Direction direction, int steps) {
        if (steps <= 0) return false;

        Vehicle vehicle = state.getVehicles().get(Character.toUpperCase(vehicleId));
        if (vehicle == null) return false;
        if (!isDirectionAllowed(vehicle.getOrientation(), direction)) return false;

        for (int step = 1; step <= steps; step++) {
            Vehicle candidate = vehicle.movedBy(direction, step);
            if (isOutOfBounds(state, candidate) || collidesWithOthers(state, candidate)) return false;
        }

        return true;
    }

    public BoardState applyMove(BoardState state, char vehicleId, Direction direction, int steps) {
        char normalizedId = Character.toUpperCase(vehicleId);
        if (!isValidMove(state, normalizedId, direction, steps)) {
            log.warn("Invalid move attempt: vehicle={}, direction={}, steps={}", normalizedId, direction, steps);
            throw new IllegalArgumentException("Érvénytelen csúsztatás!");
        }

        Map<Character, Vehicle> updated = new LinkedHashMap<>(state.getVehicles());
        Vehicle moved = updated.get(normalizedId).movedBy(direction, steps);
        updated.put(normalizedId, moved);

        log.info("Move applied: vehicle={}, direction={}, steps={}", normalizedId, direction, steps);
        return state.toBuilder().vehicles(updated).build();
    }

    public List<MoveOption> getValidMovesForVehicle(BoardState state, char vehicleId) {
        Vehicle vehicle = state.getVehicles().get(Character.toUpperCase(vehicleId));
        if (vehicle == null) return List.of();

        List<Direction> dirs = vehicle.getOrientation() == Orientation.HORIZONTAL ? List.of(Direction.LEFT, Direction.RIGHT) : List.of(Direction.UP, Direction.DOWN);
        int maxSteps = Math.max(state.getRows(), state.getCols());
        List<MoveOption> validMoves = new ArrayList<>();

        for (Direction dir : dirs) {
            for (int step = 1; step <= maxSteps; step++) {
                if (isValidMove(state, vehicle.getId(), dir, step)) {
                    validMoves.add(new MoveOption(vehicle.getId(), dir, step));
                } else break;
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
        if (exitPoint == null) return false;

        Vehicle target = state.getVehicles().get(exitPoint.getTargetVehicleId());
        if (target == null) return false;

        return target.getOccupiedCoordinates().contains(exitPoint.getExitCoordinate());
    }

    private boolean isDirectionAllowed(Orientation orientation, Direction direction) {
        if (orientation == Orientation.HORIZONTAL) {
            return direction == Direction.LEFT || direction == Direction.RIGHT;
        }
        return direction == Direction.UP || direction == Direction.DOWN;
    }

    private boolean isOutOfBounds(BoardState state, Vehicle vehicle) {
        for (Coordinate coord : vehicle.getOccupiedCoordinates()) {
            if (coord.getRow() < 0 || coord.getRow() >= state.getRows() || coord.getCol() < 0 || coord.getCol() >= state.getCols()) {
                return true;
            }
        }
        return false;
    }

    private boolean collidesWithOthers(BoardState state, Vehicle vehicle) {
        List<Coordinate> movingCoords = vehicle.getOccupiedCoordinates();
        for (Vehicle other : state.getVehicles().values()) {
            if (other.getId() != vehicle.getId()) continue;

            for (Coordinate c : other.getOccupiedCoordinates()) {
                if (movingCoords.contains(c)) return true;
            }
        }
        return false;
    }

    public record MoveOption(char vehicleId, Direction direction, int steps) {}
}
