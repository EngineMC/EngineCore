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
package dev.engine.core.impl.setup.neoforge;

import net.neoforged.neoforgespi.language.IModInfo;
import org.apache.commons.lang3.function.FailableRunnable;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.ModInfo;
import dev.engine.core.platform.LoadEnvironment;
import dev.engine.core.platform.Platform;
import dev.engine.core.setup.Entrypoint;
import dev.engine.core.util.reflect.Types;

import java.util.*;
import java.util.function.Function;

final class EntrypointStorage implements Function<IModInfo, Runnable> {
    private final Map<String, Entrypoints> map;

    public EntrypointStorage(@NotNull List<Entrypoint> entrypoints) {
        this.map = new HashMap<>();

        for (Entrypoint entrypoint : entrypoints) {
            map.computeIfAbsent(
                    entrypoint.owningMod().getMetadata().getModId(),
                    (unused) -> new Entrypoints()
            ).add(entrypoint);
        }
        ModInfo.LOGGER.debug("Prepared {} additional entrypoints", entrypoints.size());
    }

    @Override
    public @NotNull Runnable apply(@NotNull IModInfo info) {
        return map.remove(info.getModId());
    }

    private record Entrypoints(@NotNull List<FailableRunnable<?>> main, @NotNull List<FailableRunnable<?>> sided) implements Runnable {
        public Entrypoints() {
            this(new ArrayList<>(), new ArrayList<>());
        }

        public void add(Entrypoint entrypoint) {
            LoadEnvironment env = entrypoint.environment();
            if (!env.supports(Platform.getDist()))
                return;

            (env == LoadEnvironment.BOTH ? main : sided).add(entrypoint.runnable());
        }

        @Override
        public void run() {
            try {
                for (FailableRunnable<?> runnable : main) {
                    runnable.run();
                }

                for (FailableRunnable<?> runnable : sided) {
                    runnable.run();
                }
            } catch (Throwable e) {
                Types.uncheckedThrow(e);
            }
        }
    }
}
