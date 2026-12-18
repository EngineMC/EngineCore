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
package dev.engine.core.impl.transformer;

import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.transformer.throwables.MixinTransformerError;

import dev.engine.core.ModInfo;
import dev.engine.core.impl.setup.EarlySetup;
import dev.engine.core.mod.ModFileInfo;
import dev.engine.core.setup.LoadingModList;
import dev.engine.core.transformer.TransformerError;
import dev.engine.core.transformer.TransformerService;
import dev.engine.core.util.Services;
import dev.engine.core.util.issue.IssueProperties;
import dev.engine.core.util.issue.IssueReport;
import dev.engine.core.util.issue.IssueReporter;

import java.util.Comparator;
import java.util.List;

import static dev.engine.core.ModInfo.LOGGER;

/**
 * The transformer engine.
 *
 * @author SCsupercraft
 */
final class TransformerEngine {
    private final List<TransformerService> services = Services.loadServices(TransformerService.class)
            .sorted(Comparator.comparingInt(TransformerService::priority).reversed())
            .toList();

    /**
     * Creates the transformer engine.
     */
    public TransformerEngine() {
        MixinEnvironment environment = MixinEnvironment.getCurrentEnvironment();
        IssueReporter reporter = EarlySetup.get().reporter();

        try {
            for (ModFileInfo file : LoadingModList.get().getModFiles()) {
                reporter.push(IssueProperties.MOD_FILE, file);
                for (TransformerService service : services) {
                    service.prepareModFile(file, reporter);
                }
                reporter.pop();
            }
            for (TransformerService service : services) {
                reporter.push(IssueProperties.CLASS, Type.getType(service.getClass()));
                service.prepare(environment);
                reporter.pop();
            }
        } catch (IssueReport report) {
            reporter.reportAll(report);
        } catch (Throwable throwable) {
            reporter.reportError(throwable);
        } finally {
            reporter.close();
        }

        String separator = "-".repeat(16);
        StringBuilder sb = new StringBuilder()
                .append("Started the transformer with ")
                .append(services.size())
                .append(" transformer service(s)");

        if (!services.isEmpty()) {
            sb.append('\n').append(separator).append('\n');
            for (TransformerService service : services) {
                sb.append(service).append('\n');
            }
            sb.append(separator);
        }

        LOGGER.debug(sb.toString());
    }

    /**
     * Processes any transformations for this class.
     *
     * @param className the fully qualified name of the target class
     * @param classNode the {@link ClassNode} representing the class
     * @return the process result
     */
    boolean transform(String className, ClassNode classNode) {
        boolean transformed = false;
        for (TransformerService service : services) {
            try {
                if (service.transform(className, classNode)) {
                    transformed = true;
                    ModInfo.LOGGER.debug(
                            "Applied transformations to class '{}' from '{}'",
                            className, service.getClass().getSimpleName()
                    );
                }
            } catch (MixinTransformerError e) {
                throw e;
            } catch (Throwable e) {
                throw TransformerError.forClass(
                        className,
                        "Transformer service '%s' failed"
                                .formatted(service.getClass().getSimpleName()),
                        e
                );
            }
        }
        return transformed;
    }
}
