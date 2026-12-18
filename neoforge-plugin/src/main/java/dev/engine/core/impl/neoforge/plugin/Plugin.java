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
package dev.engine.core.impl.neoforge.plugin;

import net.neoforged.neoforgespi.ILaunchContext;
import net.neoforged.neoforgespi.language.IModInfo;

import java.util.function.Function;

/**
 * A class containing static fields for variables that
 * need to be passed between the frontend (game layer)
 * and the backend (plugin layer).
 *
 * @author SCsupercraft
 */
public final class Plugin {
    private Plugin() {}

    /**
     * The launch context.
     */
    public static ILaunchContext context;

    /**
     * The entrypoint storage.
     */
    public static Function<IModInfo, Runnable> entrypointStorage;
}
