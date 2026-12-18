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
package dev.engine.core.impl.mod;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.objectweb.asm.ClassReader;

import dev.engine.core.impl.setup.SystemProperties;
import dev.engine.core.mod.ModFileInfo;
import dev.engine.core.mod.ModFileScanData;
import dev.engine.core.platform.Platform;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static dev.engine.core.ModInfo.LOGGER;

/**
 * A class responsible for scanning a single mod file.
 *
 * @author SCsupercraft
 * @param file       the mod file
 * @param classCount the {@link AtomicLong} containing
 *                   the amount of classes scanned
 */
@ApiStatus.Internal
public record ScanModTask(@NotNull ModFileInfo file, @NotNull AtomicLong classCount) implements Callable<ModFileScanData> {
    public static final String CURRENT_MOD = System.getProperty(SystemProperties.DEV_MOD);
    public static final String CURRENT_MOD_CODE_SOURCE = System.getProperty(SystemProperties.DEV_CODE_SOURCE);

    @Override
    public ModFileScanData call() throws Exception {
        ModFileScanData data = new ModFileScanData(file);

        Consumer<Path> scanFile = (path) -> scanFile(path, data, classCount);
        Set<Path> scannedPaths = new HashSet<>();
        for (Path root : file.getRootFilePaths()) {
            scanRoot(root, scannedPaths, scanFile);
        }

        // Required for architectury loom.
        if (Platform.isDevelopmentEnvironment() && file.getMods().size() == 1) {
            String id = file.getMods().getFirst().getModId();
            if (CURRENT_MOD != null && CURRENT_MOD_CODE_SOURCE != null && CURRENT_MOD.equals(id)) {
                scanRoot(Path.of(CURRENT_MOD_CODE_SOURCE), scannedPaths, scanFile);
            }
        }

        LOGGER.debug("Scanned {}", file);
        return data;
    }

    private void scanRoot(Path root, Set<Path> scannedPaths, Consumer<Path> scanFile) throws IOException {
        if (!scannedPaths.add(root)) return;

        try (Stream<Path> files = Files.find(root, Integer.MAX_VALUE,
                (p, a) ->
                        p.getNameCount() > 0 && p.getFileName().toString().endsWith(".class")
        )) {
            files.forEach(scanFile);
        } catch (IOException e) {
            throw new IOException("Failed to scan " + file, e);
        }
    }

    private static void scanFile(Path path, ModFileScanData data, AtomicLong classCount) {
        try (InputStream in = Files.newInputStream(path)) {
            ClassReader cr = new ClassReader(in);
            cr.accept(new ModClassVisitor(data), ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG);
            classCount.incrementAndGet();
        } catch (IOException | IllegalArgumentException e) {
            String msg = "Failed to scan path %s from %s".formatted(path, data.getOwningFile());

            LOGGER.error(msg, e);
            throw new RuntimeException(msg, e);
        }
    }
}
