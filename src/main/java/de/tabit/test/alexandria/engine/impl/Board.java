package de.tabit.test.alexandria.engine.impl;


import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * The "straight road" of {@value GameConfig#LAST_FIELD} playing fields.
 *
 * A board knows which fields are special ({@link FieldKind#BONUS} or {@link FieldKind#TRAP}).
 * The layout is immutable: special fields are permanently active for the whole game and never
 * dissolve, no matter how often they are activated.
 */
final class Board {

    private final Map<Integer, FieldKind> specialFields;

    /**
     * Creates a board with the given special field layout. Bonus and trap fields can never overlap
     * by construction since a field number maps to exactly one {@link FieldKind}.
     */
    Board(Map<Integer, FieldKind> specialFields) {
        specialFields.keySet().forEach(Board::requireOnTheBoard);
        this.specialFields = Collections.unmodifiableMap(new HashMap<>(specialFields));
    }

    /**
     * Randomly distributes {@value GameConfig#BONUS_FIELD_COUNT} bonus and
     * {@value GameConfig#TRAP_FIELD_COUNT} trap fields over the board, without overlaps.
     */
    static Board distributeRandomly(Random random) {
        List<Integer> fields = IntStream.rangeClosed(GameConfig.FIRST_FIELD, GameConfig.LAST_FIELD)
                .boxed()
                .collect(Collectors.toList());
        Collections.shuffle(fields, random);

        Map<Integer, FieldKind> layout = new HashMap<>();
        fields.subList(0, GameConfig.BONUS_FIELD_COUNT)
                .forEach(field -> layout.put(field, FieldKind.BONUS));
        fields.subList(GameConfig.BONUS_FIELD_COUNT,
                        GameConfig.BONUS_FIELD_COUNT + GameConfig.TRAP_FIELD_COUNT)
                .forEach(field -> layout.put(field, FieldKind.TRAP));
        return new Board(layout);
    }

    /** The special kind of the given field, or empty for a standard playing field. */
    Optional<FieldKind> specialFieldAt(int field) {
        return Optional.ofNullable(specialFields.get(field));
    }

    /** All fields of the given kind in ascending order. */
    List<Integer> fieldsOf(FieldKind kind) {
        return specialFields.entrySet().stream()
                .filter(entry -> entry.getValue() == kind)
                .map(Map.Entry::getKey)
                .sorted()
                .collect(Collectors.toList());
    }

    private static void requireOnTheBoard(int field) {
        if (field < GameConfig.FIRST_FIELD || field > GameConfig.LAST_FIELD) {
            throw new IllegalArgumentException(Errors.FIELD_OFF_BOARD.with(
                    field, GameConfig.FIRST_FIELD, GameConfig.LAST_FIELD));
        }
    }
}
