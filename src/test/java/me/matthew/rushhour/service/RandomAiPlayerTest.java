package me.matthew.rushhour.service;

import me.matthew.rushhour.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RandomAiPlayerTest {

    @Mock
    private GameEngine engine;

    @Test
    void testChooseMoveShouldPickValidMoveWhenAvailable() {
        Vehicle v = new Vehicle('B', new Coordinate(3, 4), 2, Orientation.HORIZONTAL);
        BoardState state = BoardState.builder()
                .rows(6)
                .cols(12)
                .vehicles(Map.of('B', v))
                .build();

        GameEngine.MoveOption expected = new GameEngine.MoveOption('B', Direction.LEFT, 2);
        when(engine.getValidMovesForVehicle(state, 'B')).thenReturn(List.of(expected));

        RandomAiPlayer ai = new RandomAiPlayer(engine, new Random(42));
        Optional<GameEngine.MoveOption> chosen = ai.chooseMove(state);

        assertTrue(chosen.isPresent());
        assertEquals(expected, chosen.get());
    }

    @Test
    void testChooseMoveShouldReturnEmptyWhenNoVehicleCanMove() {
        Vehicle v = new Vehicle('B', new Coordinate(3, 4), 2, Orientation.HORIZONTAL);
        BoardState state = BoardState.builder()
                .rows(6)
                .cols(12)
                .vehicles(Map.of('B', v))
                .build();

        when(engine.getValidMovesForVehicle(state, 'B')).thenReturn(List.of());

        RandomAiPlayer ai = new RandomAiPlayer(engine, new Random(42));
        assertTrue(ai.chooseMove(state).isEmpty());
    }
}
