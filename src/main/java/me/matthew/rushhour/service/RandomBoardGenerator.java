package me.matthew.rushhour.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.matthew.rushhour.model.BoardState;
import me.matthew.rushhour.model.Coordinate;
import me.matthew.rushhour.model.ExitPoint;
import me.matthew.rushhour.model.Orientation;
import me.matthew.rushhour.model.Vehicle;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;

@Slf4j
@RequiredArgsConstructor
public class RandomBoardGenerator {

    private static final int DEFAULT_ROWS = 6;
    private static final int DEFAULT_COLS = 12;

    private final Random random;

    public BoardState generate6x12Board() {
        Map<Character, Vehicle> vehicles = new LinkedHashMap<>();
        Set<Coordinate> occupied = new HashSet<>();

        int humanRow = 2;
        int aiRow = 3;

        int aStartCol = random.nextInt(3);
        Vehicle carA = new Vehicle('A', new Coordinate(humanRow, aStartCol), 2, Orientation.HORIZONTAL);
        placeVehicle(carA, vehicles, occupied);

        int bStartCol = DEFAULT_COLS - 3 - random.nextInt(2);
        Vehicle carB = new Vehicle('B', new Coordinate(aiRow, bStartCol), 2, Orientation.HORIZONTAL);
        placeVehicle(carB, vehicles, occupied);

        char nextId = 'C';

        int blockerCol1 = aStartCol + 2 + random.nextInt(3);
        Vehicle blocker1 = new Vehicle(nextId, new Coordinate(1, blockerCol1), 3, Orientation.VERTICAL);
        if (canPlace(blocker1, occupied)) {
            placeVehicle(blocker1, vehicles, occupied);
            nextId++;
        }

        int blockerCol2 = bStartCol - 1 - random.nextInt(3);
        Vehicle blocker2 = new Vehicle(nextId, new Coordinate(2, blockerCol2), 3, Orientation.VERTICAL);
        if (canPlace(blocker2, occupied)) {
            placeVehicle(blocker2, vehicles, occupied);
            nextId++;
        }

        int extraVehicles = 3 + random.nextInt(3);
        int attempts = 0;

        while (vehicles.size() < 4 + extraVehicles && attempts < 100) {
            attempts++;
            Orientation orientation = random.nextBoolean() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
            int length = random.nextBoolean() ? 2 : 3;

            int maxRow = orientation == Orientation.VERTICAL ? DEFAULT_ROWS - length : DEFAULT_ROWS - 1;
            int maxCol = orientation == Orientation.HORIZONTAL ? DEFAULT_COLS - length : DEFAULT_COLS - 1;

            int r = random.nextInt(maxRow + 1);
            int c = random.nextInt(maxCol + 1);

            if (orientation == Orientation.HORIZONTAL && (r == humanRow || r == aiRow)) {
                continue;
            }

            Vehicle candidate = new Vehicle(nextId, new Coordinate(r, c), length, orientation);
            if (canPlace(candidate, occupied)) {
                placeVehicle(candidate, vehicles, occupied);
                nextId++;
            }
        }

        log.info("Véletlenszerű 6x12-es pálya legenerálva {} járművel.", vehicles.size());

        return BoardState.builder()
                .rows(DEFAULT_ROWS)
                .cols(DEFAULT_COLS)
                .vehicles(vehicles)
                .humanExit(new ExitPoint('A', new Coordinate(humanRow, DEFAULT_COLS - 1)))
                .aiExit(new ExitPoint('B', new Coordinate(aiRow, 0)))
                .build();
    }

    private boolean canPlace(Vehicle vehicle, Set<Coordinate> occupied) {
        for (Coordinate coord : vehicle.getOccupiedCoordinates()) {
            if (coord.row() < 0 || coord.row() >= DEFAULT_ROWS
                    || coord.col() < 0 || coord.col() >= DEFAULT_COLS) {
                return false;
            }
            if (occupied.contains(coord)) {
                return false;
            }
        }
        return true;
    }

    private void placeVehicle(Vehicle vehicle, Map<Character, Vehicle> vehicles, Set<Coordinate> occupied) {
        vehicles.put(vehicle.id(), vehicle);
        occupied.addAll(vehicle.getOccupiedCoordinates());
    }
}