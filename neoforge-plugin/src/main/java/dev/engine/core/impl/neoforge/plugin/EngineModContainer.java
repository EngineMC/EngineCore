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
package dev.engine.core.impl.neoforge.plugin;

import net.neoforged.bus.EventBusErrorMessage;
import net.neoforged.bus.api.BusBuilder;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforgespi.language.IModInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;

/**
 * Engine's implementation of NeoForge's mod container class.
 *
 * @author SCsupercraft
 */
@SuppressWarnings("UnstableApiUsage")
public final class EngineModContainer extends ModContainer {
    private static final Logger LOGGER = LogManager.getLogger();
    private final @NotNull IEventBus bus = BusBuilder.builder()
            .setExceptionHandler(this::onEventFailed)
            .markerType(IModBusEvent.class)
            .allowPerPhasePost()
            .build();
    private final Runnable entrypointRunner;

    EngineModContainer(IModInfo info, Runnable entrypointRunner) {
        super(info);
        this.entrypointRunner = entrypointRunner;
    }

    @Override
    public @NotNull IEventBus getEventBus() {
        return bus;
    }

    private void onEventFailed(IEventBus iEventBus, Event event, EventListener[] iEventListeners, int i, Throwable throwable) {
        LOGGER.error(new EventBusErrorMessage(event, i, iEventListeners, throwable));
    }

    @Override
    protected void constructMod() {
        entrypointRunner.run();
    }
}
