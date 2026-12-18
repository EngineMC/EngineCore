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

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.impl.setup.EarlySetup;
import dev.engine.core.mod.ModFileInfo;
import dev.engine.core.mod.ModMetadata;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * A class containing a list of all loaded mods.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public final class LoadingModList {
    private final Map<String, ModMetadata> indexed;
    private final Collection<ModFileInfo> files;

    private static LoadingModList instance;

    /**
     * {@return the loading mod list}
     */
    public synchronized static @NotNull LoadingModList get() {
        if (instance == null)
            EarlySetup.get().createLoadingModList();
        return Objects.requireNonNull(instance);
    }

    /**
     * Creates a new loading mod list.
     *
     * @param files   the mod files
     * @param indexed the map of mod id to metadata
     */
    @ApiStatus.Internal
    public LoadingModList(@NotNull Collection<ModFileInfo> files, @NotNull Map<String, ModMetadata> indexed) {
        EarlySetup.assertCore(1);

        this.files = files;
        this.indexed = indexed;

        if (instance == null)
            instance = this;
        else throw new IllegalStateException();
    }

    /**
     * Returns a list of all available mod files.
     *
     * @return the mod files
     */
    public Collection<ModFileInfo> getModFiles() {
        return this.files;
    }

    /**
     * Returns the current mod list.
     *
     * @return the mod list
     */
    public Collection<ModMetadata> getMods() {
        return this.indexed.values();
    }

    /**
     * Gets the mod with the provided id.
     *
     * @param id the mod id
     * @return an optional containing the mod,
     *         or an empty optional is no mod exists with that id
     */
    public Optional<ModMetadata> getMod(@NotNull String id) {
        return Optional.ofNullable(indexed.get(id));
    }

    /**
     * Gets the mod with the provided id.
     *
     * @param id the mod id
     * @return the mod
     * @throws IllegalStateException if no mod exists with that id
     */
    public @NotNull ModMetadata getModOrThrow(@NotNull String id) {
        ModMetadata container = indexed.get(id);
        if (container != null)
            return container;
        throw new IllegalStateException("Failed to find mod with id: " + id);
    }
}
