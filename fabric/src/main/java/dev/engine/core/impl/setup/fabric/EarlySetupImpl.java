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
package dev.engine.core.impl.setup.fabric;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import net.fabricmc.loader.impl.FabricLoaderImpl;
import net.fabricmc.loader.impl.ModContainerImpl;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.impl.setup.EarlySetup;
import dev.engine.core.mod.ModFileInfo;
import dev.engine.core.mod.ModMetadata;
import dev.engine.core.setup.LoadingModList;
import dev.engine.core.util.issue.IssueReporter;

/**
 * The early setup implementation for Fabric.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public final class EarlySetupImpl extends EarlySetup {
    private static final EarlySetupImpl INSTANCE = new EarlySetupImpl();

    /**
     * Gets the current setup instance.
     *
     * @return the instance
     */
    public static @NotNull EarlySetup get() {
        return INSTANCE;
    }

    private EarlySetupImpl() {}

    @Override
    public @NotNull IssueReporter reporter() {
        return IssueToStatusTree.reporter();
    }

    @Override
    public void createLoadingModList() {
        ImmutableMap.Builder<String, ModMetadata> indexed = ImmutableMap.builder();
        ImmutableList.Builder<ModFileInfo> files = ImmutableList.builder();

        for (ModContainerImpl mod : FabricLoaderImpl.INSTANCE.getModsInternal()) {
            FabricModFileInfo file = new FabricModFileInfo(mod);
            ModMetadata metadata = file.getMods().getFirst();

            files.add(file);
            indexed.put(metadata.getModId(), metadata);
        }
        new LoadingModList(files.build(), indexed.buildOrThrow());
    }
}
