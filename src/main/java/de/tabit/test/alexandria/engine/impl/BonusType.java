package de.tabit.test.alexandria.engine.impl;


import java.util.List;
import java.util.Random;

/**
 * The three bonus effects of the game. The concrete type is picked randomly every time a bonus
 * field is activated; only the field location is fixed for the game.
 *
 * Each constant carries its own behaviour (enum-as-strategy), so adding a bonus type means
 * adding a constant, not touching the engine.
 */
enum BonusType implements FieldEffect {

    /** Type 1: move forward 2 additional fields (the extra move never chains into other fields). */
    EXTRA_ADVANCE(1) {
        @Override
        public String apply(Player activator, List<Player> otherPlayers) {
            activator.moveForwardBy(GameConfig.BONUS_MOVEMENT_FIELDS);
            return Messages.BONUS_EXTRA_ADVANCE.with(
                    activator.name(), GameConfig.BONUS_MOVEMENT_FIELDS, activator.describePosition());
        }
    },

    /** Type 2: all other players go back 2 fields (without triggering bonus or trap fields). */
    OTHERS_MOVE_BACK(2) {
        @Override
        public String apply(Player activator, List<Player> otherPlayers) {
            otherPlayers.forEach(player -> player.moveBackwardBy(GameConfig.BONUS_MOVEMENT_FIELDS));
            return Messages.BONUS_OTHERS_PUSHED_BACK.with(GameConfig.BONUS_MOVEMENT_FIELDS);
        }
    },

    /** Type 3: a joker that absorbs the next trap the player activates; only one at a time. */
    JOKER(3) {
        @Override
        public String apply(Player activator, List<Player> otherPlayers) {
            return activator.grantJoker()
                    ? Messages.BONUS_JOKER_GRANTED.with(activator.name())
                    : Messages.BONUS_JOKER_ALREADY_HELD.with(activator.name());
        }
    };

    private static final BonusType[] VALUES = values();

    private final int typeNumber;

    BonusType(int typeNumber) {
        this.typeNumber = typeNumber;
    }

    @Override
    public int typeNumber() {
        return typeNumber;
    }

    static BonusType pickRandom(Random random) {
        return FieldEffect.pickRandom(VALUES, random);
    }
}
