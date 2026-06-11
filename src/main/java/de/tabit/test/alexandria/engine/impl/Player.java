package de.tabit.test.alexandria.engine.impl;

/**
 * A participant of the game and the state the engine tracks for them.
 *
 * Players start off the board ({@code position == 0}) and walk along the fields
 * {@code 1..30}. Backward movement is clamped at the start; there is no field below it.
 */
final class Player {

    private final String name;
    private int position = GameConfig.START_POSITION;
    private boolean holdsJoker;
    private boolean skipsNextRound;

    Player(int playerNumber) {
        this.name = Messages.PLAYER_NAME.with(playerNumber);
    }

    String name() {
        return name;
    }

    int position() {
        return position;
    }

    /** A human readable position for game messages: "the start" or "field N". */
    String describePosition() {
        return position == GameConfig.START_POSITION
                ? Messages.POSITION_START.with()
                : Messages.POSITION_FIELD.with(position);
    }

    void moveForwardBy(int fields) {
        position += fields;
    }

    /** Moves back, but never further than the start of the board. */
    void moveBackwardBy(int fields) {
        position = Math.max(GameConfig.START_POSITION, position - fields);
    }

    boolean holdsJoker() {
        return holdsJoker;
    }

    /**
     * Hands the player a joker. A player can only hold one joker at a time.
     *
     * @return {@code true} if the joker was granted, {@code false} if one is already held
     */
    boolean grantJoker() {
        if (holdsJoker) {
            return false;
        }
        holdsJoker = true;
        return true;
    }

    /**
     * Consumes the joker if one is held.
     *
     * @return {@code true} if a joker was present and is now used up
     */
    boolean useJoker() {
        if (!holdsJoker) {
            return false;
        }
        holdsJoker = false;
        return true;
    }

    void markSkipNextRound() {
        skipsNextRound = true;
    }

    boolean skipsNextRound() {
        return skipsNextRound;
    }

    /**
     * Clears the skip mark when the player's turn comes around.
     *
     * @return {@code true} if the player was marked and therefore has to sit this round out
     */
    boolean consumeSkipIfMarked() {
        if (!skipsNextRound) {
            return false;
        }
        skipsNextRound = false;
        return true;
    }
}
