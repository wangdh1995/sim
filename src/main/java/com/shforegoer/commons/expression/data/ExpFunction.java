package com.shforegoer.commons.expression.data;

/**
 *
 * @version 1.0
 *
 * @since JavaFX2.0 JDK1.8
 */
@FunctionalInterface
public interface ExpFunction<T, U, R> {
    R apply(T t, U u);
}
