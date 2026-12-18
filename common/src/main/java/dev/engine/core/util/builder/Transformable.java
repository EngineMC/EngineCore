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
package dev.engine.core.util.builder;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * An interface for classes that can be transformed.
 *
 * @author SCsupercraft
 * @param <S> the self type
 */
@ApiStatus.AvailableSince("1.0.0")
public interface Transformable<S extends Transformable<S>> extends SelfAccessor<S> {
    /**
     * Runs an operation on this object.
     *
     * @param consumer the operation to apply
     * @return this object
     */
    @ApiStatus.NonExtendable
    @Contract(value = "_ -> this")
    default S configure(@NotNull Consumer<S> consumer) {
        consumer.accept(self());
        return self();
    }

    /**
     * Applies a transformation to this object.
     *
     * @param function the function to apply
     * @param <R>      the type to transform to
     * @return the transformed object
     */
    @ApiStatus.NonExtendable
    default <R> R transform(@NotNull Function<S, R> function) {
        return function.apply(self());
    }
}
