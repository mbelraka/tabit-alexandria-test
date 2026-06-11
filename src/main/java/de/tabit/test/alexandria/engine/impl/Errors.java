package de.tabit.test.alexandria.engine.impl;

/**
 * Single point of truth for every validation error text the engine produces, separated from the
 * regular game {@link Messages}.
 */
enum Errors implements MessageTemplate {
    INVALID_PLAYER_COUNT("The number of players must be between %d and %d but was %s."),
    INVALID_DICE("The dice number must be between %d and %d but was %s."),
    GAME_NOT_STARTED("The game has not been started yet. Call startGame first."),
    GAME_ALREADY_OVER("The game is already over. Start a new game to play again."),
    FIELD_OFF_BOARD("Field %d is not on the board (%d-%d).");

    private final String template;

    Errors(String template) {
        this.template = template;
    }

    @Override
    public String template() {
        return template;
    }
}
