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

import net.fabricmc.loader.impl.ModContainerImpl;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.setup.fabric.FabricEntrypoint;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * A class representing an entrypoint.
 * <p>
 * This uses reflection on an actual entrypoint from the Fabric Loader.
 *
 * @author SCsupercraft
 */
@ApiStatus.Internal
public final class ReflectiveFabricEntrypoint extends FabricEntrypoint {
    /**
     * The actual entrypoint.
     */
    public final Object delegate;

    ReflectiveFabricEntrypoint(@NotNull Object delegate) {
        this.delegate = delegate;
    }

    @Override
    public boolean isOptional() {
        try {
            Method method = delegate.getClass().getMethod("isOptional");
            method.setAccessible(true);
            return (boolean) method.invoke(delegate);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public @NotNull ModContainerImpl getModContainer() {
        try {
            Method method = delegate.getClass().getMethod("getModContainer");
            method.setAccessible(true);
            return (ModContainerImpl) method.invoke(delegate);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public @NotNull String getDefinition() {
        try {
            Method method = delegate.getClass().getMethod("getDefinition");
            method.setAccessible(true);
            return (String) method.invoke(delegate);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }
}
