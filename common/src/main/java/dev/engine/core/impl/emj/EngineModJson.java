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

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceLocation;
import org.apache.maven.artifact.versioning.VersionRange;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.engine.core.util.issue.IssueReporter;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * An interface representing an {@code engine.mod.json} file.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public interface EngineModJson {
    /** The file name. */
    @NotNull String FILE_NAME = "engine.mod.json";
    /** An instance of {@link Gson} for parsing the file. */
    @NotNull Gson GSON = new Gson();

    /**
     * Parses the JSON object.
     *
     * @param object   the object
     * @param reporter the issue reporter
     * @return the parsed {@code engine.mod.json}
     */
    static @Nullable EngineModJson parse(@NotNull JsonObject object, @NotNull IssueReporter reporter) {
        int schemaVersion = object.get("schemaVersion").getAsJsonPrimitive().getAsInt();

        if (schemaVersion == 1)
            return EngineModJsonV1.parse(object, reporter);

        reporter.reportError("Unrecognised schema version of " + schemaVersion);
        return null;
    }

    /**
     * Reads and parses the {@code engine.mod.json}
     * file at the given path.
     *
     * @param path     the file path
     * @param reporter the issue reporter
     * @return the parsed {@code engine.mod.json}
     */
    static @Nullable EngineModJson read(@NotNull Path path, @NotNull IssueReporter reporter) {
        try(BufferedReader reader = Files.newBufferedReader(path)) {
            return parse(GSON.fromJson(reader, JsonObject.class), reporter);
        } catch (IOException e) {
            reporter.report(b -> b.message("Failed to read %s file", FILE_NAME));
            return null;
        }
    }

    /**
     * {@return the mod id}
     */
    @NotNull String getModId();

    /**
     * {@return the mod loader pair}
     */
    @Nullable Pair<ResourceLocation, VersionRange> getModLoader();

    /**
     * Checks whether the mod needs an event bus.
     *
     * @return {@code true} if an event bus is needed,
     *         {@code false} otherwise
     */
    boolean hasModBus();
}
