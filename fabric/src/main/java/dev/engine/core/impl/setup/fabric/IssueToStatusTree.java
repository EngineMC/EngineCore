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

import net.fabricmc.loader.impl.FabricLoaderImpl;
import net.fabricmc.loader.impl.game.GameProvider;
import net.fabricmc.loader.impl.gui.FabricGuiEntry;
import net.fabricmc.loader.impl.gui.FabricStatusTree;
import net.fabricmc.loader.impl.gui.FabricStatusTree.FabricBasicButtonType;
import net.fabricmc.loader.impl.gui.FabricStatusTree.FabricStatusNode;
import net.fabricmc.loader.impl.gui.FabricStatusTree.FabricStatusTab;
import net.fabricmc.loader.impl.gui.FabricStatusTree.FabricTreeWarningLevel;
import net.fabricmc.loader.impl.util.Localization;
import net.fabricmc.loader.impl.util.log.Log;
import net.fabricmc.loader.impl.util.log.LogCategory;
import org.apache.logging.log4j.Level;

import dev.engine.core.ModInfo;
import dev.engine.core.util.issue.*;
import dev.engine.core.util.reflect.Types;

import java.awt.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static dev.engine.core.ModInfo.LOGGER;

/**
 * A class that converts issues into a status tree
 * which can be displayed to the end user.
 * <p>
 * The status tree can only be shown
 * <em>before</em> the game starts.
 *
 * @author SCsupercraft
 */
final class IssueToStatusTree {
    public static IssueReporter reporter() {
        return new BaseIssueReporter(ContinuePolicy.ALLOW_WARNINGS) {
            @Override
            public void close() {
                if (issues.isEmpty())
                    return;

                IssueReport report = new IssueReport(issues);
                if (!report.hasMeaningfulIssues())
                    LOGGER.info("A minor issue occurred", report);
                else display(report, !report.hasIssues(Issue.Severity.ERROR));
            }
        };
    }

    public static void display(IssueReport report, boolean canRecover) {
        LOGGER.info("An issue occurred, displaying error screen.");
        GameProvider provider = FabricLoaderImpl.INSTANCE.tryGetGameProvider();

        if (!GraphicsEnvironment.isHeadless() && (provider == null || provider.canOpenErrorGui())) {
            try {
                String title = ModInfo.MOD_NAME + " v" + ModInfo.VERSION ;
                FabricStatusTree tree = new FabricStatusTree(title, canRecover
                        ? "A recoverable issue occurred!"
                        : Localization.format("gui.error.header"));
                FabricStatusTab crashTab = tree.addTab(Localization.format("gui.tab.crash"));

                addReport(crashTab.node, report);

                tree.addButton(
                        canRecover
                                ? "Continue"
                                : Localization.format("gui.button.exit"),
                        FabricBasicButtonType.CLICK_ONCE
                ).makeClose();

                FabricGuiEntry.open(tree);
            } catch (Throwable e) {
                if (!canRecover)
                    Log.warn(LogCategory.GENERAL, "Failed to open the error gui!", e);
                else throw new RuntimeException("Failed to open the error gui!", e);
            }
        } else LOGGER.atLevel(canRecover ? Level.WARN : Level.ERROR)
                .withThrowable(report)
                .log("Unable to display the error screen");

        if (!canRecover)
            System.exit(1);
    }

    private static FabricStatusNode addChild(FabricStatusNode node, String message) throws Throwable {
        Class<?> clazz = FabricStatusNode.class;
        Method method = clazz.getDeclaredMethod("addChild", String.class);
        method.setAccessible(true);

        FabricStatusNode child = Types.cast(method.invoke(node, message));
        child.expandByDefault = true;
        return child;
    }

    // Uses reflection to avoid overwriting the parent's warning level.
    private static void setWarningLevel(FabricStatusNode node, FabricTreeWarningLevel level) throws Throwable {
        Class<?> clazz = FabricStatusNode.class;
        Field field = clazz.getDeclaredField("warningLevel");
        field.setAccessible(true);
        field.set(node, level);
    }

    private static void addReport(FabricStatusNode parent, IssueReport report) throws Throwable {
        for (Issue issue : report.getIssues()) {
            addIssue(parent, issue);
        }
    }

    private static void addIssue(FabricStatusNode parent, Issue issue) throws Throwable {
        FabricStatusNode node = addChild(parent, issue.getDisplayMessage());
        addProperties(node, issue.getPropertyMap());

        Throwable cause = issue.getCause();
        if (cause != null) {
            if (cause instanceof IssueReport report)
                addReport(node, report);
            else
                node.addException(cause);
        }

        setWarningLevel(node, warningLevel(issue.getSeverity()));
    }

    private static <T> void addProperties(FabricStatusNode parent, Map<Issue.Property<?>, Object> properties) throws Throwable {
        for (Map.Entry<Issue.Property<?>, Object> entry : properties.entrySet()) {
            Issue.Property<?> property = entry.getKey();

            addChild(parent, property.getName() + ": "
                    + property.display(Types.cast(entry.getValue())));
        }
    }

    private static FabricTreeWarningLevel warningLevel(Issue.Severity severity) {
        return switch (severity) {
            case ERROR -> FabricTreeWarningLevel.ERROR;
            case WARNING -> FabricTreeWarningLevel.WARN;
            case QUIET -> FabricTreeWarningLevel.INFO;
        };
    }
}
