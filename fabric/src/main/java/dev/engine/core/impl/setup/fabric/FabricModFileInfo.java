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
import net.fabricmc.loader.impl.ModContainerImpl;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.impl.mod.BaseModFileInfo;
import dev.engine.core.impl.setup.SetupHooks;
import dev.engine.core.mod.ModFileInfo;
import dev.engine.core.mod.ModMetadata;
import dev.engine.core.setup.LoadingModList;

import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

final class FabricModFileInfo extends BaseModFileInfo {
    private final ModContainerImpl fabric;

    /**
     * Creates a new mod file info for the given mod.
     *
     * @param container the mod container
     */
    public FabricModFileInfo(@NotNull ModContainerImpl container) {
        super(info -> Collections.singletonList(new FabricModMetadata(container.getMetadata(), info)));
        this.fabric = container;
    }

    @Override
    public @NotNull List<Path> getRootFilePaths() {
        ModFileInfo source = SetupHooks.getSource(this);

        if (source == null)
            return fabric.getRootPaths();

        ImmutableList.Builder<Path> builder = ImmutableList.builder();
        builder.addAll(fabric.getRootPaths());
        builder.addAll(source.getRootFilePaths());
        return builder.build();
    }

    @Override
    public @NotNull Path getFilePath() {
        return fabric.getCodeSourcePaths().getFirst();
    }

    @Override
    public @NotNull Optional<Path> findResource(@NotNull String @NotNull ... path) {
        ModFileInfo source = SetupHooks.getSource(this);
        Optional<Path> resource = fabric.findPath(String.join("/", path));

        return resource.isPresent() || source == null
                ? resource
                : source.findResource(path);
    }

    @Override
    public String toString() {
        Optional<ModFileInfo> opt = fabric.getContainingMod().flatMap(mod ->
                LoadingModList.get().getMod(mod.getMetadata().getId())).map(ModMetadata::getFileInfo);
        String codePath = getFilePath().toString();
        return opt.map(file -> "Nested Mod File " + codePath + " in " + file)
                .orElseGet(() -> "Mod File: " + codePath);
    }
}
