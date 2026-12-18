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
package dev.engine.core.impl.neoforge;

import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.engine.core.impl.setup.CommonSetup;
import dev.engine.core.mod.ModContainer;
import dev.engine.core.mod.client.IConfigScreenProvider;

import java.util.Set;
import java.util.function.Supplier;

@EventBusSubscriber(value = { Dist.CLIENT })
@OnlyIn(Dist.CLIENT)
class ClientEventListener {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        Set<String> engineMods = CommonSetup.get().getJsonMap().keySet();
        dev.engine.core.mod.ModList modList = dev.engine.core.mod.ModList.get();

        for (net.neoforged.fml.ModContainer mod : ModList.get().getSortedMods()) {
            if (!engineMods.contains(mod.getModId())) continue;

            ModContainer container = modList.getModOrThrow(mod.getModId());
            mod.registerExtensionPoint(IConfigScreenFactory.class, (Supplier<IConfigScreenFactory>) () -> getConfigScreenFactory(container));
        }
    }

    private static IConfigScreenFactory getConfigScreenFactory(ModContainer container) {
        IConfigScreenProvider provider = container.getExtension(IConfigScreenProvider.class).orElse(null);
        return provider != null ? new ConfigScreenFactory(provider) : null;
    }

    private record ConfigScreenFactory(IConfigScreenProvider provider) implements IConfigScreenFactory {
        @SuppressWarnings("NullableProblems")
        @Override
        public @Nullable Screen createScreen(net.neoforged.fml.@NotNull ModContainer modContainer, @NotNull Screen arg) {
            ModContainer container = dev.engine.core.mod.ModList.get().getModOrThrow(modContainer.getModId());
            return provider.createScreen(container, arg);
        }
    }
}
