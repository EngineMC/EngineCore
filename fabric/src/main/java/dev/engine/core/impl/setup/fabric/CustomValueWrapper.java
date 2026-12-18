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

import net.fabricmc.loader.api.metadata.CustomValue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.engine.core.impl.mod.ModPropertyImpl;
import dev.engine.core.mod.ModProperty;

import java.util.*;

final class CustomValueWrapper {
    static @Nullable ModProperty wrap(@NotNull CustomValue cv) {
        return switch (cv.getType()) {
            case OBJECT -> {
                CustomValue.CvObject object = cv.getAsObject();
                yield wrapObject(object.size(), object.iterator());
            }
            case ARRAY -> {
                CustomValue.CvArray array = cv.getAsArray();
                yield wrapArray(array.size(), array.iterator());
            }
            case STRING -> new ModPropertyImpl<>(cv.getAsString(), ModProperty.Type.STRING);
            case NUMBER -> new ModPropertyImpl<>(cv.getAsNumber(), ModProperty.Type.NUMBER);
            case BOOLEAN -> new ModPropertyImpl<>(cv.getAsBoolean(), ModProperty.Type.BOOLEAN);
            case null, default -> null;
        };
    }

    static @NotNull ModProperty.MapProperty wrapObject(@NotNull Map<String, CustomValue> map) {
        return wrapObject(map.size(), map.entrySet().iterator());
    }

    static @NotNull ModProperty.MapProperty wrapObject(int initialSize, @NotNull Iterator<Map.Entry<String, CustomValue>> iterator) {
        Map<String, ModProperty> map = new LinkedHashMap<>(initialSize);
        while (iterator.hasNext()) {
            Map.Entry<String, CustomValue> entry = iterator.next();
            ModProperty wrapped = wrap(entry.getValue());
            if (wrapped != null)
                map.put(entry.getKey(), wrapped);
        }
        return new ModPropertyImpl.MapImpl(map);
    }

    static @NotNull ModProperty.ListProperty wrapArray(int initialSize, @NotNull Iterator<CustomValue> iterator) {
        List<ModProperty> list = new ArrayList<>(initialSize);
        while (iterator.hasNext()) {
            ModProperty wrapped = wrap(iterator.next());
            if (wrapped != null)
                list.add(wrapped);
        }
        return new ModPropertyImpl.ListImpl(list);
    }
}
