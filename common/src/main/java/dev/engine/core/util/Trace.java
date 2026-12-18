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
package dev.engine.core.util;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Stream;

/**
 * Utility class providing convenience methods for inspecting the current call stack
 * using a {@link StackWalker} configured with {@link StackWalker.Option#RETAIN_CLASS_REFERENCE}.
 * <p>
 * All methods in this class automatically skip the first stack frame, which corresponds
 * to the invocation of the trace method itself. This ensures that callers receive stack
 * information relevant to their own context rather than the internals of this utility.
 * <p>
 * Typical use cases include debugging, logging, tracing call origins, or extracting
 * structured stack information via collectors or functional transformations.
 */
@ApiStatus.AvailableSince("1.0.0")
public class Trace {
    /**
     * A shared {@link StackWalker} instance configured to retain class references,
     * enabling access to {@link Class} objects for each frame.
     */
    public static final @NotNull StackWalker STACK_WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    /**
     * Returns the stack frame located {@code count} frames above the caller.
     * <p>
     * The frame at index {@code 0} is the caller of this method. The implementation
     * skips one additional frame to exclude the trace utility itself.
     *
     * @param count the number of frames to move upward from the caller
     * @return the resolved {@link StackWalker.StackFrame}
     * @throws java.util.NoSuchElementException if the requested frame does not exist
     */
    public static @NotNull StackWalker.StackFrame back(int count) {
        return STACK_WALKER.walk((stream) -> stream.skip(1 + count).findFirst().orElseThrow());
    }

    /**
     * Collects stack frames starting at the frame {@code count} levels above the caller,
     * using the provided {@link Collector}.
     * <p>
     * The first skipped frame is the trace method itself, ensuring that the caller's
     * perspective is preserved.
     *
     * @param count the number of frames to move upward from the caller before collection begins
     * @param collector the collector used to accumulate the selected frames
     * @param <R> the result type produced by the collector
     * @return the collected result
     */
    public static <R> @NotNull R back(int count, @NotNull Collector<? super StackWalker.StackFrame, ?, R> collector) {
        return STACK_WALKER.walk((stream) -> stream.skip(1 + count).collect(collector));
    }

    /**
     * Walks the call stack and applies the given function to the resulting stream
     * of {@link StackWalker.StackFrame} objects.
     * <p>
     * The first frame (the invocation of this method) is skipped automatically.
     *
     * @param function a transformation applied to the stack frame stream
     * @param <T> the type returned by the transformation
     * @return the value returned by the provided function
     */
    public static <T> @NotNull T walk(@NotNull Function<? super Stream<StackWalker.StackFrame>, ? extends T> function) {
        return STACK_WALKER.walk(stream -> function.apply(stream.skip(1)));
    }

    /**
     * Iterates over each stack frame visible to the caller, excluding the frame
     * representing this method, and performs the given action.
     *
     * @param action the action to perform for each stack frame
     */
    public static void forEach(@NotNull Consumer<? super StackWalker.StackFrame> action) {
        STACK_WALKER.walk(stream -> stream.skip(1)).forEach(action);
    }

    private Trace() {}
}
