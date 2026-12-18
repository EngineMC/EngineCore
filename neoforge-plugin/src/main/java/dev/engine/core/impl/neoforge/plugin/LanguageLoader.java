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
package dev.engine.core.impl.neoforge.plugin;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingException;
import net.neoforged.fml.ModLoadingIssue;
import net.neoforged.neoforgespi.IIssueReporting;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.IModLanguageLoader;
import net.neoforged.neoforgespi.language.ModFileScanData;
import net.neoforged.neoforgespi.locating.IModFile;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

/**
 * The language loader allows for mods to set the
 * {@code modLoader} field in their {@code neoforge.mods.toml} file
 * to {@code engine} in order to use our mod loading system.
 * <p>
 * Most of the work with this system is handled on the mod-side.
 *
 * @author SCsupercraft
 */
public final class LanguageLoader implements IModLanguageLoader {
    /**
     * Creates the language loader.
     */
    public LanguageLoader() {}

    @Override
    public String name() {
        return "engine";
    }

    @Override
    public String version() {
        return "1";
    }

    @Override
    public ModContainer loadMod(IModInfo info, ModFileScanData modFileScanResults, ModuleLayer layer) throws ModLoadingException {
        // The field should be populated by now.
        if (Plugin.entrypointStorage == null) throw technicalError();

        Runnable runnable = Plugin.entrypointStorage.apply(info);
        if (runnable == null) throw technicalError();

        return new EngineModContainer(info, runnable);
    }

    @Override
    public void validate(IModFile file, Collection<ModContainer> loadedContainers, IIssueReporting reporter) {
        if (file.getModInfos().size() != 1)
            reporter.addIssue(ModLoadingIssue.error("Only exactly one mod is allowed when using Engine's mod loading system."));
    }

    private static @NotNull ModLoadingException technicalError() {
        return new ModLoadingException(ModLoadingIssue.error("fml.modloadingissue.technical_error"));
    }
}
