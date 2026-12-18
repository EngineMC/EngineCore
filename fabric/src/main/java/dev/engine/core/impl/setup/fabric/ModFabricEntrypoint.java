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

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.impl.ModContainerImpl;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.setup.Entrypoint;
import dev.engine.core.setup.fabric.CustomFabricEntrypoint;
import dev.engine.core.util.reflect.Types;

final class ModFabricEntrypoint extends CustomFabricEntrypoint implements ModInitializer, ClientModInitializer, DedicatedServerModInitializer {
    private final Entrypoint entrypoint;

    public ModFabricEntrypoint(Entrypoint entrypoint) {
        super(entrypoint.owningMod().getMetadata().getModId(), entrypoint.definition());
        this.entrypoint = entrypoint;
    }

    @Override
    protected <T> T create(@NotNull ModContainerImpl mod, @NotNull String definition, @NotNull Class<T> type) throws Exception {
        return Types.cast(this);
    }

    @Override
    public void onInitializeClient() {
        onInitialize();
    }

    @Override
    public void onInitializeServer() {
        onInitialize();
    }

    @Override
    public void onInitialize() {
        try {
            entrypoint.runnable().run();
        } catch (Throwable t) {
            if (t instanceof RuntimeException e)
                throw e;
            else throw new RuntimeException("Failed to initialize mod", t);
        }
    }
}
