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
package dev.engine.core.mod;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Represents either a custom value in the {@code fabric.mod.json},
 * or a mod property in the {@code neoforge.mods.toml}.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public interface ModProperty {
    /**
     * {@return the type of the value}
     */
    @NotNull Type getType();

    /**
     * Returns this value as a {@linkplain Type#MAP map}.
     *
     * @return this value
     * @throws ClassCastException if this value is not a map
     */
    @NotNull MapProperty getAsMap();

    /**
     * Returns this value as a {@linkplain Type#LIST list}.
     *
     * @return this value
     * @throws ClassCastException if this value is not a list
     */
    @NotNull ListProperty getAsList();

    /**
     * Returns this value as a {@linkplain Type#STRING string}.
     *
     * @return this value
     * @throws ClassCastException if this value is not a string
     */
    @NotNull String getAsString();

    /**
     * Returns this value as a {@linkplain Type#NUMBER number}.
     *
     * @return this value
     * @throws ClassCastException if this value is not a number
     */
    @NotNull Number getAsNumber();

    /**
     * Returns this value as a {@linkplain Type#BOOLEAN boolean}.
     *
     * @return this value
     * @throws ClassCastException if this value is not a boolean
     */
    boolean getAsBoolean();

    /**
     * Represents a {@linkplain Type#MAP map} value.
     */
    interface MapProperty extends ModProperty, Iterable<java.util.Map.Entry<String, ModProperty>> {
        /**
         * {@return the number of key-value pairs within this object value}
         */
        int size();

        /**
         * Returns whether a {@code key} is present within this object value.
         *
         * @param key the key to check
         * @return whether the key is present
         */
        boolean containsKey(@NotNull String key);

        /**
         * Gets the value associated with a {@code key} within this object value.
         *
         * @param key the key to check
         * @return the value associated, or {@code null} if no such value is present
         */
        @Nullable ModProperty get(@NotNull String key);
    }

    /**
     * Represents a {@linkplain Type#LIST list} value.
     */
    interface ListProperty extends ModProperty, Iterable<ModProperty> {
        /**
         * {@return the number of values within this array value}
         */
        int size();

        /**
         * Gets the value at {@code index} within this array value.
         *
         * @param index the index of the value
         * @return the value associated
         * @throws IndexOutOfBoundsException if the index is not within {{@link #size()}}
         */
        @NotNull ModProperty get(int index);
    }

    /**
     * The possible types of a custom value.
     */
    enum Type {
        /**
         * A {@linkplain MapProperty map} value.
         */
        MAP,
        /**
         * A {@linkplain ListProperty list} value.
         */
        LIST,
        /**
         * A {@linkplain String string} value.
         */
        STRING,
        /**
         * A {@linkplain Number number} value.
         */
        NUMBER,
        /**
         * A {@linkplain Boolean boolean} value.
         */
        BOOLEAN;

        /**
         * {@return whether this is a map}
         */
        public boolean isMap() {
            return this == MAP;
        }

        /**
         * {@return whether this is a list}
         */
        public boolean isList() {
            return this == LIST;
        }

        /**
         * {@return whether this is a string}
         */
        public boolean isString() {
            return this == STRING;
        }

        /**
         * {@return whether this is a number}
         */
        public boolean isNumber() {
            return this == NUMBER;
        }

        /**
         * {@return whether this is a boolean}
         */
        public boolean isBoolean() {
            return this == BOOLEAN;
        }
    }
}
