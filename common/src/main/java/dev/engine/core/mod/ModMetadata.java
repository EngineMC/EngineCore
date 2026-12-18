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
package dev.engine.core.mod;

import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/**
 * An interface for obtaining a mod's metadata.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public interface ModMetadata {
    /**
     * {@return the containing file}
     */
    @NotNull ModFileInfo getFileInfo();

    /**
     * {@return the id of the mod}
     */
    @NotNull String getModId();

    /**
     * {@return the name of the mod}
     */
    @NotNull String getName();

    /**
     * {@return the version of the mod}
     */
    @NotNull ArtifactVersion getVersion();

    /**
     * {@return a description of the mod}
     */
    @NotNull String getDescription();

    /**
     * {@return the contact information for this mod}
     */
    @NotNull Map<String, String> getContactInformation();

    /**
     * Gets the contact with the provided key.
     *
     * @param key the key to search for
     * @return the contact
     */
    @NotNull Optional<String> getContact(String key);

    /**
     * {@return the authors of the mod}
     */
    @NotNull Collection<String> getAuthors();

    /**
     * {@return the licenses for the mod}
     */
    @NotNull Collection<String> getLicense();

    /**
     * Gets the custom properties for this mod.
     *
     * @return the properties
     */
    @NotNull ModProperty.MapProperty getModProperties();

    /**
     * Gets the logo file path for this mod.
     *
     * @param size the preferred logo size
     * @return the logo file path
     */
    @NotNull Optional<String> getLogoFile(int size);
}
