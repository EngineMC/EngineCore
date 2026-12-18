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

import net.fabricmc.api.EnvType;
import net.minecraft.client.server.IntegratedServer;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * An enum representing a distribution of Minecraft. There are two main distributions, and although
 * significant portions of the code is common between them, there are some specific pieces that are only present
 * in one or the other.
 * <ul>
 *     <li>{@link #CLIENT} is the <em>client</em> distribution, it contains
 *     the game client, and has code to render a viewport into a game world.</li>
 *     <li>{@link #SERVER} is the <em>dedicated server</em> distribution,
 *     it contains a server, which can simulate the world and communicates via network,
 *     allowing players from across the world to play together in real-time.</li>
 * </ul>
 *
 * @see LoadEnvironment
 */
@ApiStatus.AvailableSince("1.0.0")
public enum Dist {
    /**
     * The client distribution. This is the game client players can purchase and play.
     * It contains the graphics and other rendering to present a viewport into the game world.
     * It has a lot of common code that is also present in the {@link #SERVER} distribution, as the client
     * has its own {@linkplain IntegratedServer integrated server} used in singleplayer worlds.
     */
    CLIENT,
    /**
     * The dedicated server distribution. This is the server only distribution available for
     * download. It simulates the world, and can be communicated with via a network.
     * It contains no visual elements of the game whatsoever, with it
     * just having a console for entering commands.
     */
    SERVER;

    /**
     * {@return if this is the dedicated server distribution}
     */
    public boolean isServer() {
        return this == SERVER;
    }

    /**
     * {@return if this is the client distribution}
     */
    public boolean isClient() {
        return this == CLIENT;
    }

    /**
     * Converts the platform-specific environment enum to the cross-platform environment enum.
     *
     * @param type the platform-specific environment enum
     * @return the cross-platform environment enum
     */
    public static @NotNull Dist fromPlatform(@NotNull EnvType type) {
        Objects.requireNonNull(type);

        return type == EnvType.CLIENT ? CLIENT : SERVER;
    }

    /**
     * Converts this enum to the platform-specific environment enum.
     *
     * @return the platform-specific environment enum
     */
    public @NotNull EnvType toPlatform() {
        return isClient() ? EnvType.CLIENT : EnvType.SERVER;
    }
}
