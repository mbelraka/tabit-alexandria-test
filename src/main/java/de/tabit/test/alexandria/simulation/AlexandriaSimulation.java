package de.tabit.test.alexandria.simulation;

import static java.lang.String.format;

import java.io.*;
import java.nio.charset.StandardCharsets;

import de.tabit.test.alexandria.engine.api.IAlexandriaGameEngine;
import de.tabit.test.alexandria.engine.dummy.DummyEngine;
import de.tabit.test.alexandria.engine.impl.AlexandriaGameEngine;

public class AlexandriaSimulation {

    private static final Boolean USE_DUMMY_ENGINE = Boolean.FALSE;

    /**
     * Single shared reader: creating a new BufferedReader per input would swallow buffered stdin
     * lines, which breaks the game for piped/non-interactive input.
     */
    private static final BufferedReader STDIN =
            new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

    public static void main(String[] args) {
        IAlexandriaGameEngine gameEngine = locateGameEngine();
        startGame(gameEngine);

        while(gameEngine.gameIsRunning()) {
            nextTurn(gameEngine);
        }

        System.out.println("Congratulations, the game has ended. Please play again soon...");
    }

    private static void startGame(IAlexandriaGameEngine gameEngine) {
        System.out.println("The game is starting...");
        System.out.print("Please enter the number of players (2-4):");
        Integer input = null;
        while(true) {
            input = userInput();
            if (input != null && input >= 2 && input <= 4) {
                break;
            } else {
                System.err.println("Please enter a number between 2 and 4.");
            }
        }
        String gameEngineInformation = gameEngine.startGame(input);
        System.out.println(gameEngineInformation);
    }

    private static void nextTurn(IAlexandriaGameEngine gameEngine) {
        System.out.print(format("The next player is %s. Please enter the dice number: ", gameEngine.nextPlayer()));
        Integer input = null;
        while(true) {
            input = userInput();
            if (input != null && input >= 1 && input <= 6) {
                break;
            } else {
                System.err.println("Please enter a number between 1 and 6.");
            }
        }
        String gameEngineInformation = gameEngine.nextPlayerTurn(input);
        System.out.println(gameEngineInformation);
    }

    private static IAlexandriaGameEngine locateGameEngine() {
        if (USE_DUMMY_ENGINE) {
            return new DummyEngine();
        }
        return new AlexandriaGameEngine();
    }

    private static Integer userInput()
    {
        try {
            String line = STDIN.readLine();
            if (line == null) {
                System.err.println("Invalid user input. Please try again");
                return null;
            }
            Integer value = Integer.valueOf(line);
            return value;
        } catch (IOException | NumberFormatException e) {
            System.err.println("Invalid user input. Please try again");
            return null;
        }
    }
}
