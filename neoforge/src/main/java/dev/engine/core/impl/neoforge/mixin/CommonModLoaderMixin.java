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
package dev.engine.core.impl.neoforge.mixin;

import net.neoforged.fml.ModLoader;
import net.neoforged.fml.ModWorkManager;
import net.neoforged.neoforge.internal.CommonModLoader;
import org.jetbrains.annotations.ApiStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.engine.core.ModInfo;
import dev.engine.core.impl.setup.neoforge.CommonSetupImpl;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * A mixin on the common mod loader to run
 * pre-mod-loading tasks and fire events.
 *
 * @author SCsupercraft
 */
// This could be dangerous, don't do this yourself
// unless you know what you are doing!!!
@SuppressWarnings("UnstableApiUsage")
@Mixin(CommonModLoader.class)
@ApiStatus.Internal
public class CommonModLoaderMixin {
    private CommonModLoaderMixin() {}

    @Unique
    private static void engine$callSetup() {
        // We do this here since the method will throw
        // if not called by the CommonModLoader.
        CommonSetupImpl.run();
    }

    @Inject(method = "begin", at = @At("HEAD"))
    private static void onBegin(Runnable periodicTask, boolean datagen, CallbackInfo ci) {
        ModLoader.waitForTask("[" + ModInfo.MOD_NAME + "] Initializing", periodicTask,
                CompletableFuture.runAsync(CommonModLoaderMixin::engine$callSetup, ModWorkManager.syncExecutor()));

        CommonSetupImpl.preModLoading();
    }

    @Inject(method = "load", at = @At("HEAD"))
    private static void afterModsInitialized(Executor syncExecutor, Executor parallelExecutor, CallbackInfo ci) {
        // Runs before NeoForge's common and sided setup events,
        // this allows for loading configuration files before these events fire.
        CommonSetupImpl.postModInitialization();
    }

    @Inject(method = "finish", at = @At(value = "INVOKE", shift = At.Shift.AFTER, ordinal = 2, target = "Lnet/neoforged/fml/ModLoader;dispatchParallelEvent(Ljava/lang/String;Ljava/util/concurrent/Executor;Ljava/util/concurrent/Executor;Ljava/lang/Runnable;Ljava/util/function/BiFunction;)V"))
    private static void onFinish(Executor syncExecutor, Executor parallelExecutor, CallbackInfo ci) {
        // Post Mod Loading Hooks
        CommonSetupImpl.postModLoading();
    }
}
