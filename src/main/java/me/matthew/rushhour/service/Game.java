package me.matthew.rushhour.service;

import lombok.RequiredArgsConstructor;
import me.matthew.rushhour.model.BoardState;
import me.matthew.rushhour.model.Direction;
import me.matthew.rushhour.persistence.BoardJsonRepository;
import me.matthew.rushhour.persistence.HighScoreRepository;
import me.matthew.rushhour.ui.ConsoleRenderer;

import java.nio.file.Path;
import java.util.Optional;
import java.util.Scanner;

@RequiredArgsConstructor
public class Game {

    private final GameEngine engine;
    private final RandomAiPlayer aiPlayer;
    private final BoardJsonRepository jsonRepo;
    private final RandomBoardGenerator boardGenerator;
    private final HighScoreRepository highScoreRepo;
    private final ConsoleRenderer renderer;

    public void start() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Add meg a játékosneved: ");
        String playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) {
            playerName = "Jatekos";
        }

        BoardState state = selectInitialBoard(scanner);

        System.out.println("\n=== RUSH HOUR NxM (Humán [A] vs AI [B]) ===");
        System.out.println("Parancsok:");
        System.out.println("  <Jármű> <Irány: U/D/L/R> <Lépésszám>  (pl.: A R 3)");
        System.out.println("  SAVE <fájlnév.json>  - Állás mentése JSON fájlba");
        System.out.println("  LOAD <fájlnév.json>  - Állás betöltése JSON fájlból");
        System.out.println("  SCORES               - High Score táblázat");
        System.out.println("  EXIT                 - Kilépés\n");

        while (true) {
            System.out.println(renderer.render(state));

            Optional<String> winner = engine.checkWinner(state, playerName);
            if (winner.isPresent()) {
                handleWin(winner.get());
                break;
            }

            System.out.print(playerName + " lépése: ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("EXIT")) {
                System.out.println("Kilépés a játékból.");
                break;
            }
            if (input.equalsIgnoreCase("SCORES")) {
                System.out.println(renderer.renderHighScores(highScoreRepo.getTopScores()));
                continue;
            }

            try {
                String[] parts = input.split("\\s+");
                if (parts.length == 2 && parts[0].equalsIgnoreCase("SAVE")) {
                    jsonRepo.saveToJson(state, Path.of(parts[1]));
                    System.out.println("Állás elmentve JSON-be: " + parts[1]);
                    continue;
                }
                if (parts.length == 2 && parts[0].equalsIgnoreCase("LOAD")) {
                    state = jsonRepo.loadFromJson(Path.of(parts[1]));
                    System.out.println("Állás betöltve JSON-ből: " + parts[1]);
                    continue;
                }
                if (parts.length != 3) {
                    throw new IllegalArgumentException("Formátum: <Jármű> <U/D/L/R> <Lépés>");
                }

                char vehicleId = parts[0].charAt(0);
                Direction dir = Direction.fromCode(parts[1]);
                int steps = Integer.parseInt(parts[2]);

                state = engine.applyMove(state, vehicleId, dir, steps);

                winner = engine.checkWinner(state, playerName);
                if (winner.isPresent()) {
                    System.out.println(renderer.render(state));
                    handleWin(winner.get());
                    break;
                }

                Optional<GameEngine.MoveOption> aiMove = aiPlayer.chooseMove(state);
                if (aiMove.isPresent()) {
                    GameEngine.MoveOption m = aiMove.get();
                    state = engine.applyMove(state, m.vehicleId(), m.direction(), m.steps());
                    System.out.printf("AI lépett: %c %s %d%n", m.vehicleId(), m.direction(), m.steps());
                } else {
                    System.out.println("AI nem tud lépni.");
                }

            } catch (Exception e) {
                System.out.println("Hiba: " + e.getMessage());
            }
        }
    }

    private BoardState selectInitialBoard(Scanner scanner) {
        System.out.println("\nVálassz pálya betöltési módot:");
        System.out.println("  1 - Pálya betöltése fájlból (alapértelmezett: board.json)");
        System.out.println("  2 - Véletlenszerű pálya generálása");
        System.out.print("Választás (1/2): ");

        String choice = scanner.nextLine().trim();
        if ("2".equals(choice)) {
            System.out.println("Véletlenszerű pálya generálása...");
            return boardGenerator.generate6x12Board();
        }

        System.out.print("Fájlnév (nyomj Entert a 'board.json'-hoz): ");
        String fileName = scanner.nextLine().trim();
        if (fileName.isEmpty()) {
            fileName = "board.json";
        }
        return jsonRepo.loadOrDefault(Path.of(fileName));
    }

    private void handleWin(String winnerName) {
        System.out.println("GYŐZTES: " + winnerName + "!");
        highScoreRepo.recordWin(winnerName);
        System.out.println(renderer.renderHighScores(highScoreRepo.getTopScores()));
        start();
    }
}