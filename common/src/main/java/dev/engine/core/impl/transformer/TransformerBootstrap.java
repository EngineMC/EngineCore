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

import net.bytebuddy.ByteBuddy;
import net.bytebuddy.dynamic.loading.ClassLoadingStrategy;
import net.bytebuddy.implementation.InvocationHandlerAdapter;
import net.bytebuddy.matcher.ElementMatchers;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;

import dev.engine.core.ModInfo;
import dev.engine.core.transformer.NoTransform;
import dev.engine.core.transformer.TransformerError;
import dev.engine.core.util.reflect.Types;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.concurrent.locks.ReentrantLock;

/**
 * The class responsible for starting the transformer engine.
 *
 * @author SCsupercraft
 */
final class TransformerBootstrap {
    private static final String CLASS_NAME = "org.spongepowered.asm.mixin.transformer.MixinCoprocessor";
    private static boolean started = false;

    /**
     * Starts the transformer bootstrap.
     *
     * @throws Throwable if something went wrong
     */
    public static void start() throws Throwable {
        if (started)
            return;
        started = true;

        ModInfo.LOGGER.debug("Running transformer bootstrap...");

        ArrayList<Object> coprocessors = getCoprocessors(MixinEnvironment.getCurrentEnvironment());
        coprocessors.add(createCoprocessor());
    }

    /**
     * Creates the mixin coprocessor using reflection and the ByteBuddy library.
     *
     * @return the coprocessor
     * @throws Throwable if the coprocessor couldn't be created
     */
    private static Object createCoprocessor() throws Throwable {
        Class<?> target = Class.forName(CLASS_NAME);
        ClassLoader targetLoader = target.getClassLoader();

        String generatedName = CLASS_NAME + "$" + ModInfo.MOD_NAME + "$" + TransformerBootstrap.class.getSimpleName();

        try (var unloaded = new ByteBuddy()
                .subclass(target)
                .name(generatedName)
                .method(ElementMatchers.namedOneOf(
                        "getName", "process", "couldTransform"
                ))
                .intercept(InvocationHandlerAdapter.of(new Coprocessor()))
                .make()) {

            Class<?> proxyClass = unloaded
                    .load(targetLoader, ClassLoadingStrategy.Default.INJECTION)
                    .getLoaded();

            Constructor<?> constructor = proxyClass.getDeclaredConstructor();
            constructor.setAccessible(true);

            return constructor.newInstance();
        }
    }

    /**
     * Using reflection, this method gets the list containing all the
     * coprocessors in a {@linkplain MixinEnvironment mixin environment}.
     *
     * @param environment the mixin environment
     * @return the coprocessor list
     * @throws ReflectiveOperationException if the reflection failed
     */
    private static ArrayList<Object> getCoprocessors(MixinEnvironment environment) throws ReflectiveOperationException {
        IMixinTransformer transformer = Types.cast(environment.getActiveTransformer());
        Class<? extends IMixinTransformer> clazz = transformer.getClass();

        Field field = clazz.getDeclaredField("processor");
        field.setAccessible(true);

        Object processor = field.get(transformer);
        Class<?> processorClass = processor.getClass();

        Field field1 = processorClass.getDeclaredField("coprocessors");
        field1.setAccessible(true);

        return Types.cast(field1.get(processor));
    }

    /**
     * An {@link InvocationHandler} for the coprocessor.
     */
    private static class Coprocessor implements InvocationHandler {
        /**
         * The descriptor of the {@link NoTransform} annotation.
         */
        private static final String DISABLE_TRANSFORMER_DESC = "Ldev/engine/core/transformer/NoTransform;";

        /**
         * This coprocessor does not take any action for the specified class.
         */
        private final Object PROCESS_RESULT_NONE;

        /**
         * This coprocessor acted on the supplied bytecode, but does not change
         * the flow of the main mixin processor pipeline.
         */
        private final Object PROCESS_RESULT_TRANSFORMED;

        /**
         * This coprocessor did not transform the supplied bytecode, and mixins
         * should not be applied to the class.
         */
        private final Object PROCESS_RESULT_SKIP;

