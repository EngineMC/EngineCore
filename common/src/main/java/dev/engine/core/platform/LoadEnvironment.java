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
 * An enum representing which distributions of Minecraft something can be loaded in.
 *
 * @see Dist
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public enum LoadEnvironment {
    /**
     * Supports both the {@linkplain Dist#CLIENT client}
     * and {@linkplain Dist#SERVER server} distribution.
     */
    BOTH,
    /**
     * Supports only the {@linkplain Dist#CLIENT client} distribution.
     */
    CLIENT_ONLY,
    /**
     * Supports only the {@linkplain Dist#SERVER server} distribution.
     */
    SERVER_ONLY;

    /**
     * Checks if this load environment supports
     * the given {@linkplain Dist distribution}.
     *
     * @param dist the distribution
     * @return whether the given distribution is supported
     */
    public boolean supports(Dist dist) {
        return switch (this) {
            case BOTH -> true;
            case CLIENT_ONLY -> dist.isClient();
            case SERVER_ONLY -> dist.isServer();
        };
    }
}
