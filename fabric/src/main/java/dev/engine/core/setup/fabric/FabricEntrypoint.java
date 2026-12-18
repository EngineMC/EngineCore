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
package dev.engine.core.setup.fabric;

import net.fabricmc.loader.impl.ModContainerImpl;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.impl.setup.fabric.ReflectiveFabricEntrypoint;

/**
 * An abstract class representing an entrypoint.
 * <p>
 * Note: don't use any classes other than
 *       {@link CustomFabricEntrypoint} and
 *       {@link ReflectiveFabricEntrypoint}
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public abstract class FabricEntrypoint {
    /**
     * Creates a new fabric entrypoint.
     */
    public FabricEntrypoint() {
        if (!getClass().equals(ReflectiveFabricEntrypoint.class) && !CustomFabricEntrypoint.class.isAssignableFrom(getClass()))
            throw new IllegalStateException();
    }

    /**
     * {@return whether the entrypoint is optional}
     */
    public abstract boolean isOptional();

    /**
     * {@return the owning mod}
     */
    public abstract @NotNull ModContainerImpl getModContainer();

    /**
     * {@return the class name of the entrypoint}
     */
    public abstract @NotNull String getDefinition();
}
