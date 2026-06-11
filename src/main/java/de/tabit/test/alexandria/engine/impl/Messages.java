package de.tabit.test.alexandria.engine.impl;

/**
 * Single point of truth for every user-facing text the engine produces.
 *
 * Keeping all templates in one enum removes magic strings from the game logic, makes the
 * wording easy to review and change, and would be the natural seam for localization.
 */
enum Messages implements MessageTemplate {

    // --- game lifecycle ---
    GAME_STARTED("The game has started with %d players, all waiting at the start. "
            + "Beware: fields %s have a trap. Lucky finds: fields %s have a bonus. "
            + "The first player to pass field %d wins. %s, it is your turn!"),
    PLAYER_WINS(" %s passed field %d and WINS the game! Congratulations!"),
    POSITIONS_OVERVIEW(" Positions: %s."),
    FINAL_POSITIONS_OVERVIEW(" Final positions: %s."),
    THANKS_FOR_PLAYING(" Thanks for playing!"),

    // --- turn flow ---
    PLAYER_ROLLED("%s rolled a %d and moved to %s."),
    SPECIAL_FIELD(" Field %d is a %s field!"),
    BONUS_TYPE_PICKED(" (bonus type %d) "),
    TRAP_TYPE_PICKED(" (trap type %d) "),
    JOKER_ABSORBS_TRAP(" But %s's joker absorbs the trap and is used up."),
    PLAYER_SKIPS_ROUND(" %s is still stuck in the trap and skips this round."),
    NEXT_UP(" Next up: %s."),

    // --- bonus effects ---
    BONUS_EXTRA_ADVANCE("%s advances %d extra fields to %s."),
    BONUS_OTHERS_PUSHED_BACK("All other players are pushed %d fields back."),
    BONUS_JOKER_GRANTED("%s picks up a joker that will absorb the next trap."),
    BONUS_JOKER_ALREADY_HELD("%s finds another joker but already holds one, so nothing changes."),

    // --- trap effects ---
    TRAP_THROWN_BACK("%s is thrown %d fields back to %s."),
    TRAP_OTHERS_MOVE_FORWARD("All other players sneak %d fields forward."),
    TRAP_SKIP_NEXT_ROUND("%s is stuck and must skip the next round."),

    // --- players and positions ---
    PLAYER_NAME("Player %d"),
    POSITION_START("the start"),
    POSITION_FIELD("field %d"),
    HOLDS_JOKER(" (holds a joker)"),
    PLAYER_ON_POSITION("%s on %s%s");

    private final String template;

    Messages(String template) {
        this.template = template;
    }

    @Override
    public String template() {
        return template;
    }
}
