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
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import dev.engine.core.mod.ModFileScanData;

/**
 * A class visitor for creating {@link ModFileScanData}.
 *
 * @author SCsupercraft
 */
final class ModClassVisitor extends ClassVisitor {
    private final ModFileScanData scanData;
    private Type type;
    private Type superType;
    private Type[] interfaces;

    ModClassVisitor(ModFileScanData scanData) {
        super(Opcodes.ASM9);
        this.scanData = scanData;
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
        this.type = Type.getObjectType(name);
        this.superType = Type.getObjectType(superName);
        this.interfaces = new Type[interfaces.length];
        for (int i = 0; i < interfaces.length; i++) {
            this.interfaces[i] = Type.getObjectType(interfaces[i]);
        }
    }

    @Override
    public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
        return new ModAnnotationVisitor(Type.getType(descriptor),
                a -> scanData.getAnnotations().add(new ModFileScanData.AnnotationInfo(type, a)));
    }

    @Override
    public void visitEnd() {
        scanData.getClasses().add(new ModFileScanData.ClassInfo(type, superType, interfaces));
    }
}
