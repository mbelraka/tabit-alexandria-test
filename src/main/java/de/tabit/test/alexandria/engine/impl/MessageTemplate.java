package de.tabit.test.alexandria.engine.impl;

import static java.lang.String.format;

/**
 * Common contract of all text template enums ({@link Messages}, {@link Errors}): a printf-style
 * template rendered via {@link #with(Object...)}.
 */
interface MessageTemplate {

    String template();

    /** Renders this template with the given arguments. */
    default String with(Object... args) {
        return format(template(), args);
    }
}
