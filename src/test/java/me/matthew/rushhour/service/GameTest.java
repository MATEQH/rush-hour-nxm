package me.matthew.rushhour.service;

import me.matthew.rushhour.model.BoardState;
import me.matthew.rushhour.model.Coordinate;
import me.matthew.rushhour.model.ExitPoint;
import me.matthew.rushhour.model.Orientation;
import me.matthew.rushhour.model.Vehicle;
import me.matthew.rushhour.persistence.BoardJsonRepository;
import me.matthew.rushhour.persistence.HighScoreRepository;
import me.matthew.rushhour.ui.ConsoleRenderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameTest {

    @Mock
    private BoardJsonRepository jsonRepo;

    @Mock
    private RandomBoardGenerator boardGenerator;

    @Mock
    private HighScoreRepository highScoreRepo;

    @Mock
    private RandomAiPlayer aiPlayer;

    @Test
    void testGameLoopCommandsAndWinFlow(@TempDir Path tempDir) {
        Vehicle carA = new Vehicle('A', new Coordinate(2, 8), 2, Orientation.HORIZONTAL);
        BoardState board = BoardState.builder()
                .rows(6)
                .cols(12)
                .vehicles(Map.of('A', carA))
                .humanExit(new ExitPoint('A', new Coordinate(2, 11)))
                .build();

        when(boardGenerator.generate6x12Board()).thenReturn(board);
        when(highScoreRepo.getTopScores()).thenReturn(Map.of("TesztElek", 1));

        Path savePath = tempDir.resolve("save.json");
        String simulatedInput = String.join("\n",
                "TesztElek",
                "2",
                "SCORES",
                "ROSSZ PARANCS",
                "SAVE " + savePath,
                "A R 2"
        ) + "\n";

        InputStream originalIn = System.in;
        try {
            System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));
            Game game = new Game(new GameEngine(), aiPlayer, jsonRepo, boardGenerator, highScoreRepo, new ConsoleRenderer());
            game.start();
        } finally {
            System.setIn(originalIn);
        }

        verify(highScoreRepo).recordWin("TesztElek");
    }

    @Test
    void testGameStartWithFileLoadAndImmediateExit() {
        BoardState board = BoardState.builder()
                .rows(6)
                .cols(12)
                .vehicles(Map.of('A', new Vehicle('A', new Coordinate(2, 1), 2, Orientation.HORIZONTAL)))
                .build();

        when(jsonRepo.loadOrDefault(any())).thenReturn(board);

        String simulatedInput = "\n1\n\nEXIT\n";
        InputStream originalIn = System.in;
        try {
            System.setIn(new ByteArrayInputStream(simulatedInput.getBytes(StandardCharsets.UTF_8)));
            Game game = new Game(new GameEngine(), aiPlayer, jsonRepo, boardGenerator, highScoreRepo, new ConsoleRenderer());
            game.start();
        } finally {
            System.setIn(originalIn);
        }

        verify(jsonRepo).loadOrDefault(Path.of("board.json"));
    }
}