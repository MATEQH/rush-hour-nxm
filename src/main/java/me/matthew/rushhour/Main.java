package me.matthew.rushhour;

import me.matthew.rushhour.persistence.BoardJsonRepository;
import me.matthew.rushhour.persistence.HighScoreRepository;
import me.matthew.rushhour.service.Game;
import me.matthew.rushhour.service.GameEngine;
import me.matthew.rushhour.service.RandomAiPlayer;
import me.matthew.rushhour.service.RandomBoardGenerator;
import me.matthew.rushhour.ui.ConsoleRenderer;

import java.util.Random;

public class Main {

    public static void main(String[] args) {
        Random random = new Random();
        GameEngine engine = new GameEngine();
        RandomAiPlayer aiPlayer = new RandomAiPlayer(engine, random);
        BoardJsonRepository jsonRepository = new BoardJsonRepository();
        RandomBoardGenerator boardGenerator = new RandomBoardGenerator(random);
        HighScoreRepository highScoreRepository = new HighScoreRepository();
        ConsoleRenderer renderer = new ConsoleRenderer();

        Game game = new Game(engine, aiPlayer, jsonRepository, boardGenerator, highScoreRepository, renderer);
        game.start();
    }
}