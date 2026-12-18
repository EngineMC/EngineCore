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
package dev.engine.eml.impl;

import org.jetbrains.annotations.Nullable;

import dev.engine.bus.api.IEventBus;
import dev.engine.core.event.IGameBusEvent;
import dev.engine.core.event.IModBusEvent;
import dev.engine.core.mod.ModContainer;
import dev.engine.core.mod.ModFile;
import dev.engine.core.platform.Dist;
import dev.engine.core.platform.ModLoader;
import dev.engine.core.platform.Platform;
import dev.engine.core.util.reflect.instantiator.Instantiator;
import dev.engine.eml.EmlService;

/**
 * The builtin EML service.
 *
 * @see EmlService
 * @author SCsupercraft
 */
final class BuiltinEmlService implements EmlService {
    @Override
    public void createInstantiator(Instantiator.Builder builder, ModFile file, ModContainer container) {
        builder
                .set(Dist.class, Platform.getDist())
                    .set(ModLoader.class, Platform.getUnderlyingModLoader())
                .set(ModContainer.class, container);

        IEventBus bus = container.getEventBus();
        if (bus != null) builder.set(IEventBus.class, bus);
    }

    @Override
    public @Nullable IEventBus findEventBus(Class<?> eventClass, ModContainer container) {
        if (IModBusEvent.class.isAssignableFrom(eventClass))
            return container.getEventBus();
        if (IGameBusEvent.class.isAssignableFrom(eventClass))
            return Platform.GAME_BUS;

        return null;
    }
}
