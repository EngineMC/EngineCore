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
import dev.engine.core.mod.ModContainer;
import dev.engine.core.mod.ModFile;
import dev.engine.core.mod.ModFileInfo;
import dev.engine.core.mod.ModFileScanData;

import java.util.List;

/**
 * The {@link ModFile} implementation.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public final class ModFileImpl implements ModFile {
    private final @NotNull @Unmodifiable List<ModContainer> mods;
    private final @NotNull ModFileScanData scanData;
    private final @NotNull ModFileInfo info;

    /**
     * Creates a new mod file.
     *
     * @param mods     the contained mods
     * @param scanData the scan data
     * @param info     the mod file info
     */
    public ModFileImpl(@NotNull @Unmodifiable List<ModContainer> mods, @NotNull ModFileScanData scanData, @NotNull ModFileInfo info) {
        EarlySetup.assertCore(1);

        this.mods = mods;
        this.scanData = scanData;
        this.info = info;

        if (info instanceof BaseModFileInfo base)
            base.setFile(this);
    }

    @Override
    public @NotNull @Unmodifiable List<ModContainer> getMods() {
        return mods;
    }

    @Override
    public @NotNull ModFileScanData getScanData() {
        return scanData;
    }

    @Override
    public @NotNull ModFileInfo getFileInfo() {
        return info;
    }
}
