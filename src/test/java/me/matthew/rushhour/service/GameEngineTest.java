package me.matthew.rushhour.service;

import me.matthew.rushhour.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {

    private GameEngine engine;
    private BoardState sampleBoard;

    @BeforeEach
    void setup() {
        engine = new GameEngine();
        Vehicle carA = new Vehicle('A', new Coordinate(2, 1), 2, Orientation.HORIZONTAL);
        Vehicle carB = new Vehicle('B', new Coordinate(3, 5), 2, Orientation.HORIZONTAL);
        Vehicle blockerC = new Vehicle('C', new Coordinate(1, 4), 3, Orientation.VERTICAL);

        sampleBoard = BoardState.builder()
                .rows(6)
                .cols(12)
                .vehicles(Map.of('A', carA, 'B', carB, 'C', blockerC))
                .humanExit(new ExitPoint('A', new Coordinate(2, 11)))
                .aiExit(new ExitPoint('B', new Coordinate(3, 0)))
                .build();
    }

    @Test
    void testIsValidMoveShouldReturnTrueWhenPathIsClear() {
        assertTrue(engine.isValidMove(sampleBoard, 'A', Direction.RIGHT, 1));
    }

    @Test
    void testIsValidMoveShouldReturnFalseWhenBlockedByOtherVehicle() {
        assertFalse(engine.isValidMove(sampleBoard, 'A', Direction.RIGHT, 2));
    }

    @Test
    void testIsValidMoveShouldReturnFalseWhenDirectionDoesNotMatchOrientation() {
        assertFalse(engine.isValidMove(sampleBoard, 'A', Direction.UP, 1));
        assertFalse(engine.isValidMove(sampleBoard, 'C', Direction.LEFT, 1));
    }

    @Test
    void testIsValidMoveShouldReturnFalseWhenOutOfBoundsOrNonPositiveSteps() {
        assertFalse(engine.isValidMove(sampleBoard, 'A', Direction.LEFT, 2));
        assertFalse(engine.isValidMove(sampleBoard, 'A', Direction.RIGHT, 0));
        assertFalse(engine.isValidMove(sampleBoard, 'Z', Direction.RIGHT, 1));
    }

    @Test
    void testApplyMoveShouldReturnNewBoardStateWithUpdatedVehicle() {
        BoardState next = engine.applyMove(sampleBoard, 'C', Direction.DOWN, 2);
        assertEquals(new Coordinate(3, 4), next.getVehicles().get('C').start());
        assertEquals(new Coordinate(1, 4), sampleBoard.getVehicles().get('C').start());
    }

    @Test
    void testApplyMoveShouldThrowExceptionOnInvalidMove() {
        assertThrows(IllegalArgumentException.class,
                () -> engine.applyMove(sampleBoard, 'A', Direction.RIGHT, 5));
    }

    @Test
    void testCheckWinnerShouldDetectHumanAndAiVictory() {
        assertTrue(engine.checkWinner(sampleBoard, "Anna").isEmpty());

        BoardState humanWon = sampleBoard.toBuilder()
                .vehicles(Map.of('A', new Vehicle('A', new Coordinate(2, 10), 2, Orientation.HORIZONTAL)))
                .build();
        assertEquals(Optional.of("Anna"), engine.checkWinner(humanWon, "Anna"));

        BoardState aiWon = sampleBoard.toBuilder()
                .vehicles(Map.of('B', new Vehicle('B', new Coordinate(3, 0), 2, Orientation.HORIZONTAL)))
                .build();
        assertEquals(Optional.of("AI"), engine.checkWinner(aiWon, "Anna"));
    }

    @Test
    void testGetValidMovesForVehicleShouldReturnAllReachableSteps() {
        var moves = engine.getValidMovesForVehicle(sampleBoard, 'A');
        assertEquals(2, moves.size());
        assertTrue(engine.getValidMovesForVehicle(sampleBoard, 'Z').isEmpty());
    }

    @Test
    void testDirectionFromCodeShouldParseValidCodesAndThrowOnInvalid() {
        assertEquals(Direction.UP, Direction.fromCode("U"));
        assertEquals(Direction.UP, Direction.fromCode("fel"));
        assertEquals(Direction.DOWN, Direction.fromCode("D"));
        assertEquals(Direction.DOWN, Direction.fromCode("le"));
        assertEquals(Direction.LEFT, Direction.fromCode("L"));
        assertEquals(Direction.LEFT, Direction.fromCode("bal"));
        assertEquals(Direction.RIGHT, Direction.fromCode("R"));
        assertEquals(Direction.RIGHT, Direction.fromCode("jobb"));
        assertThrows(IllegalArgumentException.class, () -> Direction.fromCode("X"));
    }
}
