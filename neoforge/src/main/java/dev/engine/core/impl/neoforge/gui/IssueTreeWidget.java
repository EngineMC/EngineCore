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

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractScrollWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.engine.core.util.Color;
import dev.engine.core.util.issue.Issue;
import dev.engine.core.util.issue.IssueReport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A widget for rendering an issue tree.
 *
 * @author SCsupercraft
 */
@OnlyIn(Dist.CLIENT)
@ApiStatus.Internal
public class IssueTreeWidget extends AbstractScrollWidget {
    private static final int TOP_PADDING = 3;
    private static final int X_PADDING = 6;
    private final List<Entry> entries;
    private final Font font;
    private int currentY;

    /**
     * Creates a new issue tree widget.
     *
     * @param issues the issues
     * @param font   the font
     * @param width  the width
     * @param height the height
     */
    public IssueTreeWidget(@NotNull List<Issue> issues, @NotNull Font font, int width, int height) {
        super(0, 0, width, height, Component.literal("Issues"));
        this.font = font;
        this.entries = createEntries(issues, null);
    }

    private List<Entry> createEntries(@NotNull List<Issue> issues, @Nullable Entry parent) {
        List<Entry> list = new ArrayList<>();
        for (Issue issue : issues) {
            list.add(new Entry(issue, parent));
        }
        return list;
    }

    @Override
    protected int getInnerHeight() {
        int height = TOP_PADDING;
        for (Entry entry : entries) {
            height += entry.getTotalHeight();
        }
        return height;
    }

    @Override
    protected double scrollRate() {
        return 8;
    }

    @Override
    protected void renderContents(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        currentY = getY() + TOP_PADDING;
        renderEntries(graphics, entries);
    }

    private void renderEntries(@NotNull GuiGraphics graphics, @NotNull List<Entry> entries) {
        for (Entry entry : entries) {
            entry.renderContents(graphics);
        }
    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {

    }

    private class Entry {
        private final int depth;
        private final Component message;
        private final Issue.Severity severity;
        private final List<Entry> entries;

        private Entry(@NotNull Issue issue, @Nullable Entry parent) {
            this.depth = parent != null ? parent.depth + 1 : 1;
            this.message = Component.literal(issue.getDisplayMessage());
            this.severity = issue.getSeverity();

            Throwable cause = issue.getCause();
            this.entries = cause instanceof IssueReport report
                    ? createEntries(report.getIssues(), this)
                    : Collections.emptyList();
        }

        int getPadding() {
            return IssueTreeWidget.this.innerPadding();
        }

        int getXPadding() {
            return getPadding() + (X_PADDING * depth);
        }

        int getTotalPadding() {
            return IssueTreeWidget.this.totalInnerPadding();
        }

        int getXTotalPadding() {
            return IssueTreeWidget.this.totalInnerPadding() + (X_PADDING * depth);
        }

        int getHeight() {
            return getTotalPadding() + font.wordWrapHeight(message, getWidth() - getXTotalPadding());
        }

        int getTotalHeight() {
            int height = getHeight();
            for (Entry entry : entries) {
                height += entry.getTotalHeight();
            }
            return height;
        }

        void renderContents(@NotNull GuiGraphics graphics) {
            graphics.drawWordWrap(
                    font,
                    message,
                    getX() + getXPadding(),
                    currentY + getPadding(),
                    getWidth() - getXTotalPadding(),
                    Color.WHITE.getARGB()
            );
            graphics.vLine(
                    getX() + getXPadding() - X_PADDING,
                    currentY,
                    currentY + getTotalHeight(),
                    severity.color.getARGB()
            );
            currentY += getHeight();
            renderEntries(graphics, entries);
        }
    }
}
