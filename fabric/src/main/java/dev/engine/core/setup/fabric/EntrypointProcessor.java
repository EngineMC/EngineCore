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
package dev.engine.core.setup.fabric;

import org.jetbrains.annotations.ApiStatus;

import dev.engine.core.impl.setup.fabric.CommonSetupImpl;

import java.util.List;

/**
 * A service for providing and modifying entrypoints.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public interface EntrypointProcessor {
    /**
     * {@return the targets of this processor}
     */
    List<String> targets();

    /**
     * Called before entrypoints are processed.
     *
     * @throws Exception if something went wrong
     */
    default void preProcess() throws Exception {

    }

    /**
     * Processes the entrypoint list for a specific entrypoint.
     *
     * @param entrypoint the entrypoint
     * @param list       the entries for that entrypoint
     * @return the new entrypoint list
     * @throws Exception if something went wrong
     */
    List<FabricEntrypoint> process(String entrypoint, List<FabricEntrypoint> list) throws Exception;

    /**
     * Called after entrypoints are processed.
     *
     * @throws Exception if something went wrong
     */
    default void postProcess() throws Exception {

    }

    /**
     * Creates a new entrypoint using the default language provider.
     *
     * @param definition      the name of the class
     * @param modId           the id of the mod that the entrypoint is for
     * @return a new entrypoint
     * @throws Exception if the entrypoint couldn't be created
     * @see #createEntrypoint(String, String, String) for use with language adapters
     */
    default FabricEntrypoint createEntrypoint(String definition, String modId) throws Exception {
        return createEntrypoint(definition, modId, "default");
    }

    /**
     * Creates a new entrypoint.
     *
     * @param definition      the name of the class
     * @param modId           the id of the mod that the entrypoint is for
     * @param languageAdapter the id of the language adapter to use
     * @return a new entrypoint
     * @throws Exception if the entrypoint couldn't be created
     * @see #createEntrypoint(String, String) for using the default language adapter
     */
    default FabricEntrypoint createEntrypoint(String definition, String modId, String languageAdapter) throws Exception {
        return CommonSetupImpl.<CommonSetupImpl>get().createEntrypoint(definition, modId, languageAdapter);
    }
}
