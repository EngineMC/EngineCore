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
package dev.engine.core.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import dev.engine.bus.api.BusBuilder;
import dev.engine.bus.api.IEventBus;
import dev.engine.core.event.IGameBusEvent;
import dev.engine.core.impl.setup.EarlySetup;

import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The platform allows accessing information on the current environment,
 * such as the {@linkplain Dist distribution} of Minecraft or the
 * {@linkplain #getUnderlyingModLoader() underlying mod loader}.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public class Platform {
    private Platform() {}

    /**
     * The game event bus.
     * <p>
     * Note: this bus is only started after mod loading has finished
     *
     * @see IGameBusEvent
     */
    public static final IEventBus GAME_BUS = BusBuilder.builder()
            .markerType(IGameBusEvent.class)
            .startShutdown(EarlySetup::validateBusStartup)
            .build();

    /**
     * Checks if Minecraft is currently running in a development environment.
     * <p>
     * This can be used to add enable additional logging or checks.
     *
     * @return whether Minecraft is currently running in a development environment
     */
    @ExpectPlatform
    @Contract(pure = true)
    public static boolean isDevelopmentEnvironment() {
        throw new AssertionError();
    }

    /**
     * Returns the current distribution of Minecraft.
     * <p>
     * This can be either the {@linkplain Dist#CLIENT client} or {@linkplain Dist#SERVER server} distribution.
     *
     * @return the current distribution of Minecraft
     */
    @ExpectPlatform
    @Contract(pure = true)
    public static @NotNull Dist getDist() {
        throw new AssertionError();
    }

    /**
     * Runs the provided operation for the current distribution.
     *
     * @param client the operation to run on the client
     * @param server the operation to run on the server
     */
    public static void executeIf(@NotNull Supplier<Runnable> client, @NotNull Supplier<Runnable> server) {
        if (getDist().isClient())
            client.get().run();
        else server.get().run();
    }

    /**
     * Runs the provided operation if the two distributions match.
     *
     * @param dist     the other distribution
     * @param supplier the operation
     */
    public static void executeIf(@NotNull Dist dist, @NotNull Supplier<Runnable> supplier) {
        if (getDist() == dist)
            supplier.get().run();
    }

    /**
     * Gets a result from the provided operation for the current distribution.
     *
     * @param client the operation to run on the client
     * @param server the operation to run on the server
     * @param <T>    the type to return
     * @return the result
     */
    public static <T> T getIf(@NotNull Supplier<Supplier<T>> client, @NotNull Supplier<Supplier<T>> server) {
        return getDist().isClient() ? client.get().get() : server.get().get();
    }

    /**
     * Gets a result from the provided operation if the two distributions match.
     *
     * @param dist     the other distribution
     * @param supplier the operation
     * @param <T>      the type to return
     * @return an optional containing the result if the two distributions matched
     */
    public static <T> @NotNull Optional<T> getIf(@NotNull Dist dist, @NotNull Supplier<Supplier<T>> supplier) {
        return getDist() == dist ? Optional.ofNullable(supplier.get().get()) : Optional.empty();
    }

    /**
     * Gets a result from the provided operation if the two distributions match.
     *
     * @param dist     the other distribution
     * @param supplier the operation
     * @param <T>      the type to return
     * @return an optional containing the result if the two distributions matched
     */
    public static <T> @NotNull Optional<T> getOptionalIf(@NotNull Dist dist, @NotNull Supplier<Supplier<Optional<T>>> supplier) {
        return getDist() == dist ? supplier.get().get() : Optional.empty();
    }

    /**
     * {@return the underlying mod loader}
     */
    @ExpectPlatform
    @Contract(pure = true)
    public static @NotNull ModLoader getUnderlyingModLoader() {
        throw new AssertionError();
    }

    /**
     * Returns the path to the root directory that the game is running in.
     *
     * @return the path
     */
    @ExpectPlatform
    @Contract(pure = true)
    public static @NotNull Path getGameDirectory() {
        throw new AssertionError();
    }

    /**
     * Returns the path to the {@code mods} directory.
     *
     * @return the path
     */
    @ExpectPlatform
    @Contract(pure = true)
    public static @NotNull Path getModsDirectory() {
        throw new AssertionError();
    }

    /**
     * Returns the path to the {@code config} directory.
     *
     * @return the path
     */
    @ExpectPlatform
    @Contract(pure = true)
    public static @NotNull Path getConfigDirectory() {
        throw new AssertionError();
    }
}
