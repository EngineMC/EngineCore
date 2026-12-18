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
package dev.engine.core.setup.fabric;

import net.fabricmc.loader.impl.FabricLoaderImpl;
import net.fabricmc.loader.impl.ModContainerImpl;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.impl.setup.fabric.CommonSetupImpl;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * A fabric entrypoint that allows for a custom implementation.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public abstract class CustomFabricEntrypoint extends FabricEntrypoint implements InvocationHandler {
    private final Map<Class<?>, Object> instanceMap = new HashMap<>();
    private final ModContainerImpl container;
    private final String definition;
    /** The proxy object. */
    @ApiStatus.Internal
    public final Object proxy;

    /**
     * Creates a new custom fabric entrypoint.
     *
     * @param modId      the id of the owning mod
     * @param definition the class name of the entrypoint
     */
    public CustomFabricEntrypoint(@NotNull String modId, @NotNull String definition) {
        this((ModContainerImpl) FabricLoaderImpl.INSTANCE.getModContainer(modId).orElseThrow(), definition);
    }

    /**
     * Creates a new custom fabric entrypoint.
     *
     * @param container  the owning mod
     * @param definition the class name of the entrypoint
     */
    public CustomFabricEntrypoint(@NotNull ModContainerImpl container, @NotNull String definition) {
        Class<?> entrypointInterface = CommonSetupImpl.<CommonSetupImpl>get().entrypointInterface;
        this.proxy = Proxy.newProxyInstance(
                entrypointInterface.getClassLoader(),
                new Class[]{ entrypointInterface },
                this
        );
        this.container = container;
        this.definition = definition;
    }

    @Override
    public final Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        String name = method.getName();
        switch (name) {
            case "getOrCreate" -> {
                return getOrCreate((Class<?>) args[0]);
            }
            case "isOptional" -> {
                return isOptional();
            }
            case "getModContainer" -> {
                return getModContainer();
            }
            case "getDefinition" -> {
                return getDefinition();
            }
            case "equals" -> {
                return this.equals(args[0]);
            }
            case "hashCode" -> {
                return this.hashCode();
            }
            case "toString" -> {
                return container.getMetadata().getId() + " " + definition;
            }
            default -> throw new NoSuchMethodException(name);
        }
    }

    @SuppressWarnings("unchecked")
    private synchronized <T> T getOrCreate(@NotNull Class<T> type) throws Exception {
        T ret = (T) instanceMap.get(type);

        if (ret == null) {
            ret = this.create(getModContainer(), getDefinition(), type);
            assert ret != null;

            T prev = (T) instanceMap.putIfAbsent(type, ret);
            if (prev != null) ret = prev;
        }

        return ret;
    }

    /**
     * Creates the entrypoint.
     *
     * @param mod        the owning mod
     * @param definition the class name of the entrypoint
     * @param type       the class representing the type of entrypoint being created
     * @param <T>        the type of entrypoint being created
     * @return the entrypoint
     * @throws Exception if something went wrong
     */
    protected abstract <T> T create(@NotNull ModContainerImpl mod, @NotNull String definition, @NotNull Class<T> type) throws Exception;

    @Override
    public final boolean isOptional() {
        return false;
    }

    @Override
    public final @NotNull ModContainerImpl getModContainer() {
        return container;
    }

    @Override
    public final @NotNull String getDefinition() {
        return definition;
    }
}
