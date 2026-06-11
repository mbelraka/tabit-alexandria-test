package de.tabit.test.alexandria.engine.impl;

import java.util.Random;

/**
 * Creates the board for a new game. Exists as a seam so tests can inject deterministic layouts
 * while production code uses {@link Board#distributeRandomly(Random)}.
 */
@FunctionalInterface
interface BoardFactory {

    Board create(Random random);
}
