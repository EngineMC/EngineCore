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
package dev.engine.core.event;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import dev.engine.bus.api.Event;
import dev.engine.bus.api.EventPriority;
import dev.engine.core.ModInfo;
import dev.engine.core.mod.ModContainer;
import dev.engine.core.mod.ModList;
import dev.engine.core.util.issue.IssueReport;
import dev.engine.core.util.issue.IssueReporter;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;


/**
 * A utility class for posting {@linkplain IModBusEvent mod events}.
 *
 * @see IModBusEvent
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public final class ModEvents {
    private ModEvents() {}

    /**
     * Posts an event generator to each mod.
     *
     * @param generator the generator
     * @param reporter  the issue reporter
     * @param <T>       the type of event
     */
    public static <T extends Event & IModBusEvent> void postGenerator(@NotNull Function<ModContainer, T> generator, @NotNull IssueReporter reporter) {
        if (!reporter.shouldContinue()) {
            ModInfo.LOGGER.error("Rejected event generator due to prior issues.");
            return;
        }

        // Apply the generator.
        List<Map.Entry<ModContainer, T>> events = ModList.get()
                .getMods()
                .stream()
                .map(mc -> Map.entry(mc, generator.apply(mc)))
                .toList();

        // Post the events to each mod.
        try {
            for (EventPriority phase: EventPriority.values()) {
                for (Map.Entry<ModContainer, T> entry: events) {
                    entry.getKey().acceptEvent(phase, entry.getValue());
                }
            }
        } catch (IssueReport report) {
            reporter.reportAll(report);
        }
    }

    /**
     * Posts an event to each mod.
     *
     * @param event    the event
     * @param reporter the issue reporter
     * @param <T>      the type of event
     * @see #postAndReturn(Event, IssueReporter)
     */
    public static <T extends Event & IModBusEvent> void post(@NotNull T event, @NotNull IssueReporter reporter) {
        if (!reporter.shouldContinue()) {
            ModInfo.LOGGER.error("Rejected event {} due to prior issues.", event.getClass().getName());
            return;
        }

        // Post the event to each mod.
        Collection<ModContainer> mods = ModList.get().getMods();
        try {
            for (EventPriority phase: EventPriority.values()) {
                mods.forEach(mc -> mc.acceptEvent(phase, event));
            }
        } catch (IssueReport report) {
            reporter.reportAll(report);
        }
    }

    /**
     * Posts an event to each mod before returning the provided event.
     *
     * @param event    the event
     * @param reporter the issue reporter
     * @param <T>      the type of event
     * @return the provided event
     * @see #post(Event, IssueReporter)
     */
    @Contract("_,_ -> param1")
    public static <T extends Event & IModBusEvent> T postAndReturn(@NotNull T event, @NotNull IssueReporter reporter) {
        post(event, reporter);
        return event;
    }
}
