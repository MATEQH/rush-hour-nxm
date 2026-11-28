package me.matthew.rushhour.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.extern.slf4j.Slf4j;
import me.matthew.rushhour.model.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
public class BoardJsonRepository {

    private final ObjectMapper objectMapper;

    public BoardJsonRepository() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public BoardState loadOrDefault(Path path) {
        if (Files.exists(path)) {
            try {
                return loadFromJson(path);
            } catch (Exception e) {
                log.error("Nem sikerült beolvasni a JSON pályát, alapértelmezett indul: {}", e.getMessage());
            }
        } else {
            log.warn("Nem található {}, alapértelmezett 6x12-es pálya indul", path);
        }

        return createDefault6x12Board();
    }

    public BoardState loadFromJson(Path path) throws IOException {
        BoardState state = objectMapper.readValue(path.toFile(), BoardState.class);
        log.info("Pálya betöltve JSON fájlból: {}", path);
        return state;
    }

    public void saveToJson(BoardState state, Path path) throws IOException {
        objectMapper.writeValue(path.toFile(), state);
        log.info("Játékállás elmentve JSON fájlba: {}", path);
    }

    public BoardState createDefault6x12Board() {
        Map<Character, Vehicle> vehicles = new LinkedHashMap<>();
        ;
        vehicles.put('A', new Vehicle('A', new Coordinate(2, 1), 2, Orientation.HORIZONTAL));
        vehicles.put('B', new Vehicle('B', new Coordinate(3, 9), 2, Orientation.HORIZONTAL));
        vehicles.put('C', new Vehicle('C', new Coordinate(1, 4), 3, Orientation.VERTICAL));
        vehicles.put('D', new Vehicle('D', new Coordinate(2, 7), 3, Orientation.VERTICAL));
        vehicles.put('E', new Vehicle('E', new Coordinate(0, 2), 2, Orientation.HORIZONTAL));
        vehicles.put('F', new Vehicle('F', new Coordinate(4, 3), 2, Orientation.HORIZONTAL));

        return BoardState.builder()
                .rows(6)
                .cols(12)
                .vehicles(vehicles)
                .humanExit(new ExitPoint('A', new Coordinate(2, 11)))
                .aiExit(new ExitPoint('B', new Coordinate(3, 0)))
                .build();
    }
}
