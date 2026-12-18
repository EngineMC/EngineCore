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

import com.google.common.collect.ImmutableList;
import net.fabricmc.loader.api.metadata.Person;
import net.fabricmc.loader.impl.metadata.LoaderModMetadata;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.mod.ModFileInfo;
import dev.engine.core.mod.ModMetadata;
import dev.engine.core.mod.ModProperty;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

final class FabricModMetadata implements ModMetadata {
    private final LoaderModMetadata meta;
    private final ModFileInfo info;
    private final ArtifactVersion version;
    private final ModProperty.MapProperty properties;

    public FabricModMetadata(@NotNull LoaderModMetadata meta, @NotNull ModFileInfo info) {
        this.meta = meta;
        this.info = info;
        this.version = new DefaultArtifactVersion(meta.getVersion().getFriendlyString());
        this.properties = CustomValueWrapper.wrapObject(meta.getCustomValues());
    }

    @Override
    public @NotNull ModFileInfo getFileInfo() {
        return info;
    }

    @Override
    public @NotNull String getModId() {
        return meta.getId();
    }

    @Override
    public @NotNull String getName() {
        return meta.getName();
    }

    @Override
    public @NotNull ArtifactVersion getVersion() {
        return version;
    }

    @Override
    public @NotNull String getDescription() {
        return meta.getDescription();
    }

    @Override
    public @NotNull Map<String, String> getContactInformation() {
        return meta.getContact().asMap();
    }

    @Override
    public @NotNull Optional<String> getContact(String key) {
        return meta.getContact().get(key);
    }

    @Override
    public @NotNull Collection<String> getAuthors() {
        return meta.getAuthors().stream()
                .map(Person::getName)
                .collect(ImmutableList.toImmutableList());
    }

    @Override
    public @NotNull Collection<String> getLicense() {
        return meta.getLicense();
    }

    @Override
    public @NotNull ModProperty.MapProperty getModProperties() {
        return properties;
    }

    @Override
    public @NotNull Optional<String> getLogoFile(int size) {
        return meta.getIconPath(size);
    }

    @Override
    public @NotNull String toString() {
        return getModId() + " " + getVersion();
    }
}
