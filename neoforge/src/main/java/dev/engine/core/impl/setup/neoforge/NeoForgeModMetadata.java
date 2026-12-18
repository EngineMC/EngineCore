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

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.google.common.collect.ImmutableMap;
import net.neoforged.neoforgespi.language.IModInfo;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.impl.mod.ModPropertyImpl;
import dev.engine.core.mod.ModFileInfo;
import dev.engine.core.mod.ModMetadata;
import dev.engine.core.mod.ModProperty;

import java.net.URL;
import java.util.*;

final class NeoForgeModMetadata implements ModMetadata {
    private final IModInfo info;
    private final ModFileInfo file;
    private final Map<String, String> contact;
    private final ModProperty.MapProperty properties;

    public NeoForgeModMetadata(IModInfo info, ModFileInfo file) {
        this.info = info;
        this.file = file;
        this.contact = extractContactInfo(info);
        this.properties = new ModPropertyImpl.MapImpl(new HashMap<>());
    }

    @Override
    public @NotNull ModFileInfo getFileInfo() {
        return file;
    }

    @Override
    public @NotNull String getModId() {
        return info.getModId();
    }

    @Override
    public @NotNull String getName() {
        return info.getDisplayName();
    }

    @Override
    public @NotNull ArtifactVersion getVersion() {
        return info.getVersion();
    }

    @Override
    public @NotNull String getDescription() {
        return info.getDescription();
    }

    @Override
    public @NotNull Map<String, String> getContactInformation() {
        return contact;
    }

    @Override
    public @NotNull Optional<String> getContact(String key) {
        return Optional.ofNullable(contact.get(key));
    }

    @Override
    public @NotNull Collection<String> getAuthors() {
        return this.info.getConfig()
                .getConfigElement("authors")
                .map(String::valueOf)
                .map(Collections::singleton)
                .orElseGet(Collections::emptySet);
    }

    @Override
    public @NotNull Collection<String> getLicense() {
        return Collections.singleton(info.getOwningFile().getLicense());
    }

    @Override
    public @NotNull ModProperty.MapProperty getModProperties() {
        return properties;
    }

    @Override
    public @NotNull Optional<String> getLogoFile(int size) {
        return info.getLogoFile();
    }

    private static Map<String, String> extractContactInfo(IModInfo info) {
        ImmutableMap.Builder<String, String> builder = ImmutableMap.builder();

        info.getModURL().ifPresent(url -> builder.put("homepage", url.toString()));
        URL issueURL = ((net.neoforged.fml.loading.moddiscovery.ModFileInfo) info.getOwningFile()).getIssueURL();
        if (issueURL != null) builder.put("issues", issueURL.toString());

        UnmodifiableConfig engine = (UnmodifiableConfig) info.getModProperties().get("engine");
        if (engine != null) {
            UnmodifiableConfig contact = engine.get("contact");
            if (contact != null) {
                for (UnmodifiableConfig.Entry entry: contact.entrySet()) {
                    builder.put(entry.getKey(), entry.getValue());
                }
            }
        }
        return builder.buildOrThrow();
    }

    @Override
    public String toString() {
        return getModId() + " " + getVersion();
    }
}
