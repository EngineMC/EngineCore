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

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * An interface that issues can be reported to.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public interface IssueReporter extends AutoCloseable {
    /**
     * Creates a new issue reporter that throws any
     * reported issues once closed.
     *
     * @return the reporter
     */
    static @NotNull IssueReporter throwing() {
        return throwing(ContinuePolicy.NEVER);
    }

    /**
     * Creates a new issue reporter that throws any
     * reported issues once closed.
     *
     * @param policy the continue policy
     * @return the reporter
     */
    static @NotNull IssueReporter throwing(@NotNull IContinuePolicy policy) {
        return new BaseIssueReporter(policy) {
            @Override
            public void close() {
                if (!issues.isEmpty())
                    throw new IssueReport(issues);
            }
        };
    }

    /**
     * Creates a new issue reporter that logs any
     * reported issues once closed.
     *
     * @param logger the logger
     * @return the reporter
     */
    static @NotNull IssueReporter logging(@NotNull Logger logger) {
        return logging(logger, ContinuePolicy.NEVER);
    }

    /**
     * Creates a new issue reporter that logs any
     * reported issues once closed.
     *
     * @param logger the logger
     * @param policy the continue policy
     * @return the reporter
     */
    static @NotNull IssueReporter logging(@NotNull Logger logger, @NotNull IContinuePolicy policy) {
        return logging(null, logger, policy);
    }

    /**
     * Creates a new issue reporter that logs any
     * reported issues once closed.
     *
     * @param message the detail message
     * @param logger  the logger
     * @return the reporter
     */
    static @NotNull IssueReporter logging(@Nullable String message, @NotNull Logger logger) {
        return logging(message, logger, ContinuePolicy.NEVER);
    }

    /**
     * Creates a new issue reporter that logs any
     * reported issues once closed.
     *
     * @param message the detail message
     * @param logger  the logger
     * @param policy  the continue policy
     * @return the reporter
     */
    static @NotNull IssueReporter logging(@Nullable String message, @NotNull Logger logger, @NotNull IContinuePolicy policy) {
        Objects.requireNonNull(logger, "logger cannot be null");

        return new BaseIssueReporter(policy) {
            @Override
            public void close() {
                if (issues.isEmpty())
                    return;
                IssueReport report = new IssueReport(issues);

                logger.atLevel(switch (report.getSeverity()) {
                    case QUIET -> Level.INFO;
                    case WARNING -> Level.WARN;
                    case ERROR -> Level.ERROR;
                }).withThrowable(report)
                        .log(message != null ? message : Issue.NO_MESSAGE);
            }
        };
    }

    /**
     * Creates a new issue reporter that reports any
     * reported issues to another reporter once closed.
     *
     * @param reporter the issue reporter
     * @return the reporter
     */
    static @NotNull IssueReporter reporting(@NotNull IssueReporter reporter) {
        return reporting(reporter, reporter.getPolicy());
    }

    /**
     * Creates a new issue reporter that reports any
     * reported issues to another reporter once closed.
     *
     * @param reporter the issue reporter
     * @param policy   the continue policy
     * @return the reporter
     */
    static @NotNull IssueReporter reporting(@NotNull IssueReporter reporter, @NotNull IContinuePolicy policy) {
        Objects.requireNonNull(reporter);

        return new BaseIssueReporter(policy) {
            @Override
            public void close() {
                issues.forEach(reporter::report);
            }
        };
    }

    /**
     * Creates a new issue reporter that reports any
     * reported issues to another reporter once closed.
     *
     * @param message  the detail message
     * @param reporter the issue reporter
     * @return the reporter
     */
    static @NotNull IssueReporter reporting(@NotNull String message, @NotNull IssueReporter reporter) {
        return reporting(message, reporter, reporter.getPolicy());
    }

    /**
     * Creates a new issue reporter that reports any
     * reported issues to another reporter once closed.
     *
     * @param message  the detail message
     * @param reporter the issue reporter
     * @param policy   the continue policy
     * @return the reporter
     */
    static @NotNull IssueReporter reporting(@NotNull String message, @NotNull IssueReporter reporter, @NotNull IContinuePolicy policy) {
        Objects.requireNonNull(message);
        Objects.requireNonNull(reporter);

        return new BaseIssueReporter(policy) {
            @Override
            public void close() {
                if (issues.isEmpty())
                    return;

                IssueReport report = new IssueReport(issues);
                reporter.reportIssue(report.getSeverity(), message, report);
            }
        };
    }

    /**
     * {@return the continue policy}
     */
    @NotNull IContinuePolicy getPolicy();

    /**
     * Checks whether any operations should be allowed to continue.
     *
     * @return {@code true} if the operation should continue,
     *         {@code false} otherwise
     */
    boolean shouldContinue();

    /**
     * Checks whether any issues have been reported.
     *
     * @return {@code true} if any issues have been reported,
     *         {@code false} otherwise
     */
    boolean hasIssues();

    /**
     * Creates a new issue builder.
     *
     * @return the issue builder
     */
    @NotNull Issue.Builder builder();

    /**
     * Pushes the given property onto this
     * reporter's context stack.
     *
     * @param property the property
     * @param value    the value
     * @param <V>      the type of property
     */
    <V> void push(@NotNull Issue.Property<V> property, @Nullable V value);

    /**
     * Removes the property on the top of this
     * reporter's context stack.
     */
    void pop();

    /**
     * Reports the given issue.
     *
     * @param issue the issue to report
     */
    void report(@NotNull Issue issue);

    /**
     * Reports the given issue.
     *
     * @param consumer the consumer
     */
    default void report(@NotNull Consumer<Issue.@NotNull Builder> consumer) {
        Issue.Builder builder = builder();
        consumer.accept(builder);
        report(builder.build());
    }

    /**
     * Reports each issue individually.
     *
     * @param issues the issues to report
     * @see #report(Issue)
     */
    default void reportAll(@NotNull Iterable<Issue> issues) {
        for (Issue issue : issues) {
            report(issue);
        }
    }

    /**
     * Reports a new issue.
     *
     * @param severity the severity of the issue
     * @param message  the detail message
     * @param cause    the cause
     */
    default void reportIssue(Issue.@NotNull Severity severity, @Nullable String message, @Nullable Throwable cause) {
        report(builder().severity(severity).message(message).cause(cause).build());
    }

    /**
     * Reports a new issue without a cause.
     *
     * @param severity the severity of the issue
     * @param message  the detail message
     */
    default void reportIssue(Issue.@NotNull Severity severity, @Nullable String message) {
        reportIssue(severity, message, null);
    }

    /**
     * Reports a new issue without a detail message.
     *
     * @param severity the severity of the issue
     * @param cause    the cause
     */
    default void reportIssue(Issue.@NotNull Severity severity, @Nullable Throwable cause) {
        reportIssue(severity, null, cause);
    }

    /**
     * Reports a new issue with the {@linkplain Issue.Severity#ERROR error} severity.
     *
     * @param message the detail message
     * @param cause   the cause
     */
    default void reportError(@Nullable String message, @Nullable Throwable cause) {
        reportIssue(Issue.Severity.ERROR, message, cause);
    }

    /**
     * Reports a new issue with the {@linkplain Issue.Severity#ERROR error} severity,
     * but without a cause.
     *
     * @param message the detail message
     */
    default void reportError(@Nullable String message) {
        reportError(message, null);
    }

    /**
     * Reports a new issue with the {@linkplain Issue.Severity#ERROR error} severity,
     * but without a message.
     *
     * @param cause the cause
     */
    default void reportError(@Nullable Throwable cause) {
        reportError(null, cause);
    }

    /**
     * Reports a new issue with the {@linkplain Issue.Severity#WARNING warning} severity.
     *
     * @param message the detail message
     * @param cause   the cause
     */
    default void reportWarning(@Nullable String message, @Nullable Throwable cause) {
        reportIssue(Issue.Severity.WARNING, message, cause);
    }

    /**
     * Reports a new issue with the {@linkplain Issue.Severity#WARNING warning} severity,
     * but without a cause.
     *
     * @param message the detail message
     */
    default void reportWarning(@Nullable String message) {
        reportWarning(message, null);
    }

    /**
     * Reports a new issue with the {@linkplain Issue.Severity#WARNING warning} severity,
     * but without a message.
     *
     * @param cause the cause
     */
    default void reportWarning(@Nullable Throwable cause) {
        reportWarning(null, cause);
    }

    /**
     * Reports a new issue with the {@linkplain Issue.Severity#QUIET quiet} severity.
     *
     * @param message the detail message
     * @param cause   the cause
     */
    default void reportQuiet(@Nullable String message, @Nullable Throwable cause) {
        reportIssue(Issue.Severity.QUIET, message, cause);
    }

    /**
     * Reports a new issue with the {@linkplain Issue.Severity#QUIET quiet} severity,
     * but without a cause.
     *
     * @param message the detail message
     */
    default void reportQuiet(@Nullable String message) {
        reportQuiet(message, null);
    }

    /**
     * Reports a new issue with the {@linkplain Issue.Severity#QUIET quiet} severity,
     * but without a message.
     *
     * @param cause the cause
     */
    default void reportQuiet(@Nullable Throwable cause) {
        reportQuiet(null, cause);
    }

    /**
     * Closes this issue reporter.
     * <p>
     * This could perform a variety of operations,
     * such as logging or throwing any reported issues.
     */
    @Override
    void close();
}
