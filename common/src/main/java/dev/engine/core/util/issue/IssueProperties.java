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
package dev.engine.core.util.issue;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.objectweb.asm.Type;

import dev.engine.core.mod.ModContainer;
import dev.engine.core.mod.ModFile;
import dev.engine.core.mod.ModFileInfo;
import dev.engine.core.mod.ModMetadata;

import java.nio.file.Path;

/**
 * Contains some standard {@linkplain Issue.Property issue properties}.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public final class IssueProperties {
    private IssueProperties() {}

    /**
     * An issue property for a {@linkplain Class class}.
     */
    public static final @NotNull Issue.Property<Type> CLASS =
            Issue.property(Type.class, "Class", Type::getClassName);

    /**
     * An issue property for a {@linkplain Path path}.
     */
    public static final @NotNull Issue.Property<Path> PATH =
            Issue.property(Path.class, "Path");

    /**
     * An issue property for a {@linkplain ModFile mod file}.
     */
    public static final @NotNull Issue.Property<ModFileInfo> MOD_FILE =
            Issue.property(ModFileInfo.class, "Mod File",
                    (builder, file) ->
                            builder.property(PATH, file.getFilePath()));

    /**
     * An issue property for a {@linkplain ModContainer mod}.
     */
    public static final @NotNull Issue.Property<ModMetadata> MOD =
            Issue.property(ModMetadata.class, "Mod",
                    (builder, metadata) ->
                            builder.property(MOD_FILE, metadata.getFileInfo()));
}
