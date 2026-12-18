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
package dev.engine.core.impl.setup;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.engine.core.mod.ModFileInfo;
import dev.engine.core.mod.ModMetadata;
import dev.engine.core.platform.Platform;
import dev.engine.core.setup.LoadingModList;

import java.util.List;

/**
 * A helper class for to avoid accessing methods from
 * the {@link CommonSetup} class when it's too early
 * in the setup lifecycle.
 *
 * @author SCsupercraft
 */
public class SetupHooks {
    static boolean initialized = false;

    /**
     * Checks if common setup has been initialized.
     *
     * @return {@code true} if initialized,
     *         {@code false} otherwise
     */
    public static boolean isInitialized() {
        return initialized;
    }

    /**
     * Attempts to find the source mod for the given id.
     *
     * @param modId the mod id
     * @return the source mod id
     */
    public static @Nullable String getSourceId(@NotNull String modId) {
        // Only for developing mods with Architectury Loom.
        if (!Platform.isDevelopmentEnvironment()) return null;

        if (isInitialized()) {
            return CommonSetup.get().getMergeMap().get(modId);
        }

        return null;
    }

    /**
     * Attempts to find the source mod for the given id.
     *
     * @param modId the mod id
     * @return the source mod
     */
    public static @Nullable ModMetadata getSource(@NotNull String modId) {
        String source = getSourceId(modId);
        return source != null
                ? LoadingModList.get().getModOrThrow(source)
                : null;
    }

    /**
     * Attempts to find the source mod file for the given mod file.
     *
     * @param fileInfo the mod file info
     * @return the source mod file info
     */
    public static @Nullable ModFileInfo getSource(@NotNull ModFileInfo fileInfo) {
        List<ModMetadata> mods = fileInfo.getMods();
        if (mods.size() != 1) return null;

        ModMetadata source = getSource(mods.getFirst().getModId());
        return source != null ? source.getFileInfo() : null;
    }

    private SetupHooks() {}
}
