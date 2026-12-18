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
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

/**
 * Represents a mod file.
 * <p>
 * Exists for compatibility with Forge-based mod loaders,
 * as a single jar file can contain multiple mods.
 * </p>
 * Only available once the game starts.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public interface ModFile {
    /**
     * Returns a list of mods contained within this file.
     *
     * @return the mods
     */
    @NotNull @Unmodifiable List<ModContainer> getMods();

    /**
     * {@return the scan data}
     */
    @NotNull ModFileScanData getScanData();

    /**
     * {@return the mod file info}
     */
    @NotNull ModFileInfo getFileInfo();
}
