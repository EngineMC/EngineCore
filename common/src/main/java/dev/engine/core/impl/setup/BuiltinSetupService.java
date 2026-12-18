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

import dev.engine.core.event.ModEvents;
import dev.engine.core.event.lifecycle.ModLoadingCompleteEvent;
import dev.engine.core.event.lifecycle.ModSetupEvent;
import dev.engine.core.platform.Platform;
import dev.engine.core.setup.SetupService;
import dev.engine.core.util.issue.IssueReporter;

/**
 * The builtin setup service.
 * <p>
 * Fires the {@linkplain ModLoadingCompleteEvent mod loading complete}
 * and {@linkplain ModSetupEvent mod setup} events.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public class BuiltinSetupService implements SetupService {
    /**
     * Creates the setup service.
     */
    public BuiltinSetupService() {}

    @Override
    public void afterModsInitialized(@NotNull IssueReporter reporter) {
        ModEvents.postGenerator(ModSetupEvent.Common::new, reporter);
        ModEvents.postGenerator(
                Platform.getDist().isClient()
                        ? ModSetupEvent.Client::new
                        : ModSetupEvent.Server::new,
                reporter
        );
    }

    @Override
    public void afterModLoading(@NotNull IssueReporter reporter) {
        ModEvents.postGenerator(ModLoadingCompleteEvent::new, reporter);
    }

    @Override
    public int priority() {
        return -1;
    }
}
