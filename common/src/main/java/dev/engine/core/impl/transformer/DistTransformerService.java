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
package dev.engine.core.impl.transformer;

import org.jetbrains.annotations.ApiStatus;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.ClassNode;

import dev.engine.core.platform.Dist;
import dev.engine.core.platform.OnlyIn;
import dev.engine.core.platform.Platform;
import dev.engine.core.transformer.*;

import java.util.Collection;
import java.util.HashSet;

/**
 * The dist transformer service is responsible
 * for processing {@link OnlyIn @OnlyIn} annotations.
 *
 * @author SCsupercraft
 */
@NoTransform(disableMixins = true)
@ApiStatus.Internal
public final class DistTransformerService implements TransformerService {
    private final Dist dist;

    /**
     * Creates the dist transformer service.
     */
    public DistTransformerService() {
        this.dist = Platform.getDist();
    }

    @Override
    public boolean transform(String className, ClassNode classNode) throws TransformerError {
        Visitor visitor = new Visitor(Opcodes.ASM9, dist.name());
        classNode.accept(visitor);

        if (visitor.removedClass())
            throw new InvalidDistException("Cannot load class '" + className + "' for invalid dist '" + dist + "'");

        if (!visitor.isEmpty()) {
            classNode.methods.removeIf(node -> visitor.getRemovedMethods().contains(node.name + node.desc));
            classNode.fields.removeIf(node -> visitor.getRemovedFields().contains(node.name + node.desc));
            return true;
        }
        return false;
    }

    @NoTransform(disableMixins = true)
    private static final class Visitor extends ClassVisitor {
        private static final String ONLY_IN_DESCRIPTOR = Type.getDescriptor(OnlyIn.class);
        private final Collection<String> removedMethods = new HashSet<>();
        private final Collection<String> removedFields = new HashSet<>();
        private boolean removedClass = false;
        private final String dist;

        @NoTransform(disableMixins = true)
        private final class OnlyInVisitor extends AnnotationVisitor {
            private final Runnable onMismatch;

            private OnlyInVisitor(int api, Runnable onMismatch) {
                super(api);
                this.onMismatch = onMismatch;
            }

            @Override
            public void visitEnum(String name, String descriptor, String value) {
                if ("value".equals(name) && !dist.equals(value)) {
                    onMismatch.run();
                }
            }
        }

        private AnnotationVisitor visitMemberAnnotation(String descriptor, Runnable onEnvMismatch) {
            if (ONLY_IN_DESCRIPTOR.equals(descriptor)) {
                return new OnlyInVisitor(api, onEnvMismatch);
            }
            return null;
        }

        public Visitor(int api, String dist) {
            super(api);
            this.dist = dist;
        }

        @Override
        public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
            if (ONLY_IN_DESCRIPTOR.equals(descriptor)) {
                return new OnlyInVisitor(api, () -> removedClass = true);
            }
            return null;
        }

        @Override
        public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
            return new Field(name, descriptor);
        }

        @Override
        public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
            return new Method(name + descriptor);
        }

        public boolean removedClass() {
            return removedClass;
        }

        public Collection<String> getRemovedFields() {
            return removedFields;
        }

        public Collection<String> getRemovedMethods() {
            return removedMethods;
        }

        public boolean isEmpty() {
            return removedFields.isEmpty() && removedMethods.isEmpty();
        }

        @NoTransform(disableMixins = true)
        private final class Field extends FieldVisitor {
            private final String name;
            private final String descriptor;

            public Field(String name, String descriptor) {
                super(Visitor.this.api);
                this.name = name;
                this.descriptor = descriptor;
            }

            @Override
            public AnnotationVisitor visitAnnotation(String annotationDescriptor, boolean visible) {
                return visitMemberAnnotation(annotationDescriptor, () -> removedFields.add(name + descriptor));
            }
        }

        @NoTransform(disableMixins = true)
        private final class Method extends MethodVisitor {
            private final String methodId;

            public Method(String methodId) {
                super(Visitor.this.api);
                this.methodId = methodId;
            }

            @Override
            public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
                return visitMemberAnnotation(descriptor, () -> removedMethods.add(methodId));
            }
        }
    }
}
