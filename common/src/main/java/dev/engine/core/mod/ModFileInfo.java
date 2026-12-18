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

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Represents a mod file.
 * <p>
 * Exists for compatibility with Forge-based mod loaders,
 * as a single jar file can contain multiple mods.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public interface ModFileInfo {
    /**
     * Returns a list of mods contained within this file.
     *
     * @return the mods
     */
    @NotNull @Unmodifiable List<ModMetadata> getMods();

    /**
     * Returns the root file paths for this mod file.
     *
     * @return the root file paths
     */
    @NotNull List<Path> getRootFilePaths();

    /**
     * Returns the path to the underlying mod file.
     *
     * @return the path to the mod file
     */
    @NotNull Path getFilePath();

    /**
     * Gets a path to the given resource contained within the mod file.
     * <p>
     * If no file is present at the given path, this returns empty optional.
     *
     * @param path the path to resource to search for
     * @return the path of the resource if it exists, or an empty optional if it doesn't
     */
    @NotNull Optional<Path> findResource(@NotNull String @NotNull ... path);

    /**
     * {@return the mod file}
     * <p>
     * Only available once the game starts.
     */
    @NotNull ModFile getFile();
}
