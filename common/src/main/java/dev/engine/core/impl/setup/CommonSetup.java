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
package dev.engine.core.impl.setup;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceLocation;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.VersionRange;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;
import org.objectweb.asm.Type;

import dev.engine.core.ModInfo;
import dev.engine.core.impl.emj.EngineModJson;
import dev.engine.core.impl.mod.ModFileImpl;
import dev.engine.core.impl.mod.ScanModTask;
import dev.engine.core.mod.*;
import dev.engine.core.mod.ModList;
import dev.engine.core.platform.Platform;
import dev.engine.core.setup.*;
import dev.engine.core.util.Services;
import dev.engine.core.util.issue.Issue;
import dev.engine.core.util.issue.IssueProperties;
import dev.engine.core.util.issue.IssueReport;
import dev.engine.core.util.issue.IssueReporter;
import dev.engine.core.util.reflect.Types;

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

import static dev.engine.core.ModInfo.LOGGER;
import static dev.engine.core.impl.emj.EngineModJson.FILE_NAME;

/**
 * The class responsible for running any common setup tasks.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public abstract class CommonSetup {
    private static CommonSetup instance;
    private ImmutableMap<String, EngineModJson> jsonMap;
    private ImmutableMap<String, String> mergeMap;
    private List<SetupService> services;

    /**
     * Gets the current setup instance.
     *
     * @param <T> the common setup implementation
     * @return the instance
     */
    public static <T extends CommonSetup> @NotNull T get() {
        return Types.cast(instance);
    }

    /**
     * Creates a new common setup instance.
     */
    protected CommonSetup() {
        EarlySetup earlySetup = EarlySetup.get();
        printDetails();

        IssueReporter reporter = earlySetup.reporter();
        instance = this;

        try {
            begin(reporter);
            if (!reporter.shouldContinue()) return;

            scanModFiles(reporter);
            if (!reporter.shouldContinue()) return;

            services = loadSetupServices();
            Map<ResourceLocation, ModLanguage> languages =
                    setupLanguageProviders(services, reporter);

            if (!reporter.shouldContinue()) return;

            List<Entrypoint> entrypoints = new ArrayList<>();
            for (Map.Entry<String, EngineModJson> pair : jsonMap.entrySet()) {
                ModContainer container = ModList.get().getModOrThrow(pair.getKey());

                reporter.push(IssueProperties.MOD, container.getMetadata());
                entrypoints.addAll(findEntrypoints(
                        container,
                        pair.getValue(),
                        languages,
                        reporter
                ));
                reporter.pop();
            }

            if (reporter.shouldContinue())
                prepareEntrypoints(entrypoints, reporter);
        } catch (IssueReport report) {
            reporter.reportAll(report);
        } catch (Exception e) {
            reporter.reportError(e);
        } finally {
            reporter.close();
        }

        SetupHooks.initialized = true;
    }

    /**
     * Gets a map of mod id to {@code engine.mod.json} file.
     *
     * @return the map
     */
    public @NotNull @Unmodifiable ImmutableMap<String, EngineModJson> getJsonMap() {
        return Objects.requireNonNull(jsonMap);
    }

    /**
     * Gets a map of target mod id to actual mod id.
     *
     * @return the map
     */
    public @NotNull @Unmodifiable ImmutableMap<String, String> getMergeMap() {
        return Objects.requireNonNull(mergeMap);
    }

    /**
     * Logs any details about EngineCore and
     * the environment it's running in.
     */
    private void printDetails() {
        SharedConstants.tryDetectVersion();
        StringBuilder sb = new StringBuilder()
                .append("Starting initial setup")
                .append("\n\t")
                .append("Implementation: ")
                .append(getClass().getName())
                .append("\n\t")
                .append(ModInfo.MOD_NAME)
                .append(" Version: ")
                .append(ModInfo.VERSION)
                .append("\n\t  ")
                .append("Git Commit: ")
                .append(ModInfo.GIT_COMMIT)
                .append("\n\t")
                .append("Java Version: ")
                .append(System.getProperty("java.specification.version").replaceFirst("^1\\.", ""))
                .append("\n\t")
                .append("Minecraft Version: ")
                .append(SharedConstants.getCurrentVersion().getName());
        printPlatformDetails(sb);
        LOGGER.info(sb.toString());
    }

    /**
     * Appends any mod-loader specific details to the
     * given {@linkplain StringBuilder string builder}.
     *
     * @param sb the string builder
     */
    protected abstract void printPlatformDetails(@NotNull StringBuilder sb);

    /**
     * Can be overridden to preform additional setup tasks.
     *
     * @param reporter the issue reporter
     */
    protected void begin(@NotNull IssueReporter reporter) {

    }

    /**
     * Scans every mod file to produce {@linkplain ModFileScanData scan data},
     * which is used for features like the plugin system and mod loading.
     *
     * @param reporter the issue reporter
     */
    private void scanModFiles(@NotNull IssueReporter reporter) {
        if (!reporter.shouldContinue()) {
            LOGGER.warn("Aborting mod scanning due to prior issues.");
            return;
        }
        LOGGER.debug("Scanning mods...");

        LoadingModList modList = LoadingModList.get();

        Map<ModFileInfo, Future<ModFileScanData>> futures = new HashMap<>();
        ForkJoinPool pool = new ForkJoinPool();

        int timeout = Integer.getInteger(SystemProperties.DISCOVERY_TIMEOUT, 60);
        if (timeout <= 0) timeout = Integer.MAX_VALUE;

        AtomicLong classCount = new AtomicLong(0);
        for (ModFileInfo file : modList.getModFiles()) {
            Future<ModFileScanData> future = pool.submit(new ScanModTask(file, classCount));
            futures.put(file, future);
        }

        Map<ModFileInfo, ModFileScanData> dataMap = new HashMap<>();
        pool.close();
        try {
            pool.shutdown();
            //noinspection ResultOfMethodCallIgnored
            pool.awaitTermination(timeout, TimeUnit.SECONDS);

            for (Map.Entry<ModFileInfo, Future<ModFileScanData>> entry : futures.entrySet()) {
                ModFileInfo file = entry.getKey();
                Future<ModFileScanData> future = entry.getValue();

                if (!future.isDone())
                    throw new TimeoutException("Could not scan " + file);

                try {
                    dataMap.put(file, future.get());
                } catch (ExecutionException e) {
                    reporter.report(
                            Issue.builder()
                                    .property(IssueProperties.MOD_FILE, file)
                                    .cause(e)
                                    .build()
                    );
                }
            }
        } catch (TimeoutException e) {
            reporter.reportError(("Mod discovery took too long!"
                    + "Analyzing the mod folder contents took longer than %d seconds."
                    + "This may be caused by unusually slow hardware, pathological antivirus interference or other issues."
                    + "The timeout can be changed with the system property %s (-D%<s=<desired timeout in seconds>)."
            ).formatted(timeout, SystemProperties.DISCOVERY_TIMEOUT));
        } catch (InterruptedException e) {
            reporter.reportError("Scanning interrupted!", e);
        }

        if (reporter.shouldContinue())
            buildModList(modList, dataMap, reporter);

        LOGGER.debug(
                "Finished scanning mods with{} issues (processed {} classes)",
                reporter.hasIssues() ? "" : "out",
                classCount.get()
        );
    }

    private void buildModList(
            @NotNull LoadingModList loadingList,
            @NotNull Map<ModFileInfo, ModFileScanData> dataMap,
            @NotNull IssueReporter reporter
    ) {
        Map<String, EngineModJson> jsonMap = new HashMap<>();
        Map<ModMetadata, ModMetadata> mergeMap = new HashMap<>();

        for (ModFileInfo fileInfo : loadingList.getModFiles()) {
            Optional<Path> path = fileInfo.findResource(FILE_NAME);
            if (path.isEmpty())
                continue;

            reporter.push(IssueProperties.MOD_FILE, fileInfo);
            reporter.push(IssueProperties.PATH, path.get());
            run: {
                if (fileInfo.getMods().size() != 1) {
                    reporter.reportError("A mod file with a " + FILE_NAME + " file must contain exactly one mod");
                    break run;
                }

                ModMetadata metadata = fileInfo.getMods().getFirst();
                EngineModJson json = EngineModJson.read(path.get(), reporter);
                if (json == null) break run;

                // In architectury loom, the common and loader-specific
                // projects become separate mods, so we need to merge the scan data
                // from the generated mod into the actual mod.
                if (!Platform.isDevelopmentEnvironment()) {
                    jsonMap.put(metadata.getModId(), json);
                    break run;
                }

                String target = json.getModId();
                String actual = metadata.getModId();

                loadingList.getMod(target).ifPresentOrElse(targetMeta -> {
                    if (jsonMap.putIfAbsent(targetMeta.getModId(), json) != null)
                        reporter.reportError("Duplicate '%s' file".formatted(FILE_NAME));
                    else if (!Objects.equals(target, actual))
                        mergeMap.put(targetMeta, metadata);
                }, () -> reporter.reportError("Failed to find mod with id " + target));
            }
            reporter.pop();
            reporter.pop();
        }

        if (!reporter.shouldContinue())
            return;

        Map<String, ModContainer> indexed;
        {
            ImmutableMap.Builder<String, ModContainer> builder = ImmutableMap.builder();
            for (ModMetadata metadata : loadingList.getMods()) {
                EngineModJson json = jsonMap.get(metadata.getModId());
                builder.put(metadata.getModId(), new ModContainer(metadata, json != null && json.hasModBus()));
            }
            indexed = builder.buildOrThrow();
        }

        Map<String, String> merged = new HashMap<>();
        List<ModFile> files;
        {
            ImmutableList.Builder<ModFile> builder = ImmutableList.builder();
            for (ModFileInfo fileInfo : loadingList.getModFiles()) {
                ImmutableList.Builder<ModContainer> mods = ImmutableList.builder();
                for (ModMetadata mod : fileInfo.getMods()) {
                    mods.add(Objects.requireNonNull(indexed.get(mod.getModId())));
                }

                ModFileScanData scanData = dataMap.get(fileInfo);
                builder.add(new ModFileImpl(mods.build(), scanData, fileInfo));

                if (fileInfo.getMods().size() != 1)
                    continue;

                ModMetadata target = fileInfo.getMods().getFirst();
                ModMetadata actual = mergeMap.get(target);
                if (actual == null) continue;

                ModFileScanData scanData1 = dataMap.get(actual.getFileInfo());
                scanData1.getClasses().removeIf((c) -> scanData.getClasses().add(c));
                scanData1.getAnnotations().removeIf((a) -> scanData.getAnnotations().add(a));

                merged.put(target.getModId(), actual.getModId());
                LOGGER.debug(
                        "Moved scan data from '{}' into '{}'",
                        actual.getModId(),
                        target.getModId()
                );
            }
            files = builder.build();
        }

        new ModList(files, indexed);
        this.jsonMap = ImmutableMap.copyOf(jsonMap);
        this.mergeMap = ImmutableMap.copyOf(merged);
    }

    /**
     * Loads and sorts any available setup services.
     *
     * @return the setup services
     */
    private @NotNull @Unmodifiable List<SetupService> loadSetupServices() {
        List<SetupService> services = Services.loadServices(SetupService.class)
                .sorted(Comparator.comparingInt(SetupService::priority).reversed())
                .toList();

        String separator = "-".repeat(16);
        StringBuilder sb = new StringBuilder()
                .append("Loaded ")
                .append(services.size())
                .append(" setup service(s)");

        if (!services.isEmpty()) {
            sb.append('\n').append(separator).append('\n');
            for (SetupService service : services) {
                sb.append(service).append('\n');
            }
            sb.append(separator);
        }

        LOGGER.debug(sb.toString());
        return services;
    }

    private @NotNull Map<ResourceLocation, ModLanguage> setupLanguageProviders(
            @NotNull List<SetupService> services,
            @NotNull IssueReporter reporter
    ) {
        Map<ResourceLocation, ModLanguage> map = new HashMap<>();
        for (SetupService service : services) {
            reporter.push(IssueProperties.CLASS, Type.getType(service.getClass()));
            for (ModLanguageProvider language : service.getLanguages()) {
                ResourceLocation location = language.getName();
                ArtifactVersion version = new DefaultArtifactVersion(language.getVersion());

                if (map.putIfAbsent(location, new ModLanguage(language, version)) != null)
                    reporter.reportError("Duplicate language provider of id: " + location);
            }
            reporter.pop();
        }

        String separator = "-".repeat(16);
        StringBuilder sb = new StringBuilder()
                .append("Loaded ")
                .append(map.size())
                .append(" language provider(s)");

        if (!map.isEmpty()) {
            sb.append('\n').append(separator).append('\n');
            for (Map.Entry<ResourceLocation, ModLanguage> entry : map.entrySet()) {
                sb.append(entry.getKey())
                        .append(" v")
                        .append(entry.getValue().version)
                        .append('\n');
            }
            sb.append(separator);
        }

        LOGGER.debug(sb.toString());
        return map;
    }

    private List<Entrypoint> findEntrypoints(
            @NotNull ModContainer mod,
            @NotNull EngineModJson emj,
            @NotNull Map<ResourceLocation, ModLanguage> languages,
            @NotNull IssueReporter reporter
    ) {
        Pair<ResourceLocation, VersionRange> pair = emj.getModLoader();
        if (pair == null)
            return Collections.emptyList();

        ResourceLocation location = pair.getFirst();
        ModLanguage language = languages.get(location);
        VersionRange range = pair.getSecond();

        if (language == null) {
            reporter.reportError("Missing language '%s' version '%s' wanted by '%s'"
                    .formatted(location, range, mod));
            return Collections.emptyList();
        }

        if (!range.containsVersion(language.version)) {
            reporter.reportError("Missing language '%s' version '%s' wanted by '%s', found %s"
                    .formatted(location, range, mod, language.version));
            return Collections.emptyList();
        }

        try {
            return language.provider.findEntrypoints(mod, mod.getFile().getScanData(), reporter);
        } catch (Throwable e) {
            reporter.report(Issue.builder().message("A technical issue occurred").cause(e).build());
            return Collections.emptyList();
        }
    }

    /**
     * Prepares the entrypoints to be run later.
     *
     * @param entrypoints the entrypoints
     * @param reporter    the issue reporter
     */
    protected abstract void prepareEntrypoints(@NotNull List<Entrypoint> entrypoints, @NotNull IssueReporter reporter);

    /**
     * Calls the {@link SetupService#beforeModLoading(IssueReporter)}
     * method for each service.
     */
    protected void beforeModLoading() {
        IssueReporter reporter = EarlySetup.get().reporter();
        try {
            for (SetupService service : services) {
                service.beforeModLoading(reporter);

                if (!reporter.shouldContinue())
                    break;
            }
        } catch (IssueReport report) {
            reporter.reportAll(report);
        } catch (Exception e) {
            reporter.reportError(e);
        } finally {
            reporter.close();
        }
    }

    /**
     * Calls the {@link SetupService#afterModsInitialized(IssueReporter)}
     * method for each service.
     */
    protected void afterModsInitialized() {
        IssueReporter reporter = EarlySetup.get().reporter();
        try {
            for (SetupService service : services) {
                service.afterModsInitialized(reporter);

                if (!reporter.shouldContinue())
                    break;
            }
        } catch (IssueReport report) {
            reporter.reportAll(report);
        } catch (Exception e) {
            reporter.reportError(e);
        } finally {
            reporter.close();
        }
    }

    /**
     * Calls the {@link SetupService#afterModLoading(IssueReporter)}
     * method for each service.
     */
    protected void afterModLoading() {
        IssueReporter reporter = EarlySetup.get().reporter();
        try {
            for (SetupService service: services) {
                service.afterModLoading(reporter);

                if (!reporter.shouldContinue()) break;
            }
        } catch (IssueReport report) {
            reporter.reportAll(report);
        } catch (Exception e) {
            reporter.reportError(e);
        } finally {
            if (reporter.shouldContinue())
                Platform.GAME_BUS.start();

            reporter.close();
        }
    }

    /**
     * A record holding a language provider and its version.
     *
     * @author SCsupercraft
     * @param provider the language provider
     * @param version  the artifact version
     */
    protected record ModLanguage(@NotNull ModLanguageProvider provider, @NotNull ArtifactVersion version) {}
}
