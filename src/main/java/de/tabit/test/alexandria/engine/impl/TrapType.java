package de.tabit.test.alexandria.engine.impl;


import java.util.List;
import java.util.Random;

/**
 * The three trap effects of the game. The concrete type is picked randomly every time a trap field
 * is activated; only the field location is fixed for the game.
 *
 * A held {@link BonusType#JOKER} absorbs the whole trap before any type is even picked; that
 * decision is made by the engine.
 */
enum TrapType implements FieldEffect {

    /** Type 1: move 2 fields back (without triggering bonus or trap fields). */
    MOVE_BACK(1) {
        @Override
        public String apply(Player activator, List<Player> otherPlayers) {
            activator.moveBackwardBy(GameConfig.TRAP_MOVEMENT_FIELDS);
            return Messages.TRAP_THROWN_BACK.with(
                    activator.name(), GameConfig.TRAP_MOVEMENT_FIELDS, activator.describePosition());
        }
    },

    /** Type 2: all other players move forward 2 fields (without triggering bonus or trap fields). */
    OTHERS_MOVE_FORWARD(2) {
        @Override
        public String apply(Player activator, List<Player> otherPlayers) {
            otherPlayers.forEach(player -> player.moveForwardBy(GameConfig.TRAP_MOVEMENT_FIELDS));
            return Messages.TRAP_OTHERS_MOVE_FORWARD.with(GameConfig.TRAP_MOVEMENT_FIELDS);
        }
    },

    /** Type 3: the player has to skip the next round. */
    SKIP_NEXT_ROUND(3) {
        @Override
        public String apply(Player activator, List<Player> otherPlayers) {
            activator.markSkipNextRound();
            return Messages.TRAP_SKIP_NEXT_ROUND.with(activator.name());
        }
    };

    private static final TrapType[] VALUES = values();

    private final int typeNumber;

    TrapType(int typeNumber) {
        this.typeNumber = typeNumber;
    }

    @Override
    public int typeNumber() {
        return typeNumber;
    }

    static TrapType pickRandom(Random random) {
        return FieldEffect.pickRandom(VALUES, random);
    }
}
