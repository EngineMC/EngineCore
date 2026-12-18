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

import dev.engine.core.platform.LoadEnvironment;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * This annotation is used for automatically registering event listeners for a mod.
 * <pre>{@code
 * import dev.engine.bus.api.SubscribeEvent;
 * import dev.engine.core.mod.ModContainer;
 *
 * @ModEventListener
 * public class ExampleEventListener {
 *     @SubscribeEvent
 *     public static void onModLoadingComplete(ModLoadingCompleteEvent event) {
 *         // This event listener will be automatically
 *         // registered to the mod event bus!
 *     }
 *
 *     @SubscribeEvent
 *     public static void onServerStarting(ServerLifecycleEvent.Starting event) {
 *         // This will be registered to the game bus!
 *     }
 * }
 *}</pre>
 *
 * @see dev.engine.eml Engine Mod Loader (EML)
 * @see ModEntrypoint
 * @author SCsupercraft
 */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.TYPE)
@ApiStatus.AvailableSince("1.0.0")
public @interface ModEventListener {
    /**
     * The runtime distributions in which this mod event listener should be registered to the event system.
     * <p>
     * Mod entrypoints may restrict themselves to client, dedicated server, or both distributions.
     * <p>
     * EML will skip this entrypoint if the current distribution
     * doesn't match the load environment.
     *
     * @return the supported distributions
     */
    LoadEnvironment env() default LoadEnvironment.BOTH;

    /**
     * The identifiers of the mods that need to be
     * installed for this event listener to be loaded.
     * <p>
     * You can set version requirements like so: {@code <mod_id>:<version_range>}
     * <br>
     * Example: {@code ftbquests:[2101.1.29,)}
     *
     * @return the required mods
     */
    String[] dependencies() default {};

    /**
     * The priority of this entrypoint.
     * <p>
     * Higher priority entrypoints run first.
     *
     * @return the priority
     */
    int priority() default 0;
}
