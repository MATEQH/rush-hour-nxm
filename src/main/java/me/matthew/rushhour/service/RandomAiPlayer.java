package me.matthew.rushhour.service;

import lombok.RequiredArgsConstructor;
import me.matthew.rushhour.model.BoardState;

import java.util.*;

@RequiredArgsConstructor
public class RandomAiPlayer {

    private final GameEngine engine;
    private final Random random;

    public Optional<GameEngine.MoveOption> chooseMove(BoardState state) {
        List<Character> vehicleIds = new ArrayList<>(state.getVehicles().keySet());
        Collections.shuffle(vehicleIds, random);

        for (char id : vehicleIds) {
            List<GameEngine.MoveOption> moves = engine.getValidMovesForVehicle(state, id);
            if (!moves.isEmpty()) {
                return Optional.of(moves.get(random.nextInt(moves.size())));
            }
        }

        return Optional.empty();
    }
}
