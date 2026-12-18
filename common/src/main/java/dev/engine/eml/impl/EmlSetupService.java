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

import org.apache.maven.artifact.versioning.InvalidVersionSpecificationException;
import org.apache.maven.artifact.versioning.VersionRange;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import dev.engine.core.mod.ModMetadata;
import dev.engine.core.setup.LoadingModList;
import dev.engine.core.setup.ModLanguageProvider;
import dev.engine.core.setup.SetupService;
import dev.engine.core.util.Services;
import dev.engine.core.util.issue.IssueReporter;
import dev.engine.eml.EmlService;

import java.util.List;
import java.util.Optional;

import static dev.engine.core.ModInfo.LOGGER;

/**
 * The setup service for EML.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public final class EmlSetupService implements SetupService {
    final List<EmlService> services;

    /**
     * Creates the setup service.
     */
    public EmlSetupService() {
        this.services = Services.loadServices(EmlService.class, new BuiltinEmlService()).toList();

        String separator = "-".repeat(16);
        StringBuilder sb = new StringBuilder()
                .append("Loaded ")
                .append(services.size())
                .append(" EML service(s)");

        if (!services.isEmpty()) {
            sb.append('\n').append(separator).append('\n');
            for (EmlService service : services) {
                sb.append(service).append('\n');
            }
            sb.append(separator);
        }

        LOGGER.debug(sb.toString());
    }

    /**
     * Validates the list of required mods.
     *
     * @param mods     the list of required mods
     * @param reporter the issue reporter
     * @return {@code true} if validation failed,
     *         {@code false} otherwise
     */
    boolean validateRequirements(String[] mods, IssueReporter reporter) {
        LoadingModList list = LoadingModList.get();

        for (String mod : mods) {
            String[] parts = mod.split(":");
            String modId = parts[0];

            Optional<ModMetadata> metadata = list.getMod(modId);
            if (metadata.isEmpty())
                return true;

            if (parts.length == 1)
                continue;

            String rangeString = parts[1];
            VersionRange range;
            try {
                range = VersionRange.createFromVersionSpec(rangeString);
            } catch (InvalidVersionSpecificationException e) {
                reporter.reportError("Invalid mod entrypoint requirements", e);
                return true;
            }

            if (!range.containsVersion(metadata.get().getVersion()))
                return true;
        }

        return false;
    }

    @Override
    public @NotNull @Unmodifiable List<ModLanguageProvider> getLanguages() {
        return List.of(new JavaLanguageProvider(this));
    }
}
