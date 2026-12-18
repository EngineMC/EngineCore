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

import net.fabricmc.api.ModInitializer;
import org.jetbrains.annotations.ApiStatus;

/**
 * The entrypoint for running pre-mod-loading tasks.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public final class PreModLoading implements ModInitializer {
    /**
     * Creates the entrypoint.
     */
    public PreModLoading() {}

    @Override
    public void onInitialize() {
        CommonSetupImpl.preModLoading();
    }
}
