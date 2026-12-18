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
package dev.engine.core.impl.emj;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.datafixers.util.Pair;
import net.minecraft.ResourceLocationException;
import net.minecraft.resources.ResourceLocation;
import org.apache.maven.artifact.versioning.InvalidVersionSpecificationException;
import org.apache.maven.artifact.versioning.VersionRange;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.engine.core.util.issue.IssueReporter;

/**
 * Version 1 of an {@code engine.mod.json} file
 *
 * <pre>
 * {
 *   "schemaVersion": 1,
 *   "id": "${mod_id}",
 *   "loader": "engine:java",
 *   "loaderVersion": "[1,)",
 *   "modBus": true
 * }
 * </pre>
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
final class EngineModJsonV1 implements EngineModJson {
    private final String id;
    private final Pair<ResourceLocation, VersionRange> loader;
    private final boolean hasModBus;

    public static @Nullable EngineModJson parse(@NotNull JsonObject object, @NotNull IssueReporter reporter) {
        JsonElement idElement = object.get("id");
        if (idElement == null || !idElement.isJsonPrimitive() || !idElement.getAsJsonPrimitive().isString()) {
            reporter.reportError("Expected key 'id' to be a string, but found " + idElement);
            return null;
        }
        JsonElement loaderElement = object.get("loader");
        JsonElement loaderVersionElement = object.get("loaderVersion");
        Pair<ResourceLocation, VersionRange> loader;
        if (loaderElement != null || loaderVersionElement != null) {
            if (loaderElement == null) {
                reporter.reportError("Key 'loader' must be specified if key 'loaderVersion' is specified");
                return null;
            }
            if (loaderVersionElement == null) {
                reporter.reportError("Key 'loaderVersion' must be specified if key 'loader' is specified");
                return null;
            }
            if (!loaderElement.isJsonPrimitive() || !loaderElement.getAsJsonPrimitive().isString()) {
                reporter.reportError("Expected key 'loader' to be a string, but found " + idElement);
                return null;
            }
            if (!loaderVersionElement.isJsonPrimitive() || !loaderVersionElement.getAsJsonPrimitive().isString()) {
                reporter.reportError("Expected key 'loaderVersion' to be a string, but found " + idElement);
                return null;
            }

            ResourceLocation location;
            try {
                location = ResourceLocation.parse(loaderElement.getAsString());
            } catch (ResourceLocationException e) {
                reporter.reportError("Failed to parse key 'loader'", e);
                return null;
            }

            VersionRange range;
            try {
                range = VersionRange.createFromVersionSpec(loaderVersionElement.getAsString());
            } catch (InvalidVersionSpecificationException e) {
                reporter.reportError("Failed to parse key 'loaderVersion'", e);
                return null;
            }

            loader = new Pair<>(location, range);
        } else loader = null;

        JsonElement modBusElement = object.get("modBus");
        boolean hasModBus;
        bus: if (modBusElement != null) {
            if (!modBusElement.isJsonPrimitive()) {
                reporter.reportError("Expected key 'modBus' to be a boolean, but found " + modBusElement);
                hasModBus = false;
                break bus;
            }

            JsonPrimitive primitive = modBusElement.getAsJsonPrimitive();
            hasModBus = primitive.isBoolean() && primitive.getAsBoolean();
        } else hasModBus = false;

        return new EngineModJsonV1(idElement.getAsString(), loader, hasModBus);
    }

    private EngineModJsonV1(String id, Pair<ResourceLocation, VersionRange> loader, boolean hasModBus) {
        this.id = id;
        this.loader = loader;
        this.hasModBus = hasModBus;
    }

    @Override
    public @NotNull String getModId() {
        return id;
    }

    @Override
    public @Nullable Pair<ResourceLocation, VersionRange> getModLoader() {
        return loader;
    }

    @Override
    public boolean hasModBus() {
        return hasModBus;
    }
}
