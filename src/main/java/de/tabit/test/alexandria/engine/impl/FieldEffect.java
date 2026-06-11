package de.tabit.test.alexandria.engine.impl;

import java.util.List;
import java.util.Random;

/**
 * A concrete effect of a special playing field, picked randomly on every activation.
 *
 * Common contract of {@link BonusType} and {@link TrapType}, so the engine can handle any
 * special field uniformly and new effect families stay interchangeable.
 */
interface FieldEffect {

    /** The type number from the game rules (e.g. "trap type 2"). */
    int typeNumber();

    /** Applies this effect to the game and returns a telling message fragment about what happened. */
    String apply(Player activator, List<Player> otherPlayers);

    /** Shared random pick used by all effect families. */
    static <T extends FieldEffect> T pickRandom(T[] candidates, Random random) {
        return candidates[random.nextInt(candidates.length)];
    }
}
