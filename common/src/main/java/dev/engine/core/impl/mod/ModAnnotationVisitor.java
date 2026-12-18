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

import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import dev.engine.core.mod.ModAnnotation;
import dev.engine.core.mod.ModFileScanData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * An annotation visitor for creating {@link ModFileScanData}.
 *
 * @author SCsupercraft
 */
final class ModAnnotationVisitor extends AnnotationVisitor {
    private final Type annotationType;
    private final Map<String, Object> data = new HashMap<>();
    private final Consumer<ModAnnotation> consumer;

    ModAnnotationVisitor(Type annotationType, Consumer<ModAnnotation> consumer) {
        super(Opcodes.ASM9);
        this.annotationType = annotationType;
        this.consumer = consumer;
    }

    @Override
    public void visit(String name, Object value) {
        data.put(name, value);
    }

    @Override
    public void visitEnum(String name, String descriptor, String value) {
        data.put(name, new ModAnnotation.UnloadedEnum(Type.getType(descriptor), value));
    }

    @Override
    public AnnotationVisitor visitArray(String name) {
        return new ArrayVisitor((array) -> data.put(name, array));
    }

    @Override
    public AnnotationVisitor visitAnnotation(String name, String descriptor) {
        return new ModAnnotationVisitor(Type.getType(descriptor), (a) -> data.put(name, a));
    }

    @Override
    public void visitEnd() {
        consumer.accept(new ModAnnotation(annotationType, data));
    }

    private static class ArrayVisitor extends AnnotationVisitor {
        private final Consumer<Object[]> consumer;
        private final List<Object> list = new ArrayList<>();

        public ArrayVisitor(Consumer<Object[]> consumer) {
            super(Opcodes.ASM9);
            this.consumer = consumer;
        }

        @Override
        public void visit(String name, Object value) {
            list.add(value);
        }

        @Override
        public void visitEnum(String name, String descriptor, String value) {
            list.add(new ModAnnotation.UnloadedEnum(Type.getType(descriptor), value));
        }

        @Override
        public AnnotationVisitor visitArray(String name) {
            return new ArrayVisitor(list::add);
        }

        @Override
        public AnnotationVisitor visitAnnotation(String name, String descriptor) {
            return new ModAnnotationVisitor(Type.getType(descriptor), list::add);
        }

        @Override
        public void visitEnd() {
            consumer.accept(list.toArray());
        }
    }
}
