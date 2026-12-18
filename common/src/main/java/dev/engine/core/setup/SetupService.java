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
package dev.engine.core.setup;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.util.issue.IssueReporter;

import java.util.Collections;
import java.util.List;

/**
 * A setup service can hook into EngineCore's setup lifecycle.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public interface SetupService {
    /**
     * Called just before mod loading starts.
     *
     * @param reporter the issue reporter
     */
    default void beforeModLoading(@NotNull IssueReporter reporter) {

    }

    /**
     * Called after all mods are initialized
     * but before setup events are fired.
     *
     * @param reporter the issue reporter
     */
    default void afterModsInitialized(@NotNull IssueReporter reporter) {

    }

    /**
     * Called after mod loading is complete.
     *
     * @param reporter the issue reporter
     */
    default void afterModLoading(@NotNull IssueReporter reporter) {

    }

    /**
     * {@return a list of language providers for this service}
     */
    default @NotNull List<ModLanguageProvider> getLanguages() {
        return Collections.emptyList();
    }

    /**
     * {@return the priority of this service} Higher values indicate that the
     * service should be processed earlier.
     * <p>
     * The default priority is {@code 1}.
     */
    default int priority() {
        return 1;
    }
}
