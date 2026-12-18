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
package dev.engine.core.impl.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.engine.core.mod.ModContainer;
import dev.engine.core.mod.ModList;
import dev.engine.core.mod.client.IConfigScreenProvider;

import java.util.HashMap;
import java.util.Map;

/**
 * The entrypoint for <a href="https://modrinth.com/mod/modmenu">Mod Menu</a>.
 * <p>
 * This makes the {@link IConfigScreenProvider} extension work on Fabric.
 *
 * @author SCsupercraft
 */
@Environment(EnvType.CLIENT)
@ApiStatus.Internal
public class ModMenuSetup implements ModMenuApi {
    /**
     * Creates the entrypoint.
     */
    public ModMenuSetup() {}

    @Override
    public @Nullable ConfigScreenFactory<?> getModConfigScreenFactory() {
        return null;
    }

    @Override
    public @NotNull Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
        Map<String, ConfigScreenFactory<?>> map = new HashMap<>();
        for (ModContainer mod : ModList.get().getMods()) {
            mod.getExtension(IConfigScreenProvider.class).ifPresent(provider ->
                    map.put(
                            mod.getMetadata().getModId(),
                            screen -> provider.createScreen(mod, screen)
                    ));
        }
        return map;
    }
}
