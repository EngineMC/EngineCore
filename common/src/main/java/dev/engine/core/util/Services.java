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
package dev.engine.core.util;

import dev.architectury.injectables.annotations.ExpectPlatform;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.ModInfo;

import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * A utility class for loading and selecting services.
 *
 * @author SCsupercraft
 */
@SuppressWarnings("Contract")
@ApiStatus.AvailableSince("1.0.0")
public class Services {
    private Services() {}

    /**
     * Loads services of the given class.
     *
     * @param tClass the service class
     * @param <T>    the type of service
     * @return the services
     */
    @ExpectPlatform
    @Contract("_ -> new")
    public static <T> @NotNull Stream<T> loadServices(Class<T> tClass) {
        throw new AssertionError();
    }

    /**
     * Loads services of the given class.
     *
     * @param tClass     the service class
     * @param additional the additional services
     * @param <T>        the type of service
     * @return the services
     */
    @Contract("_ -> new")
    public static <T> @NotNull Stream<T> loadServices(Class<T> tClass, Iterable<T> additional) {
        return Stream.concat(
                loadServices(tClass),
                StreamSupport.stream(additional.spliterator(), false)
        );
    }

    /**
     * Loads services of the given class.
     *
     * @param tClass     the service class
     * @param additional the additional services
     * @param <T>        the type of service
     * @return the services
     */
    @SafeVarargs
    @Contract("_ -> new")
    public static <T> @NotNull Stream<T> loadServices(Class<T> tClass, T ... additional) {
        return Stream.concat(
                loadServices(tClass),
                Stream.of(additional)
        );
    }

    /**
     * Loads a service of the given class.
     *
     * @param tClass the service class
     * @param <T>    the type of service
     * @return the service
     */
    @Contract("_ -> new")
    public static <T> @NotNull T loadService(Class<T> tClass) {
        T service = loadServices(tClass)
                .findFirst()
                .orElseThrow(() -> new NullPointerException(
                        "Failed to find service for class: " + tClass.getName()));

        ModInfo.LOGGER.debug("Using {} for class: {}", service.getClass().getName(), tClass.getName());
        return service;
    }
}
