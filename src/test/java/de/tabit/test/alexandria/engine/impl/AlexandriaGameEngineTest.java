package de.tabit.test.alexandria.engine.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class AlexandriaGameEngineTest {

    /** Scripted pick for the first enum constant of {@link BonusType} / {@link TrapType}. */
    private static final int TYPE_1 = 0;

    private static final int TYPE_2 = 1;
    private static final int TYPE_3 = 2;

    @Nested
    class Lifecycle {

        @Test
        void gameIsNotRunningBeforeStart() {
            assertThat(engineOn(emptyBoard()).gameIsRunning()).isFalse();
        }

        @Test
        void queriesBeforeStartAreRejected() {
            AlexandriaGameEngine engine = engineOn(emptyBoard());

            assertThatIllegalStateException().isThrownBy(engine::nextPlayer);
            assertThatIllegalStateException().isThrownBy(() -> engine.nextPlayerTurn(3));
        }

        @Test
        void startGameRejectsInvalidPlayerCounts() {
            AlexandriaGameEngine engine = engineOn(emptyBoard());

            assertThatIllegalArgumentException().isThrownBy(() -> engine.startGame(null));
            assertThatIllegalArgumentException().isThrownBy(() -> engine.startGame(0));
            assertThatIllegalArgumentException().isThrownBy(() -> engine.startGame(1));
            assertThatIllegalArgumentException().isThrownBy(() -> engine.startGame(5));
        }

        @Test
        void startGameAcceptsTwoToFourPlayers() {
            for (int playerCount = 2; playerCount <= 4; playerCount++) {
                AlexandriaGameEngine engine = engineOn(emptyBoard());

                String message = engine.startGame(playerCount);

                assertThat(message).contains("started with " + playerCount + " players");
                assertThat(engine.gameIsRunning()).isTrue();
            }
        }

        @Test
        void startGameAnnouncesTheSpecialFields() {
            Board board = boardWhere(4, FieldKind.TRAP, 12, FieldKind.TRAP, 7, FieldKind.BONUS);

            String message = engineOn(board).startGame(2);

            assertThat(message)
                    .contains("fields 4, 12 have a trap")
                    .contains("fields 7 have a bonus");
        }

        @Test
        void startGameCanBeCalledAgainForAFreshGame() {
            AlexandriaGameEngine engine = engineOn(emptyBoard());
            engine.startGame(2);
            engine.nextPlayerTurn(3);

            String message = engine.startGame(3);

            assertThat(message).contains("started with 3 players");
            assertThat(engine.nextPlayer()).isEqualTo("Player 1");
            assertThat(engine.nextPlayerTurn(2)).contains("Player 1 rolled a 2 and moved to field 2.");
        }
    }

    @Nested
    class TurnOrder {

        @Test
        void playerOneStarts() {
            AlexandriaGameEngine engine = engineOn(emptyBoard());
            engine.startGame(3);

            assertThat(engine.nextPlayer()).isEqualTo("Player 1");
        }

        @Test
        void nextPlayerIsAPureQuery() {
            AlexandriaGameEngine engine = engineOn(emptyBoard());
            engine.startGame(2);

            assertThat(engine.nextPlayer()).isEqualTo("Player 1");
            assertThat(engine.nextPlayer()).isEqualTo("Player 1");
            assertThat(engine.nextPlayer()).isEqualTo("Player 1");
        }

        @Test
        void playersRotateInSeatingOrder() {
            AlexandriaGameEngine engine = engineOn(emptyBoard());
            engine.startGame(3);

            engine.nextPlayerTurn(1);
            assertThat(engine.nextPlayer()).isEqualTo("Player 2");
            engine.nextPlayerTurn(1);
            assertThat(engine.nextPlayer()).isEqualTo("Player 3");
            engine.nextPlayerTurn(1);
            assertThat(engine.nextPlayer()).isEqualTo("Player 1");
        }

        @Test
        void diceMustBeBetweenOneAndSix() {
            AlexandriaGameEngine engine = engineOn(emptyBoard());
            engine.startGame(2);

            assertThatIllegalArgumentException().isThrownBy(() -> engine.nextPlayerTurn(null));
            assertThatIllegalArgumentException().isThrownBy(() -> engine.nextPlayerTurn(0));
            assertThatIllegalArgumentException().isThrownBy(() -> engine.nextPlayerTurn(7));
        }

        @Test
        void aTurnTellsRollMovementPositionsAndNextPlayer() {
            AlexandriaGameEngine engine = engineOn(emptyBoard());
            engine.startGame(2);

            String message = engine.nextPlayerTurn(4);

            assertThat(message)
                    .contains("Player 1 rolled a 4 and moved to field 4.")
                    .contains("Positions: Player 1 on field 4, Player 2 on the start")
                    .contains("Next up: Player 2.");
        }
    }

    @Nested
    class BonusFields {

        @Test
        void typeOneAdvancesTwoExtraFields() {
            AlexandriaGameEngine engine = engineOn(boardWhere(3, FieldKind.BONUS), TYPE_1);
            engine.startGame(2);

            String message = engine.nextPlayerTurn(3);

            assertThat(message)
                    .contains("Field 3 is a bonus field!")
                    .contains("(bonus type 1)")
                    .contains("Player 1 advances 2 extra fields to field 5.");
        }

        @Test
        void typeOneNeverChainsIntoAnotherSpecialField() {
            Board board = boardWhere(3, FieldKind.BONUS, 5, FieldKind.TRAP);
            AlexandriaGameEngine engine = engineOn(board, TYPE_1);
            engine.startGame(2);

            String message = engine.nextPlayerTurn(3);

            assertThat(message)
                    .contains("Player 1 advances 2 extra fields to field 5.")
                    .contains("Positions: Player 1 on field 5")
                    .doesNotContain("trap field");
        }

        @Test
        void typeTwoPushesAllOtherPlayersBackWithoutTriggeringFields() {
            Board board = boardWhere(2, FieldKind.BONUS, 3, FieldKind.TRAP);
            AlexandriaGameEngine engine = engineOn(board, TYPE_2);
            engine.startGame(2);
            play(engine, 1, 5); // Player 1 to field 1, Player 2 to field 5

            String message = engine.nextPlayerTurn(1); // Player 1 lands on the bonus at field 2

            assertThat(message)
                    .contains("(bonus type 2)")
                    .contains("All other players are pushed 2 fields back.")
                    .contains("Player 2 on field 3")
                    .doesNotContain("trap field");
        }

        @Test
        void typeTwoClampsOtherPlayersAtTheStart() {
            AlexandriaGameEngine engine = engineOn(boardWhere(2, FieldKind.BONUS), TYPE_2);
            engine.startGame(2);

            String message = engine.nextPlayerTurn(2);

            assertThat(message).contains("Player 2 on the start");
        }

        @Test
        void typeThreeGrantsAJoker() {
            AlexandriaGameEngine engine = engineOn(boardWhere(2, FieldKind.BONUS), TYPE_3);
            engine.startGame(2);

            String message = engine.nextPlayerTurn(2);

            assertThat(message)
                    .contains("Player 1 picks up a joker that will absorb the next trap.")
                    .contains("Player 1 on field 2 (holds a joker)");
        }

        @Test
        void aPlayerCanHoldOnlyOneJoker() {
            Board board = boardWhere(2, FieldKind.BONUS, 4, FieldKind.BONUS);
            AlexandriaGameEngine engine = engineOn(board, TYPE_3, TYPE_3);
            engine.startGame(2);
            play(engine, 2, 1); // Player 1 takes the first joker, Player 2 moves to field 1

            String message = engine.nextPlayerTurn(2); // Player 1 lands on the second joker bonus

            assertThat(message).contains("already holds one");
        }
    }

    @Nested
    class TrapFields {

        @Test
        void typeOneThrowsThePlayerTwoFieldsBack() {
            AlexandriaGameEngine engine = engineOn(boardWhere(3, FieldKind.TRAP), TYPE_1);
            engine.startGame(2);

            String message = engine.nextPlayerTurn(3);

            assertThat(message)
                    .contains("Field 3 is a trap field!")
                    .contains("(trap type 1)")
                    .contains("Player 1 is thrown 2 fields back to field 1.");
        }

        @Test
        void typeOneClampsAtTheStart() {
            AlexandriaGameEngine engine = engineOn(boardWhere(1, FieldKind.TRAP), TYPE_1);
            engine.startGame(2);

            String message = engine.nextPlayerTurn(1);

            assertThat(message).contains("Player 1 is thrown 2 fields back to the start.");
        }

        @Test
        void backwardMovementNeverTriggersFields() {
            Board board = boardWhere(3, FieldKind.TRAP, 1, FieldKind.BONUS);
            AlexandriaGameEngine engine = engineOn(board, TYPE_1);
            engine.startGame(2);

            String message = engine.nextPlayerTurn(3);

            assertThat(message)
                    .contains("Player 1 is thrown 2 fields back to field 1.")
                    .doesNotContain("bonus field");
        }

        @Test
        void typeTwoMovesOtherPlayersForwardWithoutTriggeringFields() {
            Board board = boardWhere(1, FieldKind.TRAP, 2, FieldKind.BONUS);
            AlexandriaGameEngine engine = engineOn(board, TYPE_2);
            engine.startGame(2);

            String message = engine.nextPlayerTurn(1); // Player 1 lands on the trap at field 1

            assertThat(message)
                    .contains("(trap type 2)")
                    .contains("All other players sneak 2 fields forward.")
                    .contains("Player 2 on field 2")
                    .doesNotContain("bonus field");
        }

        @Test
        void typeTwoCanPushAnotherPlayerToVictory() {
            AlexandriaGameEngine engine = engineOn(boardWhere(6, FieldKind.TRAP), TYPE_2);
            engine.startGame(2);
            // Player 2 climbs to field 29 while Player 1 crawls towards the trap at field 6.
            play(engine, 1, 5, 1, 6, 1, 6, 1, 6, 1, 6);

            String message = engine.nextPlayerTurn(1); // Player 1 lands on the trap

            assertThat(message).contains("Player 2 passed field 30 and WINS the game!");
            assertThat(engine.gameIsRunning()).isFalse();
        }

        @Test
        void typeThreeMakesThePlayerSkipTheNextRound() {
            AlexandriaGameEngine engine = engineOn(boardWhere(4, FieldKind.TRAP), TYPE_3);
            engine.startGame(2);

            String trapMessage = engine.nextPlayerTurn(4);
            assertThat(trapMessage)
                    .contains("Player 1 is stuck and must skip the next round.")
                    .contains("Next up: Player 2.");

            String skipRoundMessage = engine.nextPlayerTurn(1);
            assertThat(skipRoundMessage)
                    .contains("Player 1 is still stuck in the trap and skips this round.")
                    .contains("Next up: Player 2.");
            assertThat(engine.nextPlayer()).isEqualTo("Player 2");
        }

        @Test
        void theSkipIsConsumedAfterExactlyOneRound() {
            AlexandriaGameEngine engine = engineOn(boardWhere(4, FieldKind.TRAP), TYPE_3);
            engine.startGame(2);
            play(engine, 4, 1, 1); // trap, Player 2 twice (Player 1 skipped once)

            assertThat(engine.nextPlayer()).isEqualTo("Player 1");
            assertThat(engine.nextPlayerTurn(1)).contains("Player 1 rolled a 1 and moved to field 5.");
        }
    }

    @Nested
    class Joker {

        @Test
        void aJokerAbsorbsTheNextTrap() {
            Board board = boardWhere(2, FieldKind.BONUS, 4, FieldKind.TRAP);
            AlexandriaGameEngine engine = engineOn(board, TYPE_3);
            engine.startGame(2);
            play(engine, 2, 1); // Player 1 picks up the joker, Player 2 moves to field 1

            String message = engine.nextPlayerTurn(2); // Player 1 lands on the trap at field 4

            assertThat(message)
                    .contains("Field 4 is a trap field!")
                    .contains("But Player 1's joker absorbs the trap and is used up.")
                    .contains("Player 1 on field 4")
                    .doesNotContain("(trap type")
                    .doesNotContain("holds a joker");
        }

        @Test
        void afterTheJokerIsUsedTheNextTrapApplies() {
            Board board = boardWhere(2, FieldKind.BONUS, 4, FieldKind.TRAP, 6, FieldKind.TRAP);
            AlexandriaGameEngine engine = engineOn(board, TYPE_3, TYPE_1);
            engine.startGame(2);
            play(engine, 2, 5, 2, 5); // joker, Player 2 moves, trap absorbed, Player 2 moves

            String message = engine.nextPlayerTurn(2); // Player 1 lands on the trap at field 6

            assertThat(message)
                    .contains("(trap type 1)")
                    .contains("Player 1 is thrown 2 fields back to field 4.");
        }
    }

    @Nested
    class WinningTheGame {

        @Test
        void landingExactlyOnTheLastFieldDoesNotWin() {
            AlexandriaGameEngine engine = engineOn(emptyBoard());
            engine.startGame(2);
            play(engine, 6, 1, 6, 1, 6, 1, 6, 1);

            String message = engine.nextPlayerTurn(6); // Player 1 lands exactly on field 30

            assertThat(message).contains("Player 1 on field 30");
            assertThat(engine.gameIsRunning()).isTrue();
        }

        @Test
        void passingTheLastFieldWinsAndEndsTheGame() {
            AlexandriaGameEngine engine = engineOn(emptyBoard());
            engine.startGame(2);
            play(engine, 6, 1, 6, 1, 6, 1, 6, 1, 6, 1); // Player 1 stands on field 30

            String message = engine.nextPlayerTurn(1);

            assertThat(message)
                    .contains("Player 1 passed field 30 and WINS the game! Congratulations!")
                    .contains("Final positions:");
            assertThat(engine.gameIsRunning()).isFalse();
        }

        @Test
        void noTurnsArePossibleAfterTheGameEnded() {
            AlexandriaGameEngine engine = engineOn(emptyBoard());
            engine.startGame(2);
            play(engine, 6, 1, 6, 1, 6, 1, 6, 1, 6, 1);
            engine.nextPlayerTurn(1); // Player 1 wins

            assertThatIllegalStateException().isThrownBy(() -> engine.nextPlayerTurn(1));
            assertThatIllegalStateException().isThrownBy(engine::nextPlayer);
        }
    }

    @Nested
    class FullGame {

        @Test
        void aCompleteGameWithRandomBoardAndEffectsTerminatesWithAWinner() {
            AlexandriaGameEngine engine =
                    new AlexandriaGameEngine(Board::distributeRandomly, new Random(42));
            engine.startGame(4);

            String lastMessage = "";
            int turns = 0;
            while (engine.gameIsRunning() && turns < 10_000) {
                lastMessage = engine.nextPlayerTurn(turns % 6 + 1);
                turns++;
            }

            assertThat(engine.gameIsRunning()).isFalse();
            assertThat(lastMessage).contains("WINS the game!");
        }
    }

    private static void play(AlexandriaGameEngine engine, int... diceRolls) {
        for (int dice : diceRolls) {
            engine.nextPlayerTurn(dice);
        }
    }

    private static AlexandriaGameEngine engineOn(Board board, int... scriptedTypePicks) {
        return new AlexandriaGameEngine(random -> board, new ScriptedRandom(scriptedTypePicks));
    }

    private static Board emptyBoard() {
        return new Board(new HashMap<>());
    }

    private static Board boardWhere(int field, FieldKind kind) {
        Map<Integer, FieldKind> layout = new HashMap<>();
        layout.put(field, kind);
        return new Board(layout);
    }

    private static Board boardWhere(int field1, FieldKind kind1, int field2, FieldKind kind2) {
        Map<Integer, FieldKind> layout = new HashMap<>();
        layout.put(field1, kind1);
        layout.put(field2, kind2);
        return new Board(layout);
    }

    private static Board boardWhere(
            int field1, FieldKind kind1, int field2, FieldKind kind2, int field3, FieldKind kind3) {
        Map<Integer, FieldKind> layout = new HashMap<>();
        layout.put(field1, kind1);
        layout.put(field2, kind2);
        layout.put(field3, kind3);
        return new Board(layout);
    }
}
