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
package dev.engine.core.setup;

import org.apache.commons.lang3.function.FailableRunnable;
import org.jetbrains.annotations.ApiStatus;

import dev.engine.core.mod.ModContainer;
import dev.engine.core.platform.LoadEnvironment;

/**
 * A record containing information about an entrypoint for a mod.
 *
 * @author SCsupercraft
 * @param owningMod   the mod the entrypoint is for
 * @param environment the load environment of the entrypoint
 * @param definition  the class name of the entrypoint
 * @param runnable    a runnable to run the entrypoint
 */
@ApiStatus.AvailableSince("1.0.0")
public record Entrypoint(
        ModContainer owningMod,
        LoadEnvironment environment,
        String definition,
        FailableRunnable<Throwable> runnable
) {
    /**
     * Creates a new entrypoint.
     *
     * @param owningMod   the mod the entrypoint is for
     * @param environment the load environment of the entrypoint
     * @param definition  the class name of the entrypoint
     * @param runnable    a runnable to run the entrypoint
     */
    public Entrypoint {}
}
