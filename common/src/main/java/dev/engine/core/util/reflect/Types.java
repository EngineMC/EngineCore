/*
 * EngineCore is part of the Engine project.
 * Copyright 2026 (c) SCsupercraft and contributors
 *
 * SPDX-License-Identifier: LGPL-2.1-only
 *
 * EngineCore is free software: you can redistribute it and/or modify it under the terms
 * of the GNU Lesser General Public License as published by the Free Software Foundation,
 * only version 2.1 of the License.
 *
 * EngineCore is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License along with EngineCore.
 * If not, see <https://www.gnu.org/licenses/old-licenses/lgpl-2.1.en.html>.
 */
package dev.engine.core.util.reflect;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;
import java.util.function.IntFunction;

/**
 * A general-purpose utility class for working with types.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public class Types {
    private Types() {}

    /**
     * Performs an unchecked cast, useful in places
     * with impossible bounds where other methods aren't an option.
     *
     * @param object the object to cast
     * @param <T>    the type to cast to
     * @return the cast object
     */
    @SuppressWarnings("unchecked")
    @Contract(value = "null -> null; !null -> param1", pure = true)
    public static <T> T cast(Object object) {
        return object == null ? null : (T) object;
    }

    /**
     * Throws an exception.
     *
     * @param throwable the exception
     * @param <T> the type to throw
     * @param <U> the type to return
     * @return nothing
     * @throws T always
     */
    @SuppressWarnings("unchecked")
    public static <T extends Throwable, U> @NotNull U uncheckedThrow(@NotNull Throwable throwable) throws T {
        throw (T) throwable;
    }

    /**
     * Converts an array of one type into another.
     *
     * @param array     the input array
     * @param factory   the array factory
     * @param converter the type converter
     * @param <T>       the input type
     * @param <R>       the resultant type
     * @return the converted array
     */
    public static <T, R> @NotNull R @NotNull [] convertArray(
            @NotNull T @NotNull [] array,
            @NotNull IntFunction<R[]> factory,
            @NotNull Function<T, R> converter
    ) {
        R[] result = factory.apply(array.length);
        for (int i = 0; i < array.length; i++) {
            result[i] = converter.apply(array[i]);
        }
        return result;
    }
}
