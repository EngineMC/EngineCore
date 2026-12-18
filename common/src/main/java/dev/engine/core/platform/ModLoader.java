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
package dev.engine.core.platform;

import org.jetbrains.annotations.ApiStatus;

/**
 * An enum representing a mod loader that can be used
 * to launch a modded Minecraft instance.
 */
@ApiStatus.AvailableSince("1.0.0")
public enum ModLoader {
    /**
     * The <a href="https://files.minecraftforge.net/net/minecraftforge/forge/">Forge</a> mod loader.
     * <p>
     * Discouraged, use NeoForge instead for Minecraft 1.21+.
     * <p>
     * Not yet supported.
     */
    FORGE,
    /**
     * The <a href="https://neoforged.net/">NeoForge</a> mod loader.
     */
    NEO_FORGE,
    /**
     * The <a href="https://fabricmc.net/">Fabric</a> mod loader.
     */
    FABRIC,
    /**
     * The <a href="https://quiltmc.org/en/">Quilt</a> mod loader.
     * <p>
     * Not yet supported.
     */
    QUILT;

    /**
     * Is this mod loader {@linkplain #FORGE Forge}?
     *
     * @return whether this is this Forge
     */
    public boolean isForge() {
        return this == FORGE;
    }

    /**
     * Is this mod loader {@linkplain #NEO_FORGE NeoForge}?
     *
     * @return whether this is this NeoForge
     */
    public boolean isNeoForge() {
        return this == NEO_FORGE;
    }

    /**
     * Is this mod loader based on {@linkplain #FORGE Forge}?
     *
     * @return whether this is based on Forge
     */
    public boolean isForgeLike() {
        return isForge() || isNeoForge();
    }

    /**
     * Is this mod loader {@linkplain #FABRIC Fabric}?
     *
     * @return whether this is this Fabric
     */
    public boolean isFabric() {
        return this == FABRIC;
    }

    /**
     * Is this mod loader {@linkplain #QUILT Quilt}?
     *
     * @return whether this is this Quilt
     */
    public boolean isQuilt() {
        return this == QUILT;
    }

    /**
     * Is this mod loader based on {@linkplain #FABRIC Fabric}?
     *
     * @return whether this is based on Fabric
     */
    public boolean isFabricLike() {
        return isFabric() || isQuilt();
    }
}
