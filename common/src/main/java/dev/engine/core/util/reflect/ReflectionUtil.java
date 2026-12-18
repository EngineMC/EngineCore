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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;

/**
 * A utility for handling reflection without the caller
 * having to use a try-catch block or needing
 * a {@code throws} declaration.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public class ReflectionUtil {
    private ReflectionUtil() {}

    /**
     * Gets the value of a static field.
     * <p>
     * This is the equivalent of calling {@link #getInstanceField(Class, String, Object) getInstanceField}
     * with {@code null} as the instance.
     *
     * @param clazz    the class that declared the field
     * @param field    the name of the field
     * @param <T> the type held in the field
     * @return the value of the field
     * @see #getInstanceField(Class, String, Object) for instance fields
     */
    public static <T> T getStaticField(@NotNull Class<?> clazz, @NotNull String field) {
        return getInstanceField(clazz, field, null);
    }

    /**
     * Gets the value of an instance field.
     *
     * @param clazz    the class that declared the field
     * @param field    the name of the field
     * @param instance the instance
     * @param <T> the type held in the field
     * @return the value of the field
     * @see #getStaticField(Class, String) for static fields
     */
    public static <T> T getInstanceField(@NotNull Class<?> clazz, @NotNull String field, @Nullable Object instance) {
        try {
            Field field1 = clazz.getDeclaredField(field);
            field1.setAccessible(true);
            return Types.cast(field1.get(instance));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return Types.uncheckedThrow(e);
        }
    }

    /**
     * Sets the value of a static field.
     * <p>
     * This is the equivalent of calling {@link #setInstanceField(Class, String, Object, Object) getInstanceField}
     * with {@code null} as the instance.
     *
     * @param clazz    the class that declared the field
     * @param field    the name of the field
     * @param value    the new value for the field
     * @see #setInstanceField(Class, String, Object, Object) for instance fields
     */
    public static void setStaticField(@NotNull Class<?> clazz, @NotNull String field, @Nullable Object value) {
        setInstanceField(clazz, field, value, null);
    }

    /**
     * Sets the value of an instance field.
     *
     * @param clazz    the class that declared the field
     * @param field    the name of the field
     * @param value    the new value for the field
     * @param instance the instance
     * @see #setStaticField(Class, String, Object) for static fields
     */
    public static void setInstanceField(@NotNull Class<?> clazz, @NotNull String field, @Nullable Object value, @Nullable Object instance) {
        try {
            Field field1 = clazz.getDeclaredField(field);
            field1.setAccessible(true);
            field1.set(instance, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            Types.uncheckedThrow(e);
        }
    }
}
