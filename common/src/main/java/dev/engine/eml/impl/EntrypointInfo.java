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
package dev.engine.eml.impl;

import dev.engine.core.setup.Entrypoint;

import java.util.Comparator;
import java.util.List;

record EntrypointInfo(Entrypoint entrypoint, int dependencies, int priority) {
    public static final Comparator<EntrypointInfo> COMPARATOR = Comparator
            .comparingInt(EntrypointInfo::priority)
            .reversed()
            .thenComparingInt(EntrypointInfo::dependencies);

    public static void sortAndMove(List<EntrypointInfo> entrypointInfos, List<Entrypoint> entrypoints) {
        entrypointInfos.sort(COMPARATOR);
        entrypointInfos.removeIf(info -> entrypoints.add(info.entrypoint));

        // This shouldn't happen, but just in case.
        if (!entrypointInfos.isEmpty())
            throw new RuntimeException("An unexpected error occurred");
    }
}
