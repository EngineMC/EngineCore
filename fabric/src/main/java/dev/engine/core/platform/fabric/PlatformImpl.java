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
package dev.engine.core.platform.fabric;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.impl.FabricLoaderImpl;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.platform.Dist;
import dev.engine.core.platform.ModLoader;

import java.nio.file.Path;

/**
 * A class containing static methods
 * for core platform features.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public class PlatformImpl {
    private PlatformImpl() {}

    /**
     * Checks if Minecraft is currently running in a development environment.
     * <p>
     * This can be used to add enable additional logging or checks.
     *
     * @return whether Minecraft is currently running in a development environment
     */
    public static boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    /**
     * Returns the current distribution of Minecraft.
     * <p>
     * This can be either the {@linkplain Dist#CLIENT client} or {@linkplain Dist#SERVER server} distribution.
     *
     * @return the current distribution of Minecraft
     */
    public static @NotNull Dist getDist() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT
                ? Dist.CLIENT : Dist.SERVER;
    }

    /**
     * {@return the underlying mod loader}
     */
    public static @NotNull ModLoader getUnderlyingModLoader() {
        return ModLoader.FABRIC;
    }

    /**
     * Returns the path to the root directory that the game is running in.
     *
     * @return the path
     */
    public static @NotNull Path getGameDirectory() {
        return FabricLoader.getInstance().getGameDir();
    }

    /**
     * Returns the path to the {@code mods} directory.
     *
     * @return the path
     */
    public static @NotNull Path getModsDirectory() {
        return FabricLoaderImpl.INSTANCE.getModsDirectory().toPath();
    }

    /**
     * Returns the path to the {@code config} directory.
     *
     * @return the path
     */
    public static @NotNull Path getConfigDirectory() {
        return FabricLoader.getInstance().getConfigDir();
    }
}
