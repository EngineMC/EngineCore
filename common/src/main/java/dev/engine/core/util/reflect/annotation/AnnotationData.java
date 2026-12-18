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
package dev.engine.core.util.reflect.annotation;

import com.google.common.collect.ImmutableMap;
import org.apache.commons.lang3.AnnotationUtils;
import org.apache.commons.lang3.exception.UncheckedException;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.util.builder.IBuilder;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * A class that represents an annotation.
 * <p>
 * It can be used to create instances of annotations,
 * or for serialisation of annotations.
 *
 * @author SCsupercraft
 * @param <A> the type of annotation
 */
@SuppressWarnings("unchecked")
@ApiStatus.AvailableSince("1.0.0")
public final class AnnotationData<A extends Annotation> {
    private static final Map<Class<?>, Class<?>> boxedToPrimitiveMap = Map.of(
            Boolean.class, boolean.class,
            Byte.class, byte.class,
            Short.class, short.class,
            Character.class, char.class,
            Integer.class, int.class,
            Long.class, long.class,
            Float.class, float.class,
            Double.class, double.class
    );
    private final Class<A> aClass;
    private final Map<String, Object> data;

    /**
     * Creates a new annotation data builder.
     *
     * @param aClass the annotation class
     * @param <A>    the type of annotation
     * @return the builder
     */
    public static <A extends Annotation> @NotNull Builder<A> builder(@NotNull Class<A> aClass) {
        return new Builder<>(aClass);
    }

    /**
     * Gets the annotation data for an annotation.
     *
     * @param annotation the annotation
     * @param <A>        the type of annotation
     * @return the annotation data
     */
    public static <A extends Annotation> @NotNull AnnotationData<A> getData(@NotNull A annotation) {
        Map<String, Object> dataMap = getDataMap(annotation);
        for (Map.Entry<String, Object> entry : dataMap.entrySet()) {
            if (entry.getValue() instanceof Annotation annotation1) {
                entry.setValue(getData(annotation1));
            }
        }
        return new AnnotationData<>((Class<A>) annotation.annotationType(), dataMap);
    }

    private static <A extends Annotation> @NotNull Map<String, Object> getDataMap(@NotNull A annotation) {
        if (Proxy.isProxyClass(annotation.getClass())) {
            InvocationHandler handler = Proxy.getInvocationHandler(annotation);

            // Convert to HashMap for mutability.
            if (handler instanceof Impl impl)
                return new HashMap<>(impl.data);
        }

        Map<String, Object> map = new HashMap<>();
        for (Method method : annotation.annotationType().getDeclaredMethods()) {
            if (method.getParameterTypes().length > 0)
                continue;
            try {
                map.put(method.getName(), method.invoke(annotation));
            } catch (ReflectiveOperationException ex) {
                throw new UncheckedException(ex);
            }
        }
        return map;
    }

    /**
     * Creates new annotation data with
     * the given annotation type and values.
     *
     * @param aClass the type of annotation
     * @param data   the values for the annotation
     */
    public AnnotationData(@NotNull Class<A> aClass, @NotNull Map<String, Object> data) {
        this.aClass = aClass;

        ImmutableMap.Builder<String, Object> builder = ImmutableMap.builder();
        for (Method method : aClass.getDeclaredMethods()) {
            if (method.getParameterTypes().length > 0)
                continue;
            String name = method.getName();
            Object value = data.get(name);

            if (value == null) {
                Object defaultValue = method.getDefaultValue();
                if (defaultValue == null)
                    throw new NullPointerException("No value for required annotation method "
                            + name + " for annotation class " + aClass.getName());

                value = defaultValue;
            }

            Class<?> returnType = method.getReturnType();
            Class<?> valueType;
            if (value instanceof AnnotationData<?> data1) {
                valueType = data1.annotationType();
            } else if (value instanceof Annotation annotation) {
                valueType = annotation.annotationType();
            } else {
                valueType = boxedToPrimitiveMap.getOrDefault(value.getClass(), value.getClass());
            }

            if (!returnType.isAssignableFrom(valueType))
                throw new IllegalArgumentException("Expected " + returnType.getName() + " but found " + valueType.getName());

            builder.put(name, value);
        }
        this.data = builder.buildOrThrow();
    }

    /**
     * Creates a new instance of the annotation.
     *
     * @return the annotation instance
     */
    public @NotNull A newInstance() {
        ImmutableMap.Builder<String, Object> map = ImmutableMap.builder();
        data.forEach((key, value) ->
            map.put(key, value instanceof AnnotationData<?> data1
                    ? data1.newInstance() : value)
        );

        return (A) Proxy.newProxyInstance(aClass.getClassLoader(),
                new Class[]{ aClass }, new Impl(aClass, map.buildOrThrow()));
    }

    /**
     * {@return the annotation type}
     */
    public @NotNull Class<A> annotationType() {
        return aClass;
    }

    /**
     * A builder class for creating an {@link AnnotationData} instance.
     *
     * @param <A> the type of annotation
     * @author SCsupercraft
     */
    @ApiStatus.AvailableSince("1.0.0")
    public static final class Builder<A extends Annotation> implements IBuilder<AnnotationData<A>, Builder<A>> {
        private final @NotNull Class<A> aClass;
        private final @NotNull ImmutableMap.Builder<String, Object> mapBuilder = ImmutableMap.builder();

        private Builder(@NotNull Class<A> aClass) {
            this.aClass = aClass;
        }

        /**
         * Adds a value to the annotation.
         *
         * @param name  the name of the value
         * @param value the value
         * @return this builder, for chaining
         * @throws IllegalArgumentException if the value is of an illegal type
         */
        public @NotNull Builder<A> add(@NotNull String name, @NotNull Object value) {
            Class<?> clazz = value.getClass();
            if (isInvalidType(clazz, true))
                throw new IllegalArgumentException("Invalid annotation value (" + clazz.getSimpleName() + "): " + value);

            mapBuilder.put(name, value);
            return this;
        }

        private static boolean isInvalidType(@NotNull Class<?> clazz, boolean root) {
            if (clazz.isArray()) return !root || isInvalidType(clazz.componentType(), false);

            return (clazz == AnnotationData.class && root)
                    || clazz.isAnnotation()
                    || clazz.isEnum()
                    || clazz.isPrimitive()
                    || boxedToPrimitiveMap.containsKey(clazz);
        }

        /**
         * Builds the {@link AnnotationData} instance.
         *
         * @return the instance
         */
        @Override
        public @NotNull AnnotationData<A> build() {
            return new AnnotationData<>(aClass, mapBuilder.buildOrThrow());
        }
    }

    private record Impl(@NotNull Class<?> aClass, @NotNull ImmutableMap<String, Object> data) implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            switch (name) {
                case "toString" -> {
                    return AnnotationUtils.toString((Annotation) proxy);
                }
                case "hashCode" -> {
                    return AnnotationUtils.hashCode((Annotation) proxy);
                }
                case "equals" -> {
                    return AnnotationUtils.equals((Annotation) proxy, (Annotation) args[0]);
                }
                case "annotationType" -> {
                    return aClass;
                }
                default -> {
                    Object value = data.get(name);
                    if (value != null) return value;
                    throw new NoSuchMethodError();
                }
            }
        }
    }
}
