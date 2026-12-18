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

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * A class containing the keys for system properties.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public class SystemProperties {
    private SystemProperties() {}

    /**
     * The mod discovery timeout in seconds.
     * <p>
     * Set to zero or less to disable.
     */
    public static final @NotNull String DISCOVERY_TIMEOUT = "engine.discoveryTimeout";

    /**
     * The mod currently in development.
     */
    public static final @NotNull String DEV_MOD = "engine.development.mod";

    /**
     * The path to the {@linkplain #DEV_MOD current mod's}
     * mod-loader specific code source.
     * <p>
     * This is used because the root paths of the mod-loader
     * specific project only include the {@code resources/}
     * directory, but not the Java code.
     * </p>
     * This would make the mod scanner unable to scan
     * the project in development environments.
     */
    public static final @NotNull String DEV_CODE_SOURCE = "engine.development.mod_code_source";
}
