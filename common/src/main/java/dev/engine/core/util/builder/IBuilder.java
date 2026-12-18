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

/**
 * An interface which can be used to identify a class as a builder object
 * from the Builder design pattern. Builders are capable of creating and
 * configuring objects or results that normally take multiple steps to
 * construct or are very complex to derive.
 * <p>
 * The builder interface defines a single method, {@link #build()}, that
 * classes must implement. The result of this method should be the final
 * configured object or result after all building operations are performed.
 * </p>
 *
 * @apiNote This interface extends the {@link Transformable} interface,
 *          which provides useful APIs when using builders. It also
 *          extends the {@link SelfAccessor} interface that adds
 *          the {@link #self()} method which should be used
 *          by implementations for chaining.
 * @author SCsupercraft
 * @param <T> the type of object that the builder will construct
 * @param <S> the self type
 */
@ApiStatus.AvailableSince("1.0.0")
public interface IBuilder<T, S extends IBuilder<T, S>> extends Transformable<S> {
    /**
     * {@return this builder, for chaining}
     */
    @Override
    @ApiStatus.NonExtendable
    @Contract(value = "-> this", pure = true)
    default S self() {
        return Transformable.super.self();
    }

    /**
     * Constructs a new object based on the configured parameters.
     *
     * @return the object constructed by this builder
     */
    @NotNull T build();
}
