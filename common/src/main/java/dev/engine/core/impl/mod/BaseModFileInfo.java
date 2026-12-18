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

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import dev.engine.core.impl.setup.EarlySetup;
import dev.engine.core.mod.ModFile;
import dev.engine.core.mod.ModFileInfo;
import dev.engine.core.mod.ModMetadata;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * The base {@link ModFileInfo} implementation.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public abstract class BaseModFileInfo implements ModFileInfo {
    private final List<ModMetadata> mods;
    private ModFile file;

    /**
     * Creates a new mod file info.
     *
     * @param mods the contained mods
     */
    protected BaseModFileInfo(@NotNull Function<ModFileInfo, List<ModMetadata>> mods) {
        this.mods = mods.apply(this);
    }

    @Override
    public final @NotNull @Unmodifiable List<ModMetadata> getMods() {
        return mods;
    }

    @Override
    public final @NotNull ModFile getFile() {
        return Objects.requireNonNull(file);
    }

    /**
     * Sets the mod file once it's available.
     *
     * @param file the mod file
     */
    public final void setFile(@NotNull ModFile file) {
        EarlySetup.assertCore(1);
        this.file = file;
    }
}
