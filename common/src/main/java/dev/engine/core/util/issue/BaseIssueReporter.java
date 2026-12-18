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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Stack;
import java.util.function.Consumer;

/**
 * The base {@linkplain IssueReporter issue reporter} implementation.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public abstract class BaseIssueReporter implements IssueReporter {
    private final Stack<Consumer<Issue.Builder>> contextStack = new Stack<>();
    private final IContinuePolicy policy;
    /** The current list of issues. */
    protected final List<Issue> issues = new ArrayList<>();

    /**
     * Creates a new issue reporter.
     *
     * @param policy the continue policy
     */
    public BaseIssueReporter(IContinuePolicy policy) {
        this.policy = Objects.requireNonNull(policy, "policy cannot be null");
    }

    /**
     * Creates a new issue reporter with
     * {@link ContinuePolicy#NEVER} as
     * the continue policy.
     */
    public BaseIssueReporter() {
        this(ContinuePolicy.NEVER);
    }

    @Override
    public final @NotNull IContinuePolicy getPolicy() {
        return policy;
    }

    @Override
    public final boolean shouldContinue() {
        return policy.shouldContinue(issues);
    }

    @Override
    public boolean hasIssues() {
        return !issues.isEmpty();
    }

    @Override
    public final @NotNull Issue.Builder builder() {
        Issue.Builder builder = Issue.builder();
        contextStack.forEach(consumer -> consumer.accept(builder));
        return builder;
    }

    @Override
    public final <V> void push(Issue.@NotNull Property<V> property, V value) {
        contextStack.push(builder -> builder.property(property, value));
    }

    @Override
    public final void pop() {
        contextStack.pop();
    }

    @Override
    public final void report(@NotNull Issue issue) {
        issues.add(issue);
    }
}
