package me.matthew.rushhour.service;

import me.matthew.rushhour.model.BoardState;
import me.matthew.rushhour.model.Coordinate;
import me.matthew.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RandomBoardGeneratorTest {

    @Test
    void testGenerate6x12BoardShouldCreateValidNonOverlappingBoard() {
        RandomBoardGenerator generator = new RandomBoardGenerator(new Random(123));
        BoardState board = generator.generate6x12Board();

        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
        assertNotNull(board.getVehicles().get('A'));
        assertNotNull(board.getVehicles().get('B'));
        assertTrue(board.getVehicles().size() >= 4);

        Set<Coordinate> allOccupied = new HashSet<>();
        for (Vehicle v : board.getVehicles().values()) {
            for (Coordinate c : v.getOccupiedCoordinates()) {
                assertTrue(c.row() >= 0 && c.row() < 6);
                assertTrue(c.col() >= 0 && c.col() < 12);
                assertTrue(allOccupied.add(c), "Átfedő jármű koordináta: " + c);
            }
        }

        GameEngine engine = new GameEngine();
        assertFalse(engine.checkWinner(board, "Player").isPresent());
    }
}
