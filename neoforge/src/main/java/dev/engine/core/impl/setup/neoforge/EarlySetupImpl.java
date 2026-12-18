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

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.ModLoadingIssue;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.ModInfo;
import dev.engine.core.impl.setup.EarlySetup;
import dev.engine.core.mod.ModFileInfo;
import dev.engine.core.mod.ModMetadata;
import dev.engine.core.setup.LoadingModList;
import dev.engine.core.util.issue.BaseIssueReporter;
import dev.engine.core.util.issue.Issue;
import dev.engine.core.util.issue.IssueReport;
import dev.engine.core.util.issue.IssueReporter;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The early setup implementation for NeoForge.
 *
 * @author SCsupercraft
 */
@SuppressWarnings("UnstableApiUsage")
@ApiStatus.Internal
public final class EarlySetupImpl extends EarlySetup {
    private static final EarlySetupImpl INSTANCE = new EarlySetupImpl();
    /**
     * A translation key for {@linkplain ModLoadingIssue mod loading issues}
     * to identify issues that came from Engine.
     */
    public static final String ISSUE_KEY = "engine.issues";

    /**
     * Gets the current setup instance.
     *
     * @return the instance
     */
    public static @NotNull EarlySetup get() {
        return INSTANCE;
    }

    private EarlySetupImpl() {
        super();
    }

    @Override
    public @NotNull IssueReporter reporter() {
        return new BaseIssueReporter() {
            @Override
            public void close() {
                if (hasIssues()) {
                    IssueReport report = new IssueReport(issues);
                    if (!report.hasMeaningfulIssues())
                        ModInfo.LOGGER.info("A minor issue occurred", report);
                    else
                        // Handled by mixins.
                        ModLoader.addLoadingIssue(ModLoadingIssue.error(ISSUE_KEY)
                                .withCause(report)
                                .withSeverity(report.hasIssues(Issue.Severity.ERROR)
                                        ? ModLoadingIssue.Severity.ERROR
                                        : ModLoadingIssue.Severity.WARNING
                                ));
                }
            }
        };
    }

    @Override
    public void createLoadingModList() {
        Map<String, ModMetadata> indexedMap = new HashMap<>();
        ImmutableList.Builder<ModFileInfo> files = ImmutableList.builder();
        for (net.neoforged.fml.loading.moddiscovery.ModFileInfo fileInfo : net.neoforged.fml.loading.LoadingModList.get().getModFiles()) {
            ModFileInfo file = new NeoForgeModFileInfo(fileInfo);
            files.add(file);
            for (ModMetadata mod : file.getMods()) {
                indexedMap.put(mod.getModId(), mod);
            }
        }

        // Ensure the mod list is ordered correctly.
        ImmutableMap.Builder<String, ModMetadata> indexed = ImmutableMap.builder();
        List<String> idList = net.neoforged.fml.loading.LoadingModList.get()
                .getMods()
                .stream()
                .map(net.neoforged.fml.loading.moddiscovery.ModInfo::getModId)
                .toList();
        indexedMap.entrySet()
                .stream()
                .sorted(Comparator.comparingInt(entry -> idList.indexOf(entry.getKey())))
                .forEach(indexed::put);

        new LoadingModList(files.build(), indexed.buildOrThrow());
    }
}
