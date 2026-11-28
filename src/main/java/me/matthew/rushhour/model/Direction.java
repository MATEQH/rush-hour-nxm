package me.matthew.rushhour.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Direction {

    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1);

    private final int deltaRow;
    private final int deltaCol;

    public static Direction fromCode(String code) {
        return switch(code.trim().toUpperCase()) {
            case "U", "UP", "FEL" -> UP;
            case "D", "DOWN", "LE" -> DOWN;
            case "L", "LEFT", "BAL" -> LEFT;
            case "R", "RIGHT", "JOBB" -> RIGHT;
            default -> throw new IllegalArgumentException("Ismeretlen irány (UP/DOWN/LEFT/RIGHT): " + code);
        };
    }
}
