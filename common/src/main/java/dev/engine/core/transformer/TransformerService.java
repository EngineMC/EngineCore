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
package dev.engine.core.transformer;

import org.jetbrains.annotations.ApiStatus;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.MixinEnvironment;

import dev.engine.core.mod.ModFileInfo;
import dev.engine.core.util.issue.IssueReporter;

/**
 * A service for participating in the transformation pipeline.
 * <p>
 * Allows for applying bytecode modifications.
 * </p>
 * Please use the {@link NoTransform} annotation for any classes
 * that might be loaded when calling {@link #transform(String, ClassNode)}
 * to avoid any {@linkplain StackOverflowError stack overflow errors}.
 */
@ApiStatus.AvailableSince("1.0.0")
public interface TransformerService {
    /**
     * Prepares the mod file for the transformer service.
     * <p>
     * This can be used to read and validate configuration files.
     *
     * @param file     the mod file
     * @param reporter the issue reporter for the mod file
     */
    default void prepareModFile(ModFileInfo file, IssueReporter reporter) {

    }

    /**
     * Prepares the transformer service.
     * <p>
     * Called after all mod files have been prepared.
     *
     * @param environment the mixin environment
     */
    default void prepare(MixinEnvironment environment) {

    }

    /**
     * Apply transformations to the supplied class if applicable.
     *
     * @param className the fully qualified name of the target class
     * @param classNode the {@link ClassNode} representing the class
     * @return {@code true} if any modifications were applied,
     *         {@code false} if the class was left unchanged
     */
    boolean transform(String className, ClassNode classNode) throws TransformerError;

    /**
     * {@return the priority of this service} Higher values indicate that the
     * service should be processed earlier.
     * <p>
     * The default priority is {@code 1}.
     */
    default int priority() {
        return 1;
    }
}