        /**
         * The transformer engine.
         * <p>
         * Only initialized in the {@linkplain MixinEnvironment.Phase#DEFAULT default phase}.
         * </p>
         * Deferred to avoid recursive class-loading which
         * would result in a {@link StackOverflowError}.
         */
        private volatile TransformerEngine engine;

        /** Used to disable transformations while loading. */
        private final ReentrantLock loadingLock = new ReentrantLock();

        private Coprocessor() throws ClassNotFoundException {
            Class<?> processResultClass = Types.cast(Class.forName("org.spongepowered.asm.mixin.transformer.MixinCoprocessor$ProcessResult"));

            PROCESS_RESULT_NONE = Enum.valueOf(Types.cast(processResultClass), "NONE");
            PROCESS_RESULT_TRANSFORMED = Enum.valueOf(Types.cast(processResultClass), "TRANSFORMED");
            PROCESS_RESULT_SKIP = Enum.valueOf(Types.cast(processResultClass), "PASSTHROUGH_NONE");
        }

        /**
         * Attempts to get or create the transformer engine.
         *
         * @return the transformer engine, or {@code null}
         *         if this thread is currently constructing
         *         the transformer engine
         */
        private TransformerEngine getEngine() {
            if (engine != null) return engine;

            // Attempt to claim the lock.
            loadingLock.lock();

            // Ensure we don't recursively create the transformer engine.
            if (loadingLock.getHoldCount() == 1) {
                try {
                    if (engine == null) engine = new TransformerEngine();
                    return engine;
                } finally {
                    loadingLock.unlock();
                }
            } else {
                // Already claimed.
                // This won't free the lock because
                // the hold count will not be zero.
                loadingLock.unlock();
                return null;
            }
        }

        private static boolean invalidPhase() {
            return MixinEnvironment.getCurrentEnvironment().getPhase() != MixinEnvironment.Phase.DEFAULT;
        }

        /**
         * Processes any transformations for this class,
         * unless it has the {@link NoTransform} annotation.
         *
         * @param className the fully qualified name of the target class
         * @param classNode the {@link ClassNode} representing the class
         * @return the process result
         */
        private Object tryProcess(String className, ClassNode classNode) {
            if (invalidPhase())
                return PROCESS_RESULT_NONE;

            TransformerEngine engine = getEngine();
            if (engine != null) {
                Object node = findNoTransformNode(classNode);
                if (node != null) return node;

                return engine.transform(className, classNode)
                        ? PROCESS_RESULT_TRANSFORMED
                        : PROCESS_RESULT_NONE;
            }

            // This thread is already loading the TransformerEngine.
            if (!(
                    className.startsWith("dev.engine.core")
                            || className.startsWith("dev.engine.bus")
                            || className.startsWith("org.apache.")
                            || className.startsWith("org.slf4j.")
                            || className.startsWith("com.google.")
                            || findNoTransformNode(classNode) == PROCESS_RESULT_SKIP
            )) throw new TransformerError("Unable to load game classes at this time! (attempted to load: " + className + ")");

            ModInfo.LOGGER.debug("Cancelling transformation of {} while loading", className);
            return PROCESS_RESULT_NONE;
        }

        private @Nullable Object findNoTransformNode(ClassNode classNode) {
            if (classNode.invisibleAnnotations != null)
                for (AnnotationNode node : classNode.invisibleAnnotations) {
                    if (node.desc.equals(DISABLE_TRANSFORMER_DESC))
                        return node.values != null && node.values.size() == 2 && (boolean) node.values.get(1)
                                ? PROCESS_RESULT_SKIP : PROCESS_RESULT_NONE;
                }
            return null;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws NoSuchMethodException {
            return switch (method.getName()) {
                case "getName" -> TransformerBootstrap.class.getSimpleName();
                case "process" -> {
                    String className = Types.cast(args[0]);
                    ClassNode classNode = Types.cast(args[1]);

                    yield tryProcess(className, classNode);
                }
                case "couldTransform" -> true;
                default -> throw new NoSuchMethodException();
            };
        }
    }
}
