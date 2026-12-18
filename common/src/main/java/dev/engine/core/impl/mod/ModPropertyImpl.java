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
package dev.engine.core.impl.mod;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.engine.core.mod.ModProperty;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * An implementation of a {@linkplain ModProperty mod property}.
 *
 * @author SCsupercraft
 * @param <T> the type of value
 */
@ApiStatus.Internal
public class ModPropertyImpl<T> implements ModProperty {
    /** The type of this property. */
    protected final Type type;
    /** The value of this property. */
    protected final T value;

    /**
     * Creates a new property.
     *
     * @param value the value of this property
     * @param type  the type of property
     */
    public ModPropertyImpl(T value, Type type) {
        this.value = value;
        this.type = type;
    }

    @Override
    public @NotNull Type getType() {
        return type;
    }

    @Override
    public @NotNull MapProperty getAsMap() {
        return (MapProperty) this;
    }

    @Override
    public @NotNull ListProperty getAsList() {
        return (ListProperty) this;
    }

    @Override
    public @NotNull String getAsString() {
        return (String) value;
    }

    @Override
    public @NotNull Number getAsNumber() {
        return (Number) value;
    }

    @Override
    public boolean getAsBoolean() {
        return (boolean) value;
    }

    /**
     * An implementation of a {@linkplain ModProperty.MapProperty map property}.
     *
     * @author SCsupercraft
     */
    public static class MapImpl extends ModPropertyImpl<Map<String, ModProperty>> implements ModProperty.MapProperty {
        /**
         * Creates a new map property.
         *
         * @param value the value of this property
         */
        public MapImpl(Map<String, ModProperty> value) {
            super(value, Type.MAP);
        }

        @Override
        public int size() {
            return value.size();
        }

        @Override
        public boolean containsKey(@NotNull String key) {
            return value.containsKey(key);
        }

        @Override
        public @Nullable ModProperty get(@NotNull String key) {
            return value.get(key);
        }

        @Override
        public @NotNull Iterator<Map.Entry<String, ModProperty>> iterator() {
            return value.entrySet().iterator();
        }
    }

    /**
     * An implementation of a {@linkplain ModProperty.ListProperty list property}.
     *
     * @author SCsupercraft
     */
    public static class ListImpl extends ModPropertyImpl<List<ModProperty>> implements ModProperty.ListProperty {
        /**
         * Creates a new list property.
         *
         * @param value the value of this property
         */
        public ListImpl(List<ModProperty> value) {
            super(value, Type.LIST);
        }

        @Override
        public int size() {
            return value.size();
        }

        @Override
        public @NotNull ModProperty get(int index) {
            return value.get(index);
        }

        @Override
        public @NotNull Iterator<ModProperty> iterator() {
            return value.iterator();
        }
    }
}
