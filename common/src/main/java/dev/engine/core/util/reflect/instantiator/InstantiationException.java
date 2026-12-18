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
package dev.engine.core.util.reflect.instantiator;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Thrown when a class cannot be instantiated by an {@link Instantiator}.
 * <p>
 * This exception indicates that no valid constructor could be selected, required
 * parameters were missing, or the underlying constructor threw an exception
 * during invocation.
 */
@ApiStatus.AvailableSince("1.0.0")
public class InstantiationException extends RuntimeException {
    /**
     * Creates a new {@link InstantiationException} with a detailed message describing
     * why instantiation failed.
     *
     * @param clazz   the class that failed to instantiate
     * @param message the detail message explaining the failure
     */
    public InstantiationException(@NotNull Class<?> clazz, @NotNull String message) {
        super("An error occurred while instantiating %s: %s".formatted(clazz.getName(), message));
    }

    /**
     * Creates a new {@link InstantiationException} wrapping the underlying cause of the
     * failure.
     *
     * @param clazz the class that failed to instantiate
     * @param cause the underlying cause, or {@code null} if unknown
     */
    public InstantiationException(@NotNull Class<?> clazz, @Nullable Throwable cause) {
        super("An error occurred while instantiating %s".formatted(clazz.getName()), cause);
    }
}
