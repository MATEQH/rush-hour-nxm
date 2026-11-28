package me.matthew.rushhour.ui;

import me.matthew.rushhour.model.BoardState;
import me.matthew.rushhour.model.Coordinate;
import me.matthew.rushhour.model.Vehicle;

import java.util.Map;

public class ConsoleRenderer {

    public String render(BoardState state) {
        int rows = state.getRows();
        int cols = state.getCols();
        char[][] grid = new char[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = '.';
            }
        }

        for (Vehicle v : state.getVehicles().values()) {
            for (Coordinate coord : v.getOccupiedCoordinates()) {
                grid[coord.row()][coord.col()] = v.id();
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("                ");
        for (int c = 0; c < cols; c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append("\n              +-").append("--".repeat(cols)).append("+\n");

        for (int r = 0; r < rows; r++) {
            boolean leftAiExit = state.getAiExit() != null
                    && state.getAiExit().exitCoordinate().row() == r
                    && state.getAiExit().exitCoordinate().col() == 0;

            boolean rightHumanExit = state.getHumanExit() != null
                    && state.getHumanExit().exitCoordinate().row() == r
                    && state.getHumanExit().exitCoordinate().col() == cols - 1;

            String leftPrefix = leftAiExit ? "[B kijárat] " : "            ";
            sb.append(leftPrefix)
                    .append(String.format("%2d", r + 1))
                    .append(leftAiExit ? "< " : "| ");

            for (int c = 0; c < cols; c++) {
                sb.append(grid[r][c]).append(' ');
            }
            sb.append(rightHumanExit ? "> [A kijárat]\n" : "|\n");
        }
        sb.append("              +-").append("--".repeat(cols)).append("+\n");

        return sb.toString();
    }

    public String renderHighScores(Map<String, Integer> scores) {
        StringBuilder sb = new StringBuilder("\n=== HIGH SCORE RANGLISTA ===\n");
        if (scores.isEmpty()) {
            sb.append("Még nincs rögzített győzelem.\n");
        } else {
            int rank = 1;
            for (Map.Entry<String, Integer> entry : scores.entrySet()) {
                sb.append(String.format("%d. %s - %d győzelem%n", rank++, entry.getKey(), entry.getValue()));
            }
        }

        return sb.toString();
    }
}