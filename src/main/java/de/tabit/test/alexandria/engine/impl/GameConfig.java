package de.tabit.test.alexandria.engine.impl;

/**
 * Central configuration of the Alexandria game rules.
 *
 * Single point of truth for every tunable value: board dimensions, special field counts,
 * player limits, dice range and effect strengths. Game logic classes never carry their own
 * magic numbers.
 */
final class GameConfig {

    // --- board ---
    /** The first field of the road. */
    static final int FIRST_FIELD = 1;

    /** The field that has to be passed (strictly) to win the game. */
    static final int LAST_FIELD = 30;

    static final int BONUS_FIELD_COUNT = 5;
    static final int TRAP_FIELD_COUNT = 5;

    // --- players ---
    static final int MIN_PLAYERS = 2;
    static final int MAX_PLAYERS = 4;
    static final int FIRST_PLAYER_NUMBER = 1;

    /** Players start off the board, in front of the first field. */
    static final int START_POSITION = 0;

    // --- dice ---
    static final int MIN_DICE_VALUE = 1;
    static final int MAX_DICE_VALUE = 6;

    // --- effect strengths ---
    /** Fields moved by bonus type 1 (own advance) and bonus type 2 (others pushed back). */
    static final int BONUS_MOVEMENT_FIELDS = 2;

    /** Fields moved by trap type 1 (own setback) and trap type 2 (others pushed forward). */
    static final int TRAP_MOVEMENT_FIELDS = 2;

    // --- message formatting ---
    static final String LIST_SEPARATOR = ", ";

    private GameConfig() {
        // configuration holder, not meant to be instantiated
    }
}
