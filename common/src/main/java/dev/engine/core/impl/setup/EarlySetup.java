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

import dev.architectury.injectables.annotations.ExpectPlatform;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.ModInfo;
import dev.engine.core.util.Trace;
import dev.engine.core.util.issue.IssueReporter;

import java.security.ProtectionDomain;

/**
 * The class responsible for running any common setup tasks
 * that run before the game starts.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public abstract class EarlySetup {
    /**
     * Checks if the method was not called by EngineCore.
     *
     * @param count the number of frames to move upward from the caller
     * @return {@code true} if not called by EngineCore,
     *         {@code false} otherwise
     */
    public static boolean isNotCore(int count) {
        ProtectionDomain domain = Trace.back(1 + count).getDeclaringClass().getProtectionDomain();
        return domain != EarlySetup.class.getProtectionDomain() && domain != get().getClass().getProtectionDomain();
    }

    /**
     * Asserts that the caller was called by EngineCore.
     *
     * @param count the number of frames to move upward from the caller
     */
    public static void assertCore(int count) {
        if (isNotCore(1 + count))
            throw new IllegalCallerException("This method can only be called by " + ModInfo.MOD_NAME);
    }

    /**
     * Asserts that the event bus was started by EngineCore.
     */
    public static void validateBusStartup() {
        if (isNotCore(2))
            throw new IllegalStateException("This event bus can only be started by " + ModInfo.MOD_NAME);
    }

    /**
     * Gets the current setup instance.
     *
     * @return the instance
     */
    @ExpectPlatform
    @Contract
    public static @NotNull EarlySetup get() {
        throw new AssertionError();
    }

    /**
     * Creates the early setup implementation.
     */
    protected EarlySetup() {}

    /**
     * {@return the issue reporter}
     */
    public abstract @NotNull IssueReporter reporter();

    /**
     * Creates the loading mod list.
     */
    public abstract void createLoadingModList();
}
