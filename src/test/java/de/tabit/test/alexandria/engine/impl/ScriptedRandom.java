package de.tabit.test.alexandria.engine.impl;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/**
 * Deterministic {@link Random} whose {@code nextInt(bound)} returns pre-scripted values, used to
 * force specific bonus/trap types in tests. Falls back to 0 when the script is exhausted.
 */
final class ScriptedRandom extends Random {

    private static final long serialVersionUID = 1L;

    private final Deque<Integer> scriptedValues = new ArrayDeque<>();

    ScriptedRandom(int... values) {
        for (int value : values) {
            scriptedValues.add(value);
        }
    }

    @Override
    public int nextInt(int bound) {
        Integer scripted = scriptedValues.poll();
        return scripted == null ? 0 : Math.min(scripted, bound - 1);
    }
}
