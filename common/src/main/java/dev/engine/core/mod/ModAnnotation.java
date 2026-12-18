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
import org.objectweb.asm.Type;

import dev.engine.core.util.reflect.annotation.AnnotationData;

import java.lang.annotation.Annotation;
import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * A mod annotation represents an annotation discovered
 * during mod scanning.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public final class ModAnnotation {
    private final Map<String, Object> values;
    private final Type annotationType;

    /**
     * Creates a new mod annotation.
     *
     * @param annotationType the annotation type
     * @param values         the map containing the values of this annotation
     */
    @ApiStatus.Internal
    public ModAnnotation(@NotNull Type annotationType, @NotNull Map<String, Object> values) {
        this.annotationType = annotationType;
        this.values = Collections.unmodifiableMap(values);
    }

    /**
     * Checks if this annotation matches the given annotation type.
     *
     * @param aClass the annotation type to match against
     * @return whether the annotation types match
     */
    public boolean is(@NotNull Class<? extends Annotation> aClass) {
        return Type.getType(aClass).equals(annotationType);
    }

    /**
     * Loads the annotation using the given class loader.
     *
     * @param cl the class loader
     * @return the loaded annotation
     * @throws ClassNotFoundException if a class couldn't be found
     */
    @SuppressWarnings("unchecked")
    public @NotNull AnnotationData<?> loadAnnotation(@NotNull ClassLoader cl) throws ClassNotFoundException {
        Class<?> aClass = Class.forName(annotationType.getClassName(), true, cl);

        Map<String, Object> copy = new HashMap<>(values);
        for (Method method : aClass.getDeclaredMethods()) {
            String name = method.getName();
            if (method.getParameters().length > 0)
                continue;

            Object object = copy.get(name);
            if (object != null) {
                copy.put(name, tryLoad(object, cl, method.getReturnType()));
                continue;
            }

            copy.put(name, method.getDefaultValue());
        }

        return new AnnotationData<>((Class<? extends Annotation>) aClass, copy);
    }

    /**
     * Loads and instantiates the annotation using the given class.
     *
     * @param aClass the annotation class
     * @param <A>    the type of annotation
     * @return the loaded annotation
     * @throws IllegalArgumentException if the given class doesn't match this annotation
     * @throws ClassNotFoundException if a class couldn't be found
     */
    @SuppressWarnings("unchecked")
    public <A extends Annotation> @NotNull A loadAnnotation(@NotNull Class<A> aClass) throws ClassNotFoundException {
        if (!is(aClass))
            throw new IllegalArgumentException();
        return (A) loadAnnotation(aClass.getClassLoader()).newInstance();
    }

    /**
     * {@return the type of annotation this represents}
     */
    public @NotNull Type getAnnotationType() {
        return annotationType;
    }

    /**
     * A record that represents an unloaded enum constant.
     *
     * @author SCsupercraft
     * @param type         the type of enum
     * @param constantName the name of the enum constant
     */
    @ApiStatus.AvailableSince("1.0.0")
    public record UnloadedEnum(@NotNull Type type, @NotNull String constantName) {}

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static @NotNull Object tryLoad(@NotNull Object value, @NotNull ClassLoader cl, Class<?> returnType) throws ClassNotFoundException {
        if (value instanceof UnloadedEnum(Type type, String constantName)) {
            Class<? extends Enum> enumClass = (Class<? extends Enum>) Class.forName(type.getClassName(), true, cl);
            return Enum.valueOf(enumClass, constantName);
        }
        else if (value instanceof ModAnnotation annotation) {
            return annotation.loadAnnotation(cl);
        }
        else if (value.getClass().isArray()) {
            Class<?> component = Objects.requireNonNull(returnType.componentType());
            Object[] arr = (Object[]) value;
            Object[] arr1 = (Object[]) Array.newInstance(component, arr.length);

            for (int i = 0; i < arr.length; i++) {
                arr1[i] = tryLoad(arr[i], cl, null);
            }
            return arr1;
        }
        return value;
    }
}
