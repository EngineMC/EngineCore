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
package dev.engine.core.util.fabric;


import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.ModInfo;

import java.util.Objects;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.stream.Stream;

/**
 * A utility class for loading and selecting services.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public class ServicesImpl {
    private ServicesImpl() {}

    /**
     * Loads services of the given class.
     *
     * @param tClass the class
     * @param <T>    the type of class
     * @return the services
     */
    public static <T> @NotNull Stream<T> loadServices(Class<T> tClass) {
        return ServiceLoader.load(tClass)
                .stream()
                .map(provider -> {
                    try {
                        return provider.get();
                    } catch (ServiceConfigurationError e) {
                        ModInfo.LOGGER.error("Failed to load implementation for {}", tClass, e);
                        return null;
                    }
                })
                .filter(Objects::nonNull);
    }
}
