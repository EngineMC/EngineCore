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
import org.objectweb.asm.Type;

import dev.engine.core.impl.setup.EarlySetup;

import java.lang.annotation.Annotation;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

/**
 * A class holding the results from scanning a mod file.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public final class ModFileScanData {
    private final ModFileInfo owningFile;
    private final Set<ClassInfo> classes = new LinkedHashSet<>();
    private final Set<AnnotationInfo> annotations = new LinkedHashSet<>();

    /**
     * Creates new scan data.
     *
     * @param owningFile the mod file that is being scanned
     */
    @ApiStatus.Internal
    public ModFileScanData(@NotNull ModFileInfo owningFile) {
        EarlySetup.assertCore(1);
        this.owningFile = owningFile;
    }

    /**
     * {@return the mod file that was scanned}
     */
    public @NotNull ModFileInfo getOwningFile() {
        return owningFile;
    }

    /**
     * Gets a set containing the collected class info.
     *
     * @return the class info set
     */
    public @NotNull Set<ClassInfo> getClasses() {
        return classes;
    }

    /**
     * Gets a set containing the collected annotation info.
     *
     * @return the annotation info set
     */
    public @NotNull Set<AnnotationInfo> getAnnotations() {
        return annotations;
    }

    /**
     * Computes a stream of annotation info matching a class
     * that is annotated with the given annotation type.
     *
     * @param type the annotation type
     * @return the computed stream
     */
    public @NotNull Stream<AnnotationInfo> getAnnotatedBy(Class<? extends Annotation> type) {
        return getAnnotations().stream()
                .filter(ad -> ad.annotation.is(type));
    }

    /**
     * Represents information collected on a certain class.
     *
     * @param type       the type representing the class
     * @param superType  the type representing the super
     *                   type of the class
     * @param interfaces the types representing the interfaces
     *                   that were implemented by the class
     */
    @ApiStatus.AvailableSince("1.0.0")
    public record ClassInfo(@NotNull Type type, @Nullable Type superType, @NotNull Type @NotNull [] interfaces) {
        /**
         * Created a new class information record.
         *
         * @param type       the type representing the class
         * @param superType  the type representing the super
         *                   type of the class
         * @param interfaces the types representing the interfaces
         *                   that were implemented by the class
         */
        public ClassInfo {}

        /**
         * {@return the information for the given class}
         *
         * @param clazz the class
         */
        public static @NotNull ClassInfo of(@NotNull Class<?> clazz) {
            Class<?>[] arr1 = clazz.getInterfaces();
            Type[] arr2 = new Type[arr1.length];
            for (int i = 0; i < arr1.length; i++) {
                arr2[i] = getObjectType(arr1[i]);
            }

            Class<?> superclass = clazz.getSuperclass();
            return new ClassInfo(getObjectType(clazz), superclass != null ? getObjectType(superclass) : null, arr2);
        }

        private static @NotNull Type getObjectType(@NotNull Class<?> clazz) {
            return Type.getObjectType(Type.getInternalName(clazz));
        }

        @Override
        public boolean equals(Object object) {
            if (!(object instanceof ClassInfo info)) return false;
            return Objects.equals(type, info.type)
                    && Objects.equals(superType, info.superType)
                    && Objects.deepEquals(interfaces, info.interfaces);
        }

        @Override
        public int hashCode() {
            return Objects.hash(type, superType, Arrays.hashCode(interfaces));
        }
    }

    /**
     * Represents information collected on a certain annotation.
     *
     * @param annotatedType the type that was annotated
     * @param annotation    the annotation
     */
    @ApiStatus.AvailableSince("1.0.0")
    public record AnnotationInfo(@NotNull Type annotatedType, @NotNull ModAnnotation annotation) {}
}
