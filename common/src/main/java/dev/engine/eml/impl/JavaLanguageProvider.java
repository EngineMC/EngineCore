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

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.engine.bus.api.Event;
import dev.engine.bus.api.IEventBus;
import dev.engine.bus.api.SubscribeEvent;
import dev.engine.core.ModInfo;
import dev.engine.core.mod.ModAnnotation;
import dev.engine.core.mod.ModContainer;
import dev.engine.core.mod.ModFileScanData;
import dev.engine.core.setup.Entrypoint;
import dev.engine.core.setup.ModLanguageProvider;
import dev.engine.core.util.issue.IssueReporter;
import dev.engine.core.util.reflect.instantiator.Instantiator;
import dev.engine.eml.EmlService;
import dev.engine.eml.ModEntrypoint;
import dev.engine.eml.ModEventListener;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * The java language provider for EML.
 *
 * @author SCsupercraft
 */
final class JavaLanguageProvider implements ModLanguageProvider {
    private final EmlSetupService eml;

    public JavaLanguageProvider(EmlSetupService eml) {
        this.eml = eml;
    }

    @Override
    public @NotNull ResourceLocation getName() {
        return ResourceLocation.fromNamespaceAndPath(ModInfo.MOD_ID, "java");
    }

    @Override
    public @NotNull String getVersion() {
        return "1";
    }

    @Override
    public @NotNull List<Entrypoint> findEntrypoints(ModContainer container, ModFileScanData scanData, IssueReporter reporter) throws Throwable {
        List<Entrypoint> entrypoints = new ArrayList<>();
        List<EntrypointInfo> entrypointInfos = new ArrayList<>();

        for (ModFileScanData.AnnotationInfo info : scanData.getAnnotatedBy(ModEntrypoint.class).toList()) {
            ModAnnotation modAnnotation = info.annotation();
            ModEntrypoint mod = modAnnotation.loadAnnotation(ModEntrypoint.class);

            if (eml.validateRequirements(mod.dependencies(), reporter))
                continue;

            String className = info.annotatedType().getClassName();
            entrypointInfos.add(new EntrypointInfo(
                    new Entrypoint(container, mod.env(), className,
                            () -> instantiate(container, className)),
                    mod.dependencies().length, mod.priority()
            ));
        }
        EntrypointInfo.sortAndMove(entrypointInfos, entrypoints);

        for (ModFileScanData.AnnotationInfo info : scanData.getAnnotatedBy(ModEventListener.class).toList()) {
            ModAnnotation modAnnotation = info.annotation();
            ModEventListener mod = modAnnotation.loadAnnotation(ModEventListener.class);

            if (eml.validateRequirements(mod.dependencies(), reporter))
                continue;

            String className = info.annotatedType().getClassName();
            entrypointInfos.add(new EntrypointInfo(
                    new Entrypoint(container, mod.env(), className,
                            () -> loadEventListener(container, className)),
                    mod.dependencies().length, mod.priority()
            ));
        }
        EntrypointInfo.sortAndMove(entrypointInfos, entrypoints);

        return entrypoints;
    }

    private void loadEventListener(ModContainer container, String className) throws Throwable {
        Class<?> clazz = Class.forName(className);
        Map<IEventBus, List<Method>> map = new IdentityHashMap<>();

        for (Method method : clazz.getDeclaredMethods()) {
            if (!method.isAnnotationPresent(SubscribeEvent.class)) {
                continue;
            }

            if (!Modifier.isStatic(method.getModifiers())) {
                throw new IllegalStateException("Method " + method
                        + " annotated with @SubscribeEvent is not static");
            }

            if (method.getParameterCount() != 1 || !Event.class.isAssignableFrom(method.getParameterTypes()[0])) {
                throw new IllegalStateException("Method " + method
                        + " annotated with @SubscribeEvent must have only one parameter that is an Event subtype");
            }

            Class<?> eventType = method.getParameterTypes()[0];
            IEventBus bus = findEventBus(eventType, container);

            if (bus == null) {
                ModInfo.LOGGER.warn("Failed to register event listener of type '{}', unable to find a supported event bus. ({}#{})",
                        eventType.getSimpleName(), className, method.getName());
                continue;
            }

            map.computeIfAbsent(bus, unused -> new ArrayList<>()).add(method);
        }

        if (map.size() == 1) {
            // Register class
            map.keySet().iterator().next().register(clazz);
        } else {
            // Register methods
            map.forEach((bus, methods) ->
                    methods.forEach(bus::register));
        }
    }

    private @Nullable IEventBus findEventBus(Class<?> eventType, ModContainer container) {
        for (EmlService service : eml.services) {
            IEventBus bus = service.findEventBus(eventType, container);
            if (bus != null) return bus;
        }
        return null;
    }

    private void instantiate(ModContainer container, String className) throws Throwable {
        Class<?> clazz = Class.forName(className);

        Instantiator.Builder builder = Instantiator.withParameters();
        for (EmlService service : eml.services) {
            service.createInstantiator(builder, container.getFile(), container);
        }

        builder.strict(true).build().instantiate(clazz);
    }
}
