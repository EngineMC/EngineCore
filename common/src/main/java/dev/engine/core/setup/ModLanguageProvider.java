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

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

import dev.engine.core.mod.ModContainer;
import dev.engine.core.mod.ModFileScanData;
import dev.engine.core.util.issue.IssueReporter;

import java.util.List;

/**
 * A mod language provider is the most important part
 * of the mod loading system, as it is responsible
 * for discovering the entrypoints for a mod.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public interface ModLanguageProvider {
    /**
     * {@return the name of this language provider}
     */
    ResourceLocation getName();

    /**
     * {@return the version of this language provider}
     */
    String getVersion();

    /**
     * Discovers the entrypoints for a mod.
     *
     * @param container the container of the mod
     * @param scanData  the mod file scan data
     * @param reporter  the issue reporter for the mod
     * @return a list of entrypoints for the mod
     * @throws Throwable if discovery failed
     */
    List<Entrypoint> findEntrypoints(ModContainer container, ModFileScanData scanData, IssueReporter reporter) throws Throwable;
}
