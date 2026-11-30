package me.matthew.rushhour.persistence;

import lombok.extern.slf4j.Slf4j;
import me.matthew.rushhour.model.BoardState;
import me.matthew.rushhour.model.Coordinate;
import me.matthew.rushhour.model.ExitPoint;
import me.matthew.rushhour.model.Orientation;
import me.matthew.rushhour.model.Vehicle;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class BoardRepository {

    private static final String DEFAULT_BOARD_RESOURCE = "/board.txt";

    public BoardState loadDefaultFromResources() {
        try (InputStream is = getClass().getResourceAsStream(DEFAULT_BOARD_RESOURCE)) {
            if (is == null) {
                log.warn("Nem található a beépített {} erőforrás, beégetett 6x12-es pálya indul.", DEFAULT_BOARD_RESOURCE);
                return createDefault6x12Board();
            }
            List<String> lines = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines()
                    .toList();
            BoardState state = parseLines(lines);
            log.info("Alapértelmezett pálya betöltve a JAR erőforrásokból ({})", DEFAULT_BOARD_RESOURCE);
            return state;
        } catch (Exception e) {
            log.error("Hiba a beépített pálya beolvasásakor, beégetett pálya indul: {}", e.getMessage());
            return createDefault6x12Board();
        }
    }

    public BoardState loadOrDefault(Path path) {
        if (Files.exists(path)) {
            try {
                return loadFromText(path);
            } catch (Exception e) {
                log.error("Nem sikerült beolvasni a külső TXT pályát ({}), alapértelmezett indul: {}", path, e.getMessage());
            }
        } else {
            log.warn("Nem található külső fájl: {}, alapértelmezett pálya indul.", path.toAbsolutePath());
        }

        return loadDefaultFromResources();
    }

    public BoardState loadFromText(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        BoardState state = parseLines(lines);
        log.info("Pálya betöltve külső TXT fájlból: {}", path);
        return state;
    }

    private BoardState parseLines(List<String> lines) {
        Integer rows = null;
        Integer cols = null;
        ExitPoint humanExit = null;
        ExitPoint aiExit = null;
        Map<Character, Vehicle> vehicles = new LinkedHashMap<>();

        for (int i = 0; i < lines.size(); i++) {
            String trimmed = lines.get(i).trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }

            String[] tokens = trimmed.split("\\s+");
            String keyword = tokens[0].toUpperCase();

            switch (keyword) {
                case "SIZE" -> {
                    requireTokenCount(tokens, 3, i + 1);
                    rows = Integer.parseInt(tokens[1]);
                    cols = Integer.parseInt(tokens[2]);
                }
                case "HUMAN_EXIT" -> {
                    requireTokenCount(tokens, 4, i + 1);
                    humanExit = parseExitPoint(tokens);
                }
                case "AI_EXIT" -> {
                    requireTokenCount(tokens, 4, i + 1);
                    aiExit = parseExitPoint(tokens);
                }
                case "VEHICLE" -> {
                    requireTokenCount(tokens, 6, i + 1);
                    Vehicle vehicle = parseVehicle(tokens);
                    vehicles.put(vehicle.id(), vehicle);
                }
                default -> throw new IllegalArgumentException(
                        "Ismeretlen kulcsszó a(z) " + (i + 1) + ". sorban: " + tokens[0]);
            }
        }

        if (rows == null || cols == null) {
            throw new IllegalArgumentException("Hiányzik a kötelező SIZE sor a TXT fájlból!");
        }

        return BoardState.builder()
                .rows(rows)
                .cols(cols)
                .vehicles(vehicles)
                .humanExit(humanExit)
                .aiExit(aiExit)
                .build();
    }

    public void saveToText(BoardState state, Path path) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("# Rush Hour NxM palya es jatekallas");
        lines.add(String.format("SIZE %d %d", state.getRows(), state.getCols()));

        if (state.getHumanExit() != null) {
            lines.add(formatExit("HUMAN_EXIT", state.getHumanExit()));
        }
        if (state.getAiExit() != null) {
            lines.add(formatExit("AI_EXIT", state.getAiExit()));
        }

        for (Vehicle v : state.getVehicles().values()) {
            lines.add(String.format("VEHICLE %c %d %d %d %s",
                    v.id(), v.start().row(), v.start().col(), v.length(), v.orientation().name()));
        }

        Files.write(path, lines, StandardCharsets.UTF_8);
        log.info("Játékállás elmentve TXT fájlba: {}", path);
    }

    public BoardState createDefault6x12Board() {
        Map<Character, Vehicle> vehicles = new LinkedHashMap<>();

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

    private void requireTokenCount(String[] tokens, int expected, int lineNumber) {
        if (tokens.length != expected) {
            throw new IllegalArgumentException(
                    "Hibás formátum a(z) " + lineNumber + ". sorban: " + String.join(" ", tokens));
        }
    }

    private ExitPoint parseExitPoint(String[] tokens) {
        char targetId = Character.toUpperCase(tokens[1].charAt(0));
        int row = Integer.parseInt(tokens[2]);
        int col = Integer.parseInt(tokens[3]);
        return new ExitPoint(targetId, new Coordinate(row, col));
    }

    private Vehicle parseVehicle(String[] tokens) {
        char id = Character.toUpperCase(tokens[1].charAt(0));
        int row = Integer.parseInt(tokens[2]);
        int col = Integer.parseInt(tokens[3]);
        int length = Integer.parseInt(tokens[4]);
        Orientation orientation = Orientation.valueOf(tokens[5].toUpperCase());
        return new Vehicle(id, new Coordinate(row, col), length, orientation);
    }

    private String formatExit(String key, ExitPoint exit) {
        return String.format("%s %c %d %d",
                key, exit.targetVehicleId(), exit.exitCoordinate().row(), exit.exitCoordinate().col());
    }
}