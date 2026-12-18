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
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.util.builder.IBuilder;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * An {@link AnnotatedElement} implementation backed
 * by an {@linkplain ImmutableMap immutable map}.
 *
 * @author SCsupercraft
 * @param annotations the annotations
 */
@SuppressWarnings("unchecked")
@ApiStatus.AvailableSince("1.0.0")
public record AnnotationSource(@NotNull ImmutableMap<Class<? extends Annotation>, Annotation> annotations) implements AnnotatedElement {
    /**
     * An annotation source with no annotations.
     */
    public static final @NotNull AnnotationSource UNANNOTATED = new AnnotationSource(ImmutableMap.of());

    /**
     * Converts the given annotated element into an annotation source.
     *
     * @param element the annotated element
     * @return the annotation source
     */
    public static @NotNull AnnotationSource sourceOf(@NotNull AnnotatedElement element) {
        return element instanceof AnnotationSource source
                ? source : edit(element).build();
    }

    /**
     * Creates a new annotation source builder containing
     * the annotations on the given element.
     *
     * @param element the annotated element
     * @return the builder
     */
    public static @NotNull Builder edit(@NotNull AnnotatedElement element) {
        Builder builder = builder();
        if (element instanceof AnnotationSource source)
            builder.addFrom(source);
        else
            builder.addAll(element.getDeclaredAnnotations());
        return builder;
    }

    /**
     * Creates a new annotation source builder.
     *
     * @return the builder
     */
    public static @NotNull Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new annotation source.
     *
     * @param annotations the annotations
     */
    public AnnotationSource {
        for (Map.Entry<Class<? extends Annotation>, Annotation> entry : annotations.entrySet()) {
            Class<? extends Annotation> key = entry.getKey();
            Class<? extends Annotation> value = entry.getValue().annotationType();

            if (key != value)
                throw new IllegalArgumentException("Annotation type mismatch: " + key.getSimpleName() + " != " + value.getSimpleName());
        }
    }

    @Override
    public @NotNull Annotation @NotNull [] getAnnotations() {
        return getDeclaredAnnotations();
    }

    @Override
    public <T extends Annotation> T getAnnotation(@NotNull Class<T> annotationClass) {
        return getDeclaredAnnotation(annotationClass);
    }

    @Override
    public <T extends Annotation> @NotNull T @NotNull [] getAnnotationsByType(@NotNull Class<T> annotationClass) {
        return getDeclaredAnnotationsByType(annotationClass);
    }

    @Override
    public @NotNull Annotation @NotNull [] getDeclaredAnnotations() {
        return annotations.values().toArray(Annotation[]::new);
    }

    @Override
    public <T extends Annotation> T getDeclaredAnnotation(@NotNull Class<T> annotationClass) {
        return (T) annotations.get(annotationClass);
    }

    @Override
    public @NotNull String toString() {
        return annotations.isEmpty() ? "" :
                Stream.of(getDeclaredAnnotations())
                        .map(Annotation::toString)
                        .collect(Collectors.joining(" "));
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof AnnotationSource source
                && annotations.equals(source.annotations);
    }

    @Override
    public int hashCode() {
        return annotations.hashCode();
    }

    /**
     * A builder class for creating an {@linkplain AnnotationSource
     * annotation source}.
     *
     * @author SCsupercraft
     */
    public static final class Builder implements IBuilder<AnnotationSource, Builder> {
        private final ImmutableMap.Builder<Class<? extends Annotation>, Annotation> mapBuilder = ImmutableMap.builder();

        private Builder() {}

        /**
         * Adds a new annotation to this source.
         *
         * @param annotation the annotation
         * @return this builder, for chaining
         */
        public @NotNull Builder add(@NotNull Annotation annotation) {
            mapBuilder.put(annotation.annotationType(), annotation);
            return this;
        }

        /**
         * Adds a new annotation to this source.
         *
         * @param annotation the annotation data
         * @return this builder, for chaining
         */
        public @NotNull Builder add(@NotNull AnnotationData<?> annotation) {
            return add(annotation.newInstance());
        }

        /**
         * Adds new annotations to this source.
         *
         * @param annotations the annotations
         * @return this builder, for chaining
         */
        public @NotNull Builder addAll(@NotNull Annotation @NotNull [] annotations) {
            for (Annotation annotation : annotations) {
                add(annotation);
            }
            return this;
        }

        /**
         * Adds new annotations to this source.
         *
         * @param annotations the annotations
         * @return this builder, for chaining
         */
        public @NotNull Builder addAll(@NotNull Collection<Annotation> annotations) {
            annotations.forEach(this::add);
            return this;
        }

        /**
         * Adds new annotations to this source
         * from another source.
         *
         * @param source the annotation source
         * @return this builder, for chaining
         */
        public @NotNull Builder addFrom(@NotNull AnnotationSource source) {
            mapBuilder.putAll(source.annotations);
            return this;
        }

        /**
         * Builds the annotation source.
         *
         * @return the annotation source
         */
        @Override
        public @NotNull AnnotationSource build() {
            return new AnnotationSource(mapBuilder.buildKeepingLast());
        }
    }
}
