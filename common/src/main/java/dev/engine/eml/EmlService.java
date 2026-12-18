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
package dev.engine.eml;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import dev.engine.bus.api.IEventBus;
import dev.engine.core.mod.ModContainer;
import dev.engine.core.mod.ModFile;
import dev.engine.core.util.reflect.instantiator.Instantiator;

/**
 * A service for adding additional capabilities to EML.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0")
public interface EmlService {
    /**
     * Called when EML creates an instantiator to instantiate a mod's entrypoint.
     *
     * @param builder   the builder
     * @param file      the mod file
     * @param container the mod container
     */
    default void createInstantiator(Instantiator.Builder builder, ModFile file, ModContainer container) {

    }

    /**
     * Called when EML tries to find the event bus
     * to register an event listener to when
     * using {@link ModEventListener @ModEventListener}.
     *
     * @param eventClass the class representing the event
     * @param container  the mod that the event listener is from
     * @return the event bus to register the listener to,
     *         or null if the event bus couldn't be determined
     */
    default @Nullable IEventBus findEventBus(Class<?> eventClass, ModContainer container) {
        return null;
    }
}
