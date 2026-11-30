package me.matthew.rushhour.persistence;

import me.matthew.rushhour.model.BoardState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
    void testLoadOrDefaultReturnsDefaultWhenFileMissing(@TempDir Path tempDir) {
        BoardState state = repository.loadOrDefault(tempDir.resolve("missing.txt"));
        assertEquals(6, state.getRows());
        assertEquals(12, state.getCols());
        assertEquals(6, state.getVehicles().size());
    }

    @Test
    void testLoadThrowsWhenSizeMissing(@TempDir Path tempDir) throws IOException {
        Path invalid = tempDir.resolve("invalid.txt");
        java.nio.file.Files.writeString(invalid, "VEHICLE A 2 1 2 HORIZONTAL\n");

        assertThrows(IllegalArgumentException.class, () -> repository.loadFromText(invalid));
    }
}
