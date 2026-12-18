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
package dev.engine.core.transformer;

import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.asm.mixin.transformer.throwables.MixinTransformerError;

import java.util.Objects;

/**
 * An exception for when a class couldn't be transformed.
 *
 * @author SCsupercraft
 */
@NoTransform(disableMixins = true)
@ApiStatus.AvailableSince("1.0.0")
public class TransformerError extends MixinTransformerError {
    /**
     * Creates a new error.
     *
     * @param message the detail message
     */
    public TransformerError(String message) {
        super(message);
    }

    /**
     * Creates a new error.
     *
     * @param message the detail message
     * @param cause   the cause
     */
    public TransformerError(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a new error.
     *
     * @param className the name of the class being transformed
     * @param message   the detail message
     * @return the error
     */
    public static TransformerError forClass(String className, String message) {
        return new TransformerError(formatMessage(className, message));
    }

    /**
     * Creates a new error.
     *
     * @param className the name of the class being transformed
     * @param cause     the cause
     * @return the error
     */
    public static TransformerError forClass(String className, Throwable cause) {
        return new TransformerError(formatMessage(className, null), cause);
    }

    /**
     * Creates a new error.
     *
     * @param className the name of the class being transformed
     * @param message   the detail message
     * @param cause     the cause
     * @return the error
     */
    public static TransformerError forClass(String className, String message, Throwable cause) {
        return new TransformerError(formatMessage(className, message), cause);
    }

    private static String formatMessage(String className, String message) {
        Objects.requireNonNull(className, "className cannot be null");

        StringBuilder sb = new StringBuilder()
                .append("Failed to transform ")
                .append(className);
        if (message != null)
            sb.append(": ").append(message);
        return sb.toString();
    }
}
