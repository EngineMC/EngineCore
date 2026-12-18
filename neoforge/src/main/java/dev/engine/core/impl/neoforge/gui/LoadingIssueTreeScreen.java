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
package dev.engine.core.impl.neoforge.gui;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.i18n.FMLTranslations;
import net.neoforged.neoforge.client.gui.widget.ExtendedButton;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.engine.core.ModInfo;
import dev.engine.core.util.issue.Issue;
import dev.engine.core.util.issue.IssueReport;

import java.nio.file.Path;
import java.util.List;

/**
 * A custom loading error screen that replaces NeoForge's implementation.
 *
 * @author SCsupercraft
 */
@OnlyIn(Dist.CLIENT)
@SuppressWarnings("UnstableApiUsage")
@ApiStatus.Internal
public class LoadingIssueTreeScreen extends Screen {
    private final @NotNull HeaderAndFooterLayout layout;
    private final @NotNull List<Issue> issues;
    private final @NotNull Path modsDir;
    private final @NotNull Path logFile;
    private final @Nullable Path dumpedLocation;
    private final @NotNull Runnable nextScreenTask;
    private IssueTreeWidget tree;

    /**
     * Creates a new loading issue screen.
     *
     * @param issues         the issues
     * @param modsDir        the path to the mod directory
     * @param logFile        the path to the log file
     * @param dumpedLocation the path to the crash report
     * @param nextScreenTask the task to open the next screen
     */
    public LoadingIssueTreeScreen(
            @NotNull List<Issue> issues,
            @NotNull Path modsDir,
            @NotNull Path logFile,
            @Nullable Path dumpedLocation,
            @NotNull Runnable nextScreenTask
    ) {
        super(Component.literal("Loading Issues"));
        this.layout = new HeaderAndFooterLayout(this, 20, 70);
        this.issues = issues;
        this.modsDir = modsDir;
        this.logFile = logFile;
        this.dumpedLocation = dumpedLocation;
        this.nextScreenTask = nextScreenTask;
    }

    @Override
    protected void init() {
        this.layout.addTitleHeader(this.title, this.font);
        this.tree = this.layout.addToContents(new IssueTreeWidget(issues, font, width - 8, height - 100));

        GridLayout footer = this.layout.addToFooter(new GridLayout());
        footer.spacing(5);

        boolean flag = !IssueReport.hasIssues(issues, Issue.Severity.ERROR);
        if (flag) {
            footer.addChild(new ExtendedButton(
                    0,
                    0,
                    this.width / 2 - 55,
                    20,
                    Component.literal(FMLTranslations.parseMessage("fml.button.continue.launch")),
                    b -> this.nextScreenTask.run()
            ), 0, 0);
        } else {
            footer.addChild(new ExtendedButton(
                    0,
                    0,
                    this.width / 2 - 55,
                    20,
                    Component.literal(FMLTranslations.parseMessage("fml.button.open.mods.folder")),
                    b -> Util.getPlatform().openFile(modsDir.toFile())
            ), 0, 0);
        }
        footer.addChild(new ExtendedButton(
                0,
                0,
                this.width / 2 - 55,
                20,
                Component.translatable("menu.quit"),
                b -> this.minecraft.stop()
        ), 0, 1);

        if (flag) {
            footer.addChild(new ExtendedButton(
                    0,
                    0,
                    this.width / 2 - 55,
                    20,
                    Component.literal(FMLTranslations.parseMessage("fml.button.open.mods.folder")),
                    b -> Util.getPlatform().openFile(modsDir.toFile())
            ), 1, 0);
        } else {
            footer.addChild(new ExtendedButton(
                    0,
                    0,
                    this.width / 2 - 55,
                    20,
                    Component.literal(FMLTranslations.parseMessage("fml.button.open.crashreport")),
                    b -> Util.getPlatform().openFile(dumpedLocation.toFile())
            ), 1, 0);
        }

        footer.addChild(new ExtendedButton(
                0,
                0,
                this.width / 2 - 55,
                20,
                Component.literal(FMLTranslations.parseMessage("fml.button.open.log")),
                b -> Util.getPlatform().openFile(logFile.toFile())
        ), 1, 1);

        footer.addChild(new StringWidget(Component.literal(ModInfo.MOD_NAME + " v" + ModInfo.VERSION), font).alignCenter(),
                2, 0, 1, 2, LayoutSettings.defaults().alignHorizontallyCenter());

        this.layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
    }

    @Override
    protected void repositionElements() {
        this.tree.setWidth(width - 8);
        this.tree.setHeight(height - 110);
        this.layout.arrangeElements();
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fillGradient(0, 0, this.width, this.height, -12574688, -11530224);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
