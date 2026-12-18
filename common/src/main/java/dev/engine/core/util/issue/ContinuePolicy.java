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

import java.util.List;

/**
 * An enum containing pre-made continue policies.
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public enum ContinuePolicy implements IContinuePolicy {
    /**
     * Never continue.
     */
    NEVER,
    /**
     * Don't continue if any errors are present.
     */
    ALLOW_WARNINGS,
    /**
     * Don't continue if any errors or warnings are present.
     */
    ALLOW_QUIET;

    @Override
    public boolean shouldContinue(List<Issue> currentIssues) {
        if (currentIssues.isEmpty())
            return true;

        return switch (this) {
            case NEVER -> false;
            case ALLOW_WARNINGS -> !IssueReport.hasIssues(currentIssues, Issue.Severity.ERROR);
            case ALLOW_QUIET -> !IssueReport.hasMeaningfulIssues(currentIssues);
        };
    }
}
