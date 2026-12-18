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
package dev.engine.core.impl.setup.neoforge;

import net.neoforged.neoforgespi.ILaunchContext;
import net.neoforged.neoforgespi.language.IModInfo;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.util.reflect.ReflectionUtil;

import java.util.function.Function;

/**
 * An internal class used to interface with the plugin backend.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public class PluginAccess {
    private static final Class<?> CLASS;

    static {
        try {
            CLASS = PluginAccess.class.getClassLoader().loadClass("dev.engine.core.impl.neoforge.plugin.Plugin");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Failed to find plugin backend", e);
        }
    }

    /**
     * {@return the launch context}
     */
    public static @NotNull ILaunchContext context() {
        try {
            return ReflectionUtil.getStaticField(CLASS, "context");
        } catch (Throwable t) {
            throw new IllegalStateException("Failed to get launch context", t);
        }
    }

    /**
     * Sets the entrypoint storage.
     *
     * @param entrypointStorage the entrypoint storage
     */
    static void setEntrypointStorage(@NotNull Function<IModInfo, Runnable> entrypointStorage) {
        try {
            ReflectionUtil.setStaticField(CLASS, "entrypointStorage", entrypointStorage);
        } catch (Throwable t) {
            throw new IllegalStateException("Failed to set entrypoint storage", t);
        }
    }

    private PluginAccess() {}
}
