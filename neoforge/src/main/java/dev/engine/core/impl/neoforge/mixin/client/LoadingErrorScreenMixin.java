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
package dev.engine.core.impl.neoforge.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModLoadingIssue;
import net.neoforged.fml.i18n.FMLTranslations;
import net.neoforged.neoforge.client.gui.LoadingErrorScreen;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.engine.core.impl.neoforge.gui.LoadingIssueTreeScreen;
import dev.engine.core.impl.setup.neoforge.EarlySetupImpl;
import dev.engine.core.impl.setup.neoforge.NeoForgeModFileInfo;
import dev.engine.core.setup.LoadingModList;
import dev.engine.core.util.issue.Issue;
import dev.engine.core.util.issue.IssueProperties;
import dev.engine.core.util.issue.IssueReport;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * A mixin for replacing NeoForge's loading error screen.
 *
 * @author SCsupercraft
 */
@SuppressWarnings("UnstableApiUsage")
@Mixin(LoadingErrorScreen.class)
@ApiStatus.Internal
public class LoadingErrorScreenMixin {
    @Shadow @Final
    private @Nullable Path dumpedLocation;
    @Shadow @Final
    private Runnable nextScreenTask;
    @Shadow @Final
    private Path modsDir;
    @Shadow @Final
    private Path logFile;
    @Unique
    private Screen engine$screen;

    private LoadingErrorScreenMixin() {}

    /**
     * Creates the new issue screen using
     * the parameters passed the original.
     *
     * @param issues         the mod loading issues
     * @param dumpedLocation the path of the crash report
     * @param nextScreenTask the task to open the next screen
     * @param ci             the callback info
     */
    @Inject(method = "<init>", at = @At("TAIL"))
    public void init(List<ModLoadingIssue> issues, File dumpedLocation, Runnable nextScreenTask, CallbackInfo ci) {
        this.engine$screen = new LoadingIssueTreeScreen(
                issues.stream().mapMulti(this::engine$toIssue).toList(),
                this.modsDir,
                this.logFile,
                this.dumpedLocation,
                this.nextScreenTask
        );
    }

    /**
     * Opens the replacement screen.
     *
     * @param ci the callback info.
     */
    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    public void openScreen(CallbackInfo ci) {
        ci.cancel();
        Minecraft.getInstance().setScreen(this.engine$screen);
    }

    /**
     * Converts the {@link ModLoadingIssue} to
     * our own {@link Issue} implementation.
     *
     * @param issue         the mod loading issue
     * @param issueConsumer the issue consumer
     */
    @Unique
    private void engine$toIssue(ModLoadingIssue issue, Consumer<Issue> issueConsumer) {
        if (Objects.equals(issue.translationKey(), EarlySetupImpl.ISSUE_KEY)) {
            Objects.requireNonNull((IssueReport) issue.cause()).getIssues().forEach(issueConsumer);
            return;
        }

        Issue.Builder builder = Issue.builder();

        builder.message(FMLTranslations.translateIssue(issue));
        builder.severity(issue.severity() == ModLoadingIssue.Severity.ERROR
                ? Issue.Severity.ERROR : Issue.Severity.WARNING);
        builder.cause(issue.cause());

        if (issue.affectedMod() != null)
            builder.property(IssueProperties.MOD, LoadingModList.get()
                    .getMod(issue.affectedMod().getModId())
                    .orElse(null));

        if (issue.affectedModFile() != null)
            builder.property(IssueProperties.MOD_FILE, LoadingModList.get()
                    .getModFiles()
                    .stream()
                    .filter(file -> ((NeoForgeModFileInfo) file).getNeoForge() == issue.affectedModFile())
                    .findFirst()
                    .orElse(null));

        builder.property(IssueProperties.PATH, issue.affectedPath());
        issueConsumer.accept(builder.build());
    }
}
