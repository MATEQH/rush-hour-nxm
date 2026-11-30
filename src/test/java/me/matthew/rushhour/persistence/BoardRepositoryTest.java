package me.matthew.rushhour.persistence;

import me.matthew.rushhour.model.BoardState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardRepositoryTest {

    private final BoardRepository repository = new BoardRepository();

    @Test
    void testSaveAndLoadRoundTrip(@TempDir Path tempDir) throws IOException {
        BoardState original = repository.createDefault6x12Board();
        Path file = tempDir.resolve("saved_board.txt");

        repository.saveToText(original, file);
        BoardState loaded = repository.loadFromText(file);

        assertEquals(original, loaded);
    }

    @Test
    void testLoadDefaultFromResources() {
        assertNotNull(getClass().getResource("/board.txt"), "A /board.txt erőforrásnak léteznie kell a classpath-on");

        BoardState state = repository.loadDefaultFromResources();
        assertNotNull(state);
        assertEquals(6, state.getRows());
        assertEquals(12, state.getCols());
        assertTrue(state.getVehicles().containsKey('A'));
        assertTrue(state.getVehicles().containsKey('B'));
    }

    @Test
    void testLoadOrDefaultLoadsExistingExternalFile(@TempDir Path tempDir) throws IOException {
        Path externalFile = tempDir.resolve("custom_board.txt");
        String content = """
                SIZE 5 8
                HUMAN_EXIT A 2 7
                AI_EXIT B 3 0
                VEHICLE A 2 1 2 HORIZONTAL
                VEHICLE B 3 5 2 HORIZONTAL
                """;
        Files.writeString(externalFile, content);

        BoardState state = repository.loadOrDefault(externalFile);

        assertEquals(5, state.getRows());
        assertEquals(8, state.getCols());
        assertEquals(2, state.getVehicles().size());
    }

    @Test
    void testLoadOrDefaultFallsBackToResourceWhenFileMissing(@TempDir Path tempDir) {
        BoardState expectedDefault = repository.loadDefaultFromResources();
        BoardState actual = repository.loadOrDefault(tempDir.resolve("missing.txt"));

        assertEquals(expectedDefault, actual);
    }

    @Test
    void testLoadThrowsWhenSizeMissing(@TempDir Path tempDir) throws IOException {
        Path invalid = tempDir.resolve("invalid.txt");
        Files.writeString(invalid, "VEHICLE A 2 1 2 HORIZONTAL\n");

        assertThrows(IllegalArgumentException.class, () -> repository.loadFromText(invalid));
    }
}