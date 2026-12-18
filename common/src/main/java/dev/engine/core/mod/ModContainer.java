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

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.engine.bus.api.BusBuilder;
import dev.engine.bus.api.Event;
import dev.engine.bus.api.EventPriority;
import dev.engine.bus.api.IEventBus;
import dev.engine.core.ModInfo;
import dev.engine.core.event.IModBusEvent;
import dev.engine.core.impl.setup.EarlySetup;
import dev.engine.core.util.issue.Issue;
import dev.engine.core.util.issue.IssueProperties;
import dev.engine.core.util.issue.IssueReport;
import dev.engine.core.util.reflect.Types;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * A mod container represents a mod.
 * <p>
 * It can be used to access its metadata, owning file,
 * extensions, or event bus.
 * <p>
 * Only available once the game starts.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public final class ModContainer {
    private final Map<Class<? extends IModExtension>, Supplier<?>> extensions = new IdentityHashMap<>();
    private final ModMetadata metadata;
    private final IEventBus modBus;

    /**
     * Creates a new mod container.
     *
     * @param metadata  the mod's metadata
     * @param hasModBus whether the mod needs an event bus
     */
    @ApiStatus.Internal
    public ModContainer(@NotNull ModMetadata metadata, boolean hasModBus) {
        EarlySetup.assertCore(1);
        this.metadata = metadata;
        this.modBus = hasModBus
                ? BusBuilder.builder()
                        .allowPerPhasePost()
                        .markerType(IModBusEvent.class)
                        .build()
                : null;
    }

    /**
     * {@return the metadata for this mod}
     */
    public @NotNull ModMetadata getMetadata() {
        return metadata;
    }

    /**
     * {@return the containing file}
     */
    public @NotNull ModFile getFile() {
        return metadata.getFileInfo().getFile();
    }

    /**
     * Gets an {@linkplain IModExtension extension} for this mod container.
     *
     * @param type the class representing the extension type
     * @param <T> the extension type
     * @return an optional containing the extension,
     *         or an empty optional if this container does not
     *         have an extension of this type
     */
    public <T extends IModExtension> @NotNull Optional<T> getExtension(@NotNull Class<T> type) {
        return Optional.ofNullable(Types.cast(extensions.getOrDefault(type, () -> null).get()));
    }

    /**
     * Adds an {@linkplain IModExtension extension} to the mod container.
     *
     * @param type      the class representing the extension type
     * @param extension the extension
     * @param <T>       the extension type
     */
    public <T extends IModExtension> void addExtension(@NotNull Class<T> type, @NotNull T extension) {
        extensions.put(type, () -> extension);
    }

    /**
     * Adds an {@linkplain IModExtension extension} to the mod container.
     *
     * @implNote the extension supplier is only ever evaluated if and when
     *           the extension is requested. It will be re-evaluated each time
     *           {@linkplain #getExtension(Class)} is called
     *
     * @param type      the class representing the extension type
     * @param extension the extension supplier
     * @param <T>       the extension type
     */
    public <T extends IModExtension> void addExtension(@NotNull Class<T> type, @NotNull Supplier<T> extension) {
        extensions.put(type, extension);
    }

    /**
     * {@return the event bus for this mod, if available}
     * <p>
     * Some mods may not have an event bus!<br>
     * For Fabric-like loaders, that is built-in mods,
     * like java.
     * <br>
     * For Forge-like loaders, that is determined by the
     * individual language loader.
     */
    public @Nullable IEventBus getEventBus() {
        return modBus;
    }

    /**
     * Accept an arbitrary event for processing by the mod. Posted to {@link #getEventBus()}.
     *
     * @param event the event to accept
     * @param <T>   the type of event
     */
    public <T extends Event & IModBusEvent> void acceptEvent(@NotNull T event) {
        IEventBus bus = getEventBus();
        if (bus == null) return;

        String modId = this.metadata.getModId();
        try {
            ModInfo.LOGGER.trace("Firing event for modid {} : {}", modId, event);
            bus.post(event);
            ModInfo.LOGGER.trace("Fired event for modid {} : {}", modId, event);
        } catch (Throwable t) {
            ModInfo.LOGGER.error("Caught exception during event {} dispatch for modid {}", event, modId, t);
            throw new IssueReport(Issue.builder()
                    .message("Encountered an error while dispatching the %s event",
                            event.getClass().getName())
                    .property(IssueProperties.MOD, this.getMetadata())
                    .cause(t)
                    .build()
            );
        }
    }

    /**
     * Accept an arbitrary event for processing by the mod. Posted to {@link #getEventBus()}.
     *
     * @param phase the phase to post to
     * @param event the event to accept
     * @param <T>   the type of event
     */
    public <T extends Event & IModBusEvent> void acceptEvent(@NotNull EventPriority phase, @NotNull T event) {
        IEventBus bus = getEventBus();
        if (bus == null) return;

        String modId = this.metadata.getModId();
        try {
            ModInfo.LOGGER.trace("Firing event for phase {} for modid {} : {}", phase, modId, event);
            bus.post(phase, event);
            ModInfo.LOGGER.trace("Fired event for phase {} for modid {} : {}", phase, modId, event);
        } catch (Throwable t) {
            ModInfo.LOGGER.error("Caught exception during event {} dispatch for modid {}", event, modId, t);
            throw new IssueReport(Issue.builder()
                    .message("Encountered an error while dispatching the %s event to %s",
                            event.getClass().getName(), metadata.getModId())
                    .property(IssueProperties.MOD, this.getMetadata())
                    .cause(t)
                    .build()
            );
        }
    }

    @Override
    public @NotNull String toString() {
        ModMetadata metadata = getMetadata();
        return metadata.getModId() + " " + metadata.getVersion();
    }
}
