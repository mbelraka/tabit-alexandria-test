package de.tabit.test.alexandria.engine.impl;

import java.util.Random;

/**
 * The kind of a special playing field. The location of special fields is fixed for one game, while
 * the concrete {@link FieldEffect} is picked randomly on every activation.
 *
 * Each kind carries its own knowledge: which effect family it draws from, how the picked type
 * is announced, and whether a held joker absorbs it. The engine treats all kinds uniformly, so a
 * new field kind is added here without touching the turn logic.
 */
enum FieldKind {
    BONUS("bonus") {
        @Override
        FieldEffect pickEffect(Random random) {
            return BonusType.pickRandom(random);
        }

        @Override
        Messages effectAnnouncement() {
            return Messages.BONUS_TYPE_PICKED;
        }

        @Override
        boolean isAbsorbedByJoker() {
            return false;
        }
    },

    TRAP("trap") {
        @Override
        FieldEffect pickEffect(Random random) {
            return TrapType.pickRandom(random);
        }

        @Override
        Messages effectAnnouncement() {
            return Messages.TRAP_TYPE_PICKED;
        }

        @Override
        boolean isAbsorbedByJoker() {
            return true;
        }
    };

    private final String label;

    FieldKind(String label) {
        this.label = label;
    }

    String label() {
        return label;
    }

    /** Randomly picks the concrete effect for one activation of a field of this kind. */
    abstract FieldEffect pickEffect(Random random);

    /** The message template announcing which effect type was picked. */
    abstract Messages effectAnnouncement();

    /** Whether a held joker saves the activating player from this field. */
    abstract boolean isAbsorbedByJoker();
}
