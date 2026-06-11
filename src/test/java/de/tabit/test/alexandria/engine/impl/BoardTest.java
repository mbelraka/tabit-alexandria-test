package de.tabit.test.alexandria.engine.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

class BoardTest {

    @Test
    void randomDistributionPlacesExactlyFiveBonusAndFiveTrapFields() {
        for (int seed = 0; seed < 50; seed++) {
            Board board = Board.distributeRandomly(new Random(seed));

            assertThat(board.fieldsOf(FieldKind.BONUS)).hasSize(GameConfig.BONUS_FIELD_COUNT);
            assertThat(board.fieldsOf(FieldKind.TRAP)).hasSize(GameConfig.TRAP_FIELD_COUNT);
        }
    }

    @Test
    void randomDistributionNeverOverlapsBonusAndTrapFields() {
        for (int seed = 0; seed < 50; seed++) {
            Board board = Board.distributeRandomly(new Random(seed));

            Set<Integer> bonusFields = new HashSet<>(board.fieldsOf(FieldKind.BONUS));
            List<Integer> trapFields = board.fieldsOf(FieldKind.TRAP);

            assertThat(trapFields).noneMatch(bonusFields::contains);
        }
    }

    @Test
    void randomDistributionStaysWithinTheBoard() {
        for (int seed = 0; seed < 50; seed++) {
            Board board = Board.distributeRandomly(new Random(seed));

            assertThat(board.fieldsOf(FieldKind.BONUS))
                    .allMatch(field -> field >= GameConfig.FIRST_FIELD && field <= GameConfig.LAST_FIELD);
            assertThat(board.fieldsOf(FieldKind.TRAP))
                    .allMatch(field -> field >= GameConfig.FIRST_FIELD && field <= GameConfig.LAST_FIELD);
        }
    }

    @Test
    void sameSeedProducesTheSameLayout() {
        Board first = Board.distributeRandomly(new Random(42));
        Board second = Board.distributeRandomly(new Random(42));

        assertThat(first.fieldsOf(FieldKind.BONUS)).isEqualTo(second.fieldsOf(FieldKind.BONUS));
        assertThat(first.fieldsOf(FieldKind.TRAP)).isEqualTo(second.fieldsOf(FieldKind.TRAP));
    }

    @Test
    void reportsSpecialKindOfAField() {
        Map<Integer, FieldKind> layout = new HashMap<>();
        layout.put(5, FieldKind.TRAP);
        layout.put(9, FieldKind.BONUS);
        Board board = new Board(layout);

        assertThat(board.specialFieldAt(5)).contains(FieldKind.TRAP);
        assertThat(board.specialFieldAt(9)).contains(FieldKind.BONUS);
        assertThat(board.specialFieldAt(6)).isEqualTo(Optional.empty());
    }

    @Test
    void rejectsSpecialFieldsOutsideTheBoard() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Board(Collections.singletonMap(0, FieldKind.TRAP)));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Board(Collections.singletonMap(GameConfig.LAST_FIELD + 1, FieldKind.BONUS)));
    }
}
