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
package dev.engine.core.util.issue;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import dev.engine.core.util.issue.Issue.Severity;
import dev.engine.core.util.reflect.Types;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * A container exception representing one or more {@linkplain Issue issues}.
 * <p>
 * This exception aggregates multiple issues
 * and produces a formatted summary when {@link #getMessage()} is called.
 * <p>
 * The exception has no cause and no stack trace by default, making it
 * lightweight and suitable for validation or batch-processing workflows.
 */
@ApiStatus.AvailableSince("1.0.0")
public final class IssueReport extends RuntimeException implements Iterable<Issue> {
    /** The issues within this report. */
    private final List<Issue> issues;

    /**
     * {@return the matching issues within the list}
     * @param issues   the list of issues
     * @param severity the severity of the issues to match
     */
    public static @NotNull List<Issue> getIssues(@NotNull List<Issue> issues, @NotNull Severity severity) {
        return issues.stream().filter(i -> i.getSeverity() == severity).toList();
    }

    /**
     * Checks if there are any matching issues within the list.
     *
     * @param issues   the list of issues
     * @param severity the severity of the issues to match
     * @return {@code true} if there are any matching issues,
     *         {@code false} otherwise
     */
    public static boolean hasIssues(@NotNull List<Issue> issues, @NotNull Severity severity) {
        return issues.stream().anyMatch(i -> i.getSeverity() == severity);
    }

    /**
     * Checks if there are any meaningful issues within the list.
     * <p>
     * A meaningful issue is an issue with a severity
     * of {@linkplain Severity#WARNING warning} or higher.
     *
     * @param issues the list of issues
     * @return {@code true} if there are any meaningful issues,
     *         {@code false} otherwise
     */
    public static boolean hasMeaningfulIssues(@NotNull List<Issue> issues) {
        return issues.stream().anyMatch(i -> i.getSeverity() != Severity.QUIET);
    }

    /**
     * {@return the severity of the issues}
     * @param issues the issues
     */
    public static @NotNull Severity getSeverity(@NotNull List<Issue> issues) {
        Severity highest = Severity.QUIET;
        for (Issue issue : issues) {
            Severity severity = issue.getSeverity();

            if (severity.higherThan(highest))
                highest = severity;
        }
        return highest;
    }

    /**
     * Creates a report containing the provided issues.
     *
     * @param issues the issues to include in the report
     */
    public IssueReport(@NotNull Issue @NotNull ... issues) {
        this(Arrays.asList(issues));
    }

    /**
     * Creates a report containing the provided list of issues.
     *
     * @param issues the issues to include in the report
     */
    public IssueReport(@NotNull List<Issue> issues) {
        super(null, null, true, false);
        this.issues = List.copyOf(issues);
    }

    @Override
    public @NotNull Iterator<Issue> iterator() {
        return issues.iterator();
    }

    /**
     * {@return the severity of this report}
     */
    public @NotNull Severity getSeverity() {
        return getSeverity(issues);
    }

    /**
     * {@return the issues within this report}
     */
    public @NotNull List<Issue> getIssues() {
        return issues;
    }

    /**
     * {@return the matching issues within this report}
     * @param severity the severity of the issues to match
     */
    public @NotNull List<Issue> getIssues(@NotNull Severity severity) {
        return getIssues(issues, severity);
    }

    /**
     * Checks if there are any issues within this report.
     *
     * @return {@code true} if there are any issues,
     *         {@code false} otherwise
     */
    public boolean hasIssues() {
        return !issues.isEmpty();
    }

    /**
     * Checks if there are any matching issues within this report.
     *
     * @param severity the severity of the issues to match
     * @return {@code true} if there are any matching issues,
     *         {@code false} otherwise
     */
    public boolean hasIssues(@NotNull Severity severity) {
        return hasIssues(issues, severity);
    }

    /**
     * Checks if there are any meaningful issues within this report.
     * <p>
     * A meaningful issue is an issue with a severity
     * of {@linkplain Severity#WARNING warning} or higher.
     *
     * @return {@code true} if there are any meaningful issues,
     *         {@code false} otherwise
     */
    public boolean hasMeaningfulIssues() {
        return hasMeaningfulIssues(issues);
    }

    @Override
    public @NotNull String getMessage() {
        if (issues.isEmpty())
            return "No issues";

        StringBuilder result = new StringBuilder();
        List<Issue> errors = getIssues(Severity.ERROR);
        if (!errors.isEmpty()) {
            result.append("\nErrors encountered:");
            for (Issue error : errors) {
                appendIssue(error, result);
            }
        }
        List<Issue> warnings = getIssues(Severity.WARNING);
        if (!warnings.isEmpty()) {
            result.append("\nWarnings encountered:");
            for (Issue warning : warnings) {
                appendIssue(warning, result);
            }
        }
        List<Issue> quiet = getIssues(Severity.QUIET);
        if (!quiet.isEmpty()) {
            result.append("\nQuiet warnings encountered:");
            for (Issue warning : quiet) {
                appendIssue(warning, result);
            }
        }
        return result.toString();
    }

    private void appendIssue(@NotNull Issue issue, @NotNull StringBuilder result) {
        result.append("\n\t- ").append(issue.getDisplayMessage()
                .replace("\n", "\n\t  "));

        Map<Issue.Property<?>, Object> propertyMap = issue.getPropertyMap();
        if (!propertyMap.isEmpty()) {
            result.append("\n\t   Properties:");
            propertyMap
                    .entrySet()
                    .stream()
                    .map(e ->
                            e.getKey().getName() + ": "
                                    + e.getKey().display(Types.cast(e.getValue())))
                    .forEach(s -> result.append("\n\t  ").append(s
                            .replace("\n", "\n\t  ")));
        }

        Throwable cause = issue.getCause();
        if (cause != null) {
            StringWriter sw = new StringWriter();
            cause.printStackTrace(new PrintWriter(sw));

            result.append("\n\t   Caused By:\n\t  ").append(sw.toString()
                    .replace("\n", "\n\t  "));
        }
    }

    /**
     * Throws this report if any issues have the same
     * or a higher severity than provided.
     *
     * @param severity the severity of the issues to match
     */
    public void tryThrow(@NotNull Severity severity) {
        if (issues.stream().anyMatch(i -> i.getSeverity().higherThan(severity)))
            throw this;
    }

    /**
     * Throws this report if there are any issues.
     */
    public void tryThrow() {
        if (hasIssues())
            throw this;
    }
}
