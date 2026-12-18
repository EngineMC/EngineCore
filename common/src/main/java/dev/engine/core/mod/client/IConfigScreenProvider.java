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
package dev.engine.core.mod.client;

import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.engine.core.mod.IModExtension;
import dev.engine.core.mod.ModContainer;

import java.util.function.Supplier;

/**
 * Register an instance to {@link ModContainer#addExtension(Class, Supplier)}
 * to supply a config screen for your mod.
 * <p>
 * The config screen will be accessible from the mod list menu.
 * </p>
 * This uses <a href="https://modrinth.com/mod/modmenu">Mod Menu</a> on fabric-based mod-loaders.
 *
 * @see IModExtension
 */
@FunctionalInterface
@ApiStatus.AvailableSince("1.0.0")
public interface IConfigScreenProvider extends IModExtension {
    /**
     * Creates a new config screen.
     *
     * @param container the mod container that the config screen is for
     * @param parent    the parent screen, for use with a back button
     * @return the config screen
     */
    @Nullable Screen createScreen(@NotNull ModContainer container, @NotNull Screen parent);
}
