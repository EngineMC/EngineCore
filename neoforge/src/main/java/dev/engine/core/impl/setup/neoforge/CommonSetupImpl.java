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

import net.neoforged.fml.loading.FMLLoader;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.impl.setup.CommonSetup;
import dev.engine.core.setup.Entrypoint;
import dev.engine.core.util.Trace;
import dev.engine.core.util.issue.IssueReporter;

import java.util.*;

/**
 * The common setup implementation for NeoForge.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public final class CommonSetupImpl extends CommonSetup {
    /**
     * Calls {@link CommonSetup#beforeModLoading()}
     */
    public static void preModLoading() {
        assertCommonModLoader();
        CommonSetup.<CommonSetupImpl>get().beforeModLoading();
    }

    /**
     * Calls {@link CommonSetup#afterModsInitialized()}
     */
    public static void postModInitialization() {
        assertCommonModLoader();
        CommonSetup.<CommonSetupImpl>get().afterModsInitialized();
    }

    /**
     * Calls {@link CommonSetup#afterModLoading()}
     */
    public static void postModLoading() {
        assertCommonModLoader();
        CommonSetup.<CommonSetupImpl>get().afterModLoading();
    }

    /**
     * Runs the setup.
     */
    public static void run() {
        assertCommonModLoader();
        new CommonSetupImpl();
    }

    private static void assertCommonModLoader() {
        String name = Trace.back(2).getClassName();

        // We use mixins for this
        if (!name.equals("net.neoforged.neoforge.internal.CommonModLoader"))
            throw new IllegalCallerException("This method can only be called by the common mod loader");
    }

    private CommonSetupImpl() {
        super();
    }

    @Override
    protected void printPlatformDetails(@NotNull StringBuilder sb) {
        sb.append("\n\t")
                .append("NeoForge Version: ")
                .append(FMLLoader.versionInfo().neoForgeVersion())
                .append("\n\t")
                .append("Distribution: ")
                .append(FMLLoader.getDist());
    }

    @Override
    protected void prepareEntrypoints(@NotNull List<Entrypoint> entrypoints, @NotNull IssueReporter reporter) {
        try {
            PluginAccess.setEntrypointStorage(new EntrypointStorage(entrypoints));
        } catch (Exception e) {
            reporter.reportError("Failed to create entrypoint storage", e);
        }
    }
}
