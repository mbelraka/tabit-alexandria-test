package de.tabit.test.alexandria.engine.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import de.tabit.test.alexandria.engine.api.IAlexandriaGameEngine;

/**
 * The working Alexandria game engine.
 *
 * Implements the full rule set: a straight road of {@value GameConfig#LAST_FIELD} fields,
 * {@value GameConfig#BONUS_FIELD_COUNT} bonus and {@value GameConfig#TRAP_FIELD_COUNT} trap fields that are
 * randomly (and without overlap) distributed at game start, random effect types on every
 * activation, the joker, skipped rounds, and turn tracking including which player is next.
 *
 * Documented rule interpretations where the specification leaves room:
 *
 * - "Passing the 30th field" means strictly more than {@value GameConfig#LAST_FIELD}; landing
 * exactly on the last field does not win.
 *
 * - Players start off the board (position {@value GameConfig#START_POSITION}); backward movement
 * clamps there.
 *
 * - Special fields can occupy any field from {@value GameConfig#FIRST_FIELD} to
 * {@value GameConfig#LAST_FIELD}.
 *
 * - Special fields activate at most once per player turn: movement caused by an effect never
 * triggers another field, in any direction.
 *
 * - A player pushed past the last field by a trap of type 2 wins immediately; if several
 * players pass it at once, the one earliest in seating order wins.
 *
 * - A held joker absorbs the next trap the holder activates, regardless of trap type, and is
 * consumed by that.
 *
 * - Calling {@link #startGame(Integer)} again simply starts a fresh game.
 */
public final class AlexandriaGameEngine implements IAlexandriaGameEngine {

    private final BoardFactory boardFactory;
    private final Random random;

    private GameState state = GameState.NOT_STARTED;
    private Board board;
    private List<Player> players = Collections.emptyList();
    private int currentPlayerIndex;

    public AlexandriaGameEngine() {
        this(Board::distributeRandomly, new Random());
    }

    /** Test seam: inject a deterministic board layout and randomness. */
    AlexandriaGameEngine(BoardFactory boardFactory, Random random) {
        this.boardFactory = Objects.requireNonNull(boardFactory, "boardFactory");
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public String startGame(Integer numberOfPlayers) {
        if (numberOfPlayers == null || numberOfPlayers < GameConfig.MIN_PLAYERS || numberOfPlayers > GameConfig.MAX_PLAYERS) {
            throw new IllegalArgumentException(
                    Errors.INVALID_PLAYER_COUNT.with(GameConfig.MIN_PLAYERS, GameConfig.MAX_PLAYERS, numberOfPlayers));
        }
        board = boardFactory.create(random);
        players = IntStream.rangeClosed(GameConfig.FIRST_PLAYER_NUMBER, numberOfPlayers)
                .mapToObj(Player::new)
                .collect(Collectors.toList());
        currentPlayerIndex = 0;
        state = GameState.RUNNING;
        return Messages.GAME_STARTED.with(
                players.size(),
                listFields(FieldKind.TRAP),
                listFields(FieldKind.BONUS),
                GameConfig.LAST_FIELD,
                currentPlayer().name());
    }

    @Override
    public boolean gameIsRunning() {
        return state == GameState.RUNNING;
    }

    @Override
    public String nextPlayer() {
        requireRunning();
        return currentPlayer().name();
    }

    @Override
    public String nextPlayerTurn(Integer input) {
        requireRunning();
        int dice = requireValidDice(input);

        Player player = currentPlayer();
        StringBuilder message = new StringBuilder();

        player.moveForwardBy(dice);
        message.append(Messages.PLAYER_ROLLED.with(player.name(), dice, player.describePosition()));

        if (!finishIfSomeonePassedTheLastField(message)) {
            board.specialFieldAt(player.position())
                    .ifPresent(kind -> activateSpecialField(kind, player, message));
            finishIfSomeonePassedTheLastField(message);
        }

        if (gameIsRunning()) {
            message.append(Messages.POSITIONS_OVERVIEW.with(positionsOverview()));
            advanceToNextEligiblePlayer(message);
            message.append(Messages.NEXT_UP.with(currentPlayer().name()));
        } else {
            message.append(Messages.FINAL_POSITIONS_OVERVIEW.with(positionsOverview()));
            message.append(Messages.THANKS_FOR_PLAYING.with());
        }
        return message.toString();
    }

    private void activateSpecialField(FieldKind kind, Player player, StringBuilder message) {
        message.append(Messages.SPECIAL_FIELD.with(player.position(), kind.label()));
        if (kind.isAbsorbedByJoker() && player.useJoker()) {
            message.append(Messages.JOKER_ABSORBS_TRAP.with(player.name()));
            return;
        }
        FieldEffect effect = kind.pickEffect(random);
        message.append(kind.effectAnnouncement().with(effect.typeNumber()));
        message.append(effect.apply(player, otherPlayersThan(player)));
    }

    /**
     * Ends the game if any player has passed the last field. Players are checked in seating order,
     * which also resolves the (rare) tie when a trap of type 2 pushes several players past the end
     * at once.
     *
     * @return {@code true} if the game is over
     */
    private boolean finishIfSomeonePassedTheLastField(StringBuilder message) {
        if (!gameIsRunning()) {
            return true;
        }
        for (Player player : players) {
            if (player.position() > GameConfig.LAST_FIELD) {
                state = GameState.FINISHED;
                message.append(Messages.PLAYER_WINS.with(player.name(), GameConfig.LAST_FIELD));
                return true;
            }
        }
        return false;
    }

    /**
     * Moves the turn to the next player who does not have to sit this round out. Skip marks are
     * consumed here, exactly once per skipped round, which guarantees termination.
     */
    private void advanceToNextEligiblePlayer(StringBuilder message) {
        while (true) {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            Player candidate = currentPlayer();
            if (!candidate.consumeSkipIfMarked()) {
                return;
            }
            message.append(Messages.PLAYER_SKIPS_ROUND.with(candidate.name()));
        }
    }

    private Player currentPlayer() {
        return players.get(currentPlayerIndex);
    }

    private List<Player> otherPlayersThan(Player player) {
        List<Player> others = new ArrayList<>(players);
        others.remove(player);
        return others;
    }

    private String positionsOverview() {
        return players.stream()
                .map(player -> Messages.PLAYER_ON_POSITION.with(
                        player.name(),
                        player.describePosition(),
                        player.holdsJoker() ? Messages.HOLDS_JOKER.with() : ""))
                .collect(Collectors.joining(GameConfig.LIST_SEPARATOR));
    }

    private String listFields(FieldKind kind) {
        return board.fieldsOf(kind).stream()
                .map(String::valueOf)
                .collect(Collectors.joining(GameConfig.LIST_SEPARATOR));
    }

    private void requireRunning() {
        if (state == GameState.NOT_STARTED) {
            throw new IllegalStateException(Errors.GAME_NOT_STARTED.with());
        }
        if (state == GameState.FINISHED) {
            throw new IllegalStateException(Errors.GAME_ALREADY_OVER.with());
        }
    }

    private static int requireValidDice(Integer input) {
        if (input == null || input < GameConfig.MIN_DICE_VALUE || input > GameConfig.MAX_DICE_VALUE) {
            throw new IllegalArgumentException(
                    Errors.INVALID_DICE.with(GameConfig.MIN_DICE_VALUE, GameConfig.MAX_DICE_VALUE, input));
        }
        return input;
    }
}
