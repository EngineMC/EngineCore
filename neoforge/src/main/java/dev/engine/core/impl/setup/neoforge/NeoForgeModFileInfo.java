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
package dev.engine.core.impl.setup.neoforge;

import com.google.common.collect.ImmutableList;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.impl.mod.BaseModFileInfo;
import dev.engine.core.impl.setup.SetupHooks;
import dev.engine.core.mod.ModMetadata;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * The NeoForge {@link dev.engine.core.mod.ModFileInfo} implementation.
 *
 * @author SCsupercraft
 */
@SuppressWarnings("UnstableApiUsage")
@ApiStatus.Internal
public final class NeoForgeModFileInfo extends BaseModFileInfo {
    private final ModFileInfo modFileInfo;

    /**
     * Creates a new mod file info.
     *
     * @param fileInfo the mod file info
     */
    NeoForgeModFileInfo(@NotNull ModFileInfo fileInfo) {
        super(info -> createMods(info, fileInfo));
        this.modFileInfo = fileInfo;
    }

    /**
     * {@return the original mod file info}
     */
    public @NotNull ModFileInfo getNeoForge() {
        return modFileInfo;
    }

    @Override
    public @NotNull List<Path> getRootFilePaths() {
        dev.engine.core.mod.ModFileInfo source = SetupHooks.getSource(this);
        Path path = modFileInfo.getFile().getSecureJar().getRootPath();

        if (source == null)
            return List.of(path);

        ImmutableList.Builder<Path> builder = ImmutableList.builder();
        builder.add(path);
        builder.addAll(source.getRootFilePaths());
        return builder.build();
    }

    @Override
    public @NotNull Path getFilePath() {
        return modFileInfo.getFile().getFilePath();
    }

    @Override
    public @NotNull Optional<Path> findResource(@NotNull String @NotNull ... path) {
        dev.engine.core.mod.ModFileInfo source = SetupHooks.getSource(this);
        Optional<Path> resource = Optional.of(modFileInfo.getFile().findResource(path)).filter(Files::exists);

        return resource.isPresent() || source == null
                ? resource
                : source.findResource(path);
    }

    private static List<ModMetadata> createMods(dev.engine.core.mod.ModFileInfo info, ModFileInfo fileInfo) {
        ImmutableList.Builder<ModMetadata> mods = ImmutableList.builder();
        for (IModInfo mod : fileInfo.getMods()) {
            mods.add(new NeoForgeModMetadata(mod, info));
        }
        return mods.build();
    }
}
