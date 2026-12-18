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
package dev.engine.core.event.lifecycle;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.event.ModEvent;
import dev.engine.core.mod.ModContainer;
import dev.engine.core.platform.Dist;

/**
 * The abstract mod setup event.
 * <p>
 * Contains three types of setup events, each running
 * based on the distribution of Minecraft that is being used.
 * <p>
 * An example of how this could be used, is with config libraries,
 * which might of not loaded any config files up until this point.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public sealed abstract class ModSetupEvent extends ModEvent {
    /**
     * Creates a new event.
     *
     * @param container the mod container
     */
    @ApiStatus.Internal
    public ModSetupEvent(@NotNull ModContainer container) {
        super(container);
    }

    /**
     * The common setup event, this gets fired on all distributions of Minecraft.
     *
     * @author SCsupercraft
     */
    @ApiStatus.AvailableSince("1.0.0")
    public static final class Common extends ModSetupEvent {
        /**
         * Creates a new event.
         *
         * @param container the mod container
         */
        @ApiStatus.Internal
        public Common(@NotNull ModContainer container) {
            super(container);
        }
    }

    /**
     * The client setup event, this gets fired on the {@linkplain Dist#CLIENT client distribution} of Minecraft.
     *
     * @author SCsupercraft
     */
    @ApiStatus.AvailableSince("1.0.0")
    public static final class Client extends ModSetupEvent {
        /**
         * Creates a new event.
         *
         * @param container the mod container
         */
        @ApiStatus.Internal
        public Client(@NotNull ModContainer container) {
            super(container);
        }
    }

    /**
     * The server setup event, this gets fired on the {@linkplain Dist#SERVER server distribution} of Minecraft.
     *
     * @author SCsupercraft
     */
    @ApiStatus.AvailableSince("1.0.0")
    public static final class Server extends ModSetupEvent {
        /**
         * Creates a new event.
         *
         * @param container the mod container
         */
        @ApiStatus.Internal
        public Server(@NotNull ModContainer container) {
            super(container);
        }
    }
}
