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

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.LanguageAdapter;
import net.fabricmc.loader.impl.FabricLoaderImpl;
import net.fabricmc.loader.impl.ModContainerImpl;
import net.fabricmc.loader.impl.entrypoint.EntrypointStorage;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.objectweb.asm.Type;

import dev.engine.core.ModInfo;
import dev.engine.core.impl.setup.CommonSetup;
import dev.engine.core.platform.Dist;
import dev.engine.core.platform.LoadEnvironment;
import dev.engine.core.platform.Platform;
import dev.engine.core.setup.Entrypoint;
import dev.engine.core.setup.fabric.CustomFabricEntrypoint;
import dev.engine.core.setup.fabric.EntrypointProcessor;
import dev.engine.core.setup.fabric.FabricEntrypoint;
import dev.engine.core.util.Services;
import dev.engine.core.util.issue.IssueProperties;
import dev.engine.core.util.issue.IssueReporter;
import dev.engine.core.util.reflect.ReflectionUtil;

import java.lang.reflect.Constructor;
import java.util.*;

/**
 * The common setup implementation for Fabric.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public final class CommonSetupImpl extends CommonSetup {
    private Map<String, LanguageAdapter> adapterMap;
    private Constructor<?> entrypointConstructor;
    /** The class representing the entrypoint interface. */
    public Class<?> entrypointInterface;

    static void preModLoading() {
        CommonSetup.<CommonSetupImpl>get().beforeModLoading();
    }

    static void postModInitialization() {
        CommonSetup.<CommonSetupImpl>get().afterModsInitialized();
    }

    static void postModLoading() {
        CommonSetup.<CommonSetupImpl>get().afterModLoading();
    }

    static void run() {
        new CommonSetupImpl();
    }

    private CommonSetupImpl() {
        super();
    }

    @Override
    protected void printPlatformDetails(@NotNull StringBuilder sb) {
        sb.append("\n\t")
                .append("Fabric Version: ")
                .append(FabricLoaderImpl.VERSION)
                .append("\n\t")
                .append("Environment: ")
                .append(FabricLoader.getInstance().getEnvironmentType());
    }

    @Override
    protected void prepareEntrypoints(@NotNull List<Entrypoint> entrypoints, @NotNull IssueReporter reporter) {
        Map<String, List<Object>> entryMap;
        try {
            FabricLoaderImpl loader = FabricLoaderImpl.INSTANCE;
            EntrypointStorage storage = ReflectionUtil.getInstanceField(FabricLoaderImpl.class, "entrypointStorage", loader);
            adapterMap = ReflectionUtil.getInstanceField(FabricLoaderImpl.class, "adapterMap", loader);
            entryMap = ReflectionUtil.getInstanceField(EntrypointStorage.class, "entryMap", storage);

            for (Class<?> aClass : EntrypointStorage.class.getDeclaredClasses()) {
                if (aClass.getSimpleName().equals("NewEntry")) {
                    entrypointConstructor = aClass.getDeclaredConstructor(ModContainerImpl.class, LanguageAdapter.class, String.class);
                    entrypointConstructor.setAccessible(true);
                } else if (aClass.getSimpleName().equals("Entry")) {
                    entrypointInterface = aClass;
                }

                if (entrypointConstructor != null && entrypointInterface != null)
                    break;
            }
            if (entrypointConstructor == null)
                throw new NoSuchMethodException("Failed to find entrypoint constructor");
            if (entrypointInterface == null)
                throw new ClassNotFoundException("Failed to find entrypoint interface");
        } catch (Throwable e) {
            reporter.reportError("Failed to get entrypoint storage", e);
            return;
        }

        Dist dist = Platform.getDist();
        String mainKey = "main", sidedKey = dist.isClient() ? "client" : "server";

        Map<String, List<FabricEntrypoint>> map = new HashMap<>();
        for (Map.Entry<String, List<Object>> entry: entryMap.entrySet()) {
            map.put(entry.getKey(), convertEntrypoints(entry.getValue()));
        }

        Map<String, Set<EntrypointProcessor>> processorMap = new HashMap<>();
        List<EntrypointProcessor> processors = Services.loadServices(EntrypointProcessor.class).toList();

        for (EntrypointProcessor processor : processors) {
            for (String target : processor.targets()) {
                processorMap.computeIfAbsent(target, unused -> new HashSet<>()).add(processor);
            }

            try {
                processor.preProcess();
            } catch (Throwable throwable) {
                reporter.report(b -> b
                        .message("Entrypoint pre-processing failed")
                        .cause(throwable)
                        .property(IssueProperties.CLASS, Type.getType(processor.getClass()))
                );
                return;
            }
        }

        List<FabricEntrypoint> main = map.computeIfAbsent(mainKey, unused -> new ArrayList<>());
        List<FabricEntrypoint> sided = map.computeIfAbsent(sidedKey, unused -> new ArrayList<>());

        for (Entrypoint entrypoint : entrypoints) {
            LoadEnvironment environment = entrypoint.environment();
            if (!environment.supports(dist))
                continue;

            List<FabricEntrypoint> list = environment == LoadEnvironment.BOTH ? main : sided;
            list.add(new ModFabricEntrypoint(entrypoint));
        }
        ModInfo.LOGGER.debug("Prepared {} additional entrypoints", entrypoints.size());

        for (Map.Entry<String, Set<EntrypointProcessor>> entry : processorMap.entrySet()) {
            String key = entry.getKey();
            List<FabricEntrypoint> list = map.getOrDefault(key, new ArrayList<>());

            for (EntrypointProcessor processor : entry.getValue()) {
                try {
                    list = Objects.requireNonNull(processor.process(key, list));
                } catch (Throwable throwable) {
                    reporter.report(b -> b
                            .message("Failed to process '%s' entrypoints", key)
                            .cause(throwable)
                            .property(IssueProperties.CLASS, Type.getType(processor.getClass()))
                    );
                    return;
                }
            }

            map.put(key, list);
        }

        for (EntrypointProcessor processor : processors) {
            try {
                processor.postProcess();
            } catch (Throwable throwable) {
                reporter.report(b -> b
                        .message("Entrypoint post-processing failed")
                        .cause(throwable)
                        .property(IssueProperties.CLASS, Type.getType(processor.getClass()))
                );
                return;
            }
        }

        map.values().forEach(this::resortEntrypoints);

        try {
            main.addFirst(createEntrypoint(PreModLoading.class.getName()));
            sided.addLast(createEntrypoint(PostModLoading.class.getName()));
        } catch (Exception e) {
            reporter.reportError("Failed to create entrypoints", e);
            return;
        }

        for (Map.Entry<String, List<FabricEntrypoint>> entry : map.entrySet()) {
            entryMap.put(entry.getKey(), finaliseEntrypoints(entry.getValue()));
        }
    }

    private List<FabricEntrypoint> convertEntrypoints(List<Object> objects) {
        List<FabricEntrypoint> list = new ArrayList<>();
        for (Object object : objects) {
            list.add(new ReflectiveFabricEntrypoint(object));
        }
        return list;
    }

    private FabricEntrypoint createEntrypoint(String definition) throws Exception {
        return createEntrypoint(definition, ModInfo.MOD_ID, "default");
    }

    /**
     * Creates a new entrypoint.
     *
     * @param definition      the name of the class
     * @param modId           the id of the mod that the entrypoint is for
     * @param languageAdapter the id of the language adapter to use
     * @return a new entrypoint
     * @throws Exception if the entrypoint couldn't be created
     */
    public FabricEntrypoint createEntrypoint(String definition, String modId, String languageAdapter) throws Exception {
        ModContainerImpl mod = (ModContainerImpl) FabricLoaderImpl.INSTANCE.getModContainer(modId).orElseThrow();
        LanguageAdapter adapter = adapterMap.get(languageAdapter);

        return new ReflectiveFabricEntrypoint(entrypointConstructor.newInstance(mod, adapter, definition));
    }

    private void resortEntrypoints(List<FabricEntrypoint> list) {
        List<ModContainerImpl> mods = FabricLoaderImpl.INSTANCE.getModsInternal();
        list.sort(Comparator.comparingInt(entry -> mods.indexOf(entry.getModContainer())));
    }

    private List<Object> finaliseEntrypoints(List<FabricEntrypoint> entrypoints) {
        List<Object> list = new ArrayList<>();
        for (FabricEntrypoint entrypoint : entrypoints) {
            if (entrypoint instanceof ReflectiveFabricEntrypoint e)
                list.add(e.delegate);
            else if (entrypoint instanceof CustomFabricEntrypoint e)
                list.add(e.proxy);
        }
        return list;
    }
}
