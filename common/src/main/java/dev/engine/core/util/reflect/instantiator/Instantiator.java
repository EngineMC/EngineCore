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
package dev.engine.core.util.reflect.instantiator;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * A utility class for instantiating other classes using reflection and a configurable
 * set of constructor parameters.
 * <p>
 * An {@link Instantiator} selects a constructor according to the following rules:
 * <ul>
 *     <li>If the target class declares exactly one constructor, it is used.</li>
 *     <li>If multiple constructors exist, exactly one must be annotated with
 *         {@link InstantiateWith}.</li>
 *     <li>Otherwise, instantiation fails with an {@link InstantiationException}.</li>
 * </ul>
 *
 * <h2>Parameter Resolution</h2>
 * Constructor parameters are supplied through a parameter map created by
 * {@link Builder}. Each entry maps a type to a {@link Supplier}, allowing
 * values to be produced lazily at instantiation time.
 * <p>
 * Parameter resolution behaves differently depending on whether strict mode is enabled:
 *
 * <h3>Strict Mode</h3>
 * <ul>
 *     <li>Only exact type matches are allowed.</li>
 *     <li>No assignable-type matching is performed.</li>
 *     <li>Any missing parameters results in an {@link InstantiationException}.</li>
 * </ul>
 *
 * <h3>Non-Strict Mode (default)</h3>
 * <ul>
 *     <li>If an exact match exists, it is used.</li>
 *     <li>Otherwise, the instantiator searches for the <em>closest</em> assignable type
 *         in the parameter map.</li>
 *     <li>Inheritance distance is computed across all superclass and interface paths.</li>
 *     <li>If multiple candidates match at the same minimal distance, resolution is
 *         ambiguous and instantiation fails.</li>
 * </ul>
 *
 * <h2>Caching</h2>
 * The instantiator caches:
 * <ul>
 *     <li>resolved parameter types for each requested constructor parameter, and</li>
 *     <li>inheritance distances between type pairs</li>
 * </ul>
 * to avoid repeated hierarchy traversal and improve performance when reused.
 *
 * <p>
 * Instantiators are immutable and thread-safe once constructed.
 */
@ApiStatus.AvailableSince("1.0.0")
public final class Instantiator {
    private static final Instantiator NO_PARAMS = new Instantiator(Collections.emptyMap(), true);
    private final Map<Class<?>, Supplier<?>> parameterMap;
    private final Map<Class<?>, Class<?>> resolvedCache = new ConcurrentHashMap<>();
    private final Map<ClassPair, Integer> distanceCache = new ConcurrentHashMap<>();
    private final boolean strict;

    private Instantiator(Map<Class<?>, Supplier<?>> parameterMap, boolean strict) {
        this.parameterMap = parameterMap;
        this.strict = strict;
    }

    /**
     * Returns an instantiator that provides no constructor parameters.
     *
     * @return an instantiator with no constructor parameters
     * @see #withParameters()
     */
    public static @NotNull Instantiator noParameters() {
        return NO_PARAMS;
    }

    /**
     * Creates a builder for constructing an instantiator with explicitly supplied
     * constructor parameters.
     * <p>
     * By default, strict mode is disabled.
     *
     * @return a new builder instance
     * @see #noParameters()
     */
    public static @NotNull Builder withParameters() {
        return new Builder();
    }

    /**
     * Creates a new {@link Builder} whose parameter mappings are the union of the
     * two given builders.
     * <p>
     * Parameters from {@code second} take precedence over parameters from
     * {@code first} when both builders define a value for the same type.
     * <p>
     * This method is useful for composing instantiation contexts, such as layering
     * global defaults with feature‑specific overrides.
     *
     * @param first  the base builder whose parameters are applied first
     * @param second the builder whose parameters override those in {@code first}
     * @return a new builder containing the merged parameter mappings
     */
    public static @NotNull Builder combine(@NotNull Builder first, @NotNull Builder second) {
        Builder builder = new Builder();
        builder.parameterMap.putAll(Objects.requireNonNull(first.parameterMap));
        builder.parameterMap.putAll(Objects.requireNonNull(second.parameterMap));
        return builder;
    }

    /**
     * Instantiates the given class using the constructor selected by this instantiator.
     * <p>
     * Constructor parameters are resolved using assignable‑type matching with the configured
     * parameter map.
     *
     * @param clazz the class to instantiate
     * @param <T>   the type of the object to create
     * @return a new instance of the class
     * @throws InstantiationException   if no valid constructor is found, or if instantiation fails
     */
    @SuppressWarnings("unchecked")
    public <T> @NotNull T instantiate(@NotNull Class<? extends T> clazz) throws InstantiationException {
        Objects.requireNonNull(clazz);
        Constructor<?> constructor = findConstructor(clazz);

        try {
            List<Object> arguments = new LinkedList<>();

            for (Class<?> param : constructor.getParameterTypes()) {
                arguments.add(findParameter(clazz, param));
            }

            constructor.setAccessible(true);
            return (T) constructor.newInstance(arguments.toArray());
        } catch (Exception exception) {
            // Exceptions thrown when a reflected method call throws are wrapped in an InvocationTargetException.
            // However, this isn't useful for the end user who has to dig through the logs to find the actual cause.
            throw new InstantiationException(clazz, exception instanceof InvocationTargetException
                    ? exception.getCause()
                    : exception
            );
        }
    }

    /**
     * Selects the constructor to use when instantiating the given class.
     * <p>
     * If the class declares exactly one constructor, it is selected automatically.
     * If multiple constructors exist, exactly one must be annotated with
     * {@link InstantiateWith}. If more than one annotated constructor is found,
     * or if none are annotated, instantiation fails with an {@link InstantiationException}.
     * <p>
     * Constructor selection is independent of parameter resolution; strict mode
     * and assignable‑type matching apply only when resolving constructor parameters.
     *
     * @param clazz the class whose constructor should be selected
     * @return the constructor to use for instantiation
     * @throws InstantiationException if no valid constructor can be determined
     */
    private @NotNull Constructor<?> findConstructor(@NotNull Class<?> clazz) {
        Constructor<?>[] constructors = clazz.getDeclaredConstructors();
        if (constructors.length == 1)
            return constructors[0];

        Constructor<?> constructor = null;
        for (Constructor<?> candidate: constructors) {
            if (!candidate.isAnnotationPresent(InstantiateWith.class))
                continue;

            if (constructor != null)
                throw new InstantiationException(clazz, "Only one constructor can have the InstantiateWith annotation");
            constructor = candidate;
        }

        if (constructor != null) return constructor;
        throw new InstantiationException(clazz, "Expected exactly one constructor, but found " + constructors.length +
                ". This can be resolved by removing unnecessary constructors or adding the InstantiateWith annotation to one of the available constructors.");
    }

    /**
     * Resolves a constructor parameter value for the given declared parameter type.
     * <p>
     * Resolution proceeds in two stages:
     * <ol>
     *     <li><b>Exact match:</b> If the parameter type is present in the parameter
     *         map, its associated {@link Supplier} is invoked and the result returned.</li>
     *     <li><b>Assignable‑type search (non‑strict mode only):</b> Otherwise, the
     *         instantiator searches the parameter map for types that are assignable
     *         to the requested parameter. For each candidate, the inheritance distance
     *         from the candidate type to the requested type is computed. The candidate
     *         with the minimal distance is selected.</li>
     * </ol>
     * If multiple candidates match at the same minimal distance, or if no candidates
     * match at all, an {@link InstantiationException} is thrown.
     * <p>
     * Resolved parameter types are cached to avoid repeated hierarchy traversal.
     * Supplier functions are invoked each time a parameter is requested, allowing
     * dynamic or lazily‑constructed values.
     *
     * @param clazz the class currently being instantiated (used for error reporting)
     * @param param the declared constructor parameter type
     * @return the resolved parameter value
     * @throws InstantiationException if resolution fails or is ambiguous
     */
    private @NotNull Object findParameter(@NotNull Class<?> clazz, @NotNull Class<?> param) {
        if (parameterMap.containsKey(param))
            return parameterMap.get(param).get();
        if (this.strict)
            throw new InstantiationException(clazz, "Found unexpected parameter type: " + param.getName());

        Class<?> cached = resolvedCache.get(param);
        if (cached != null)
            return parameterMap.get(cached).get();

        Class<?> best = null;
        int minDepth = Integer.MAX_VALUE;
        boolean dupe = false;

        for (Class<?> candidateType : parameterMap.keySet()) {
            if (!param.isAssignableFrom(candidateType))
                continue;

            int depth = distance(candidateType, param);
            if (depth < 0)
                continue;

            if (depth < minDepth) {
                minDepth = depth;
                best = candidateType;
                dupe = false;
            } else if (depth == minDepth) {
                dupe = true;
            }
        }

        if (best == null)
            throw new InstantiationException(clazz, "Found unexpected parameter type: " + param.getName());

        if (dupe)
            throw new InstantiationException(clazz,
                    "Multiple parameter types match '" + param.getName() + "' at the same inheritance depth");

        resolvedCache.put(param, best);
        return parameterMap.get(best).get();
    }

    /**
     * Computes the minimal inheritance distance between two types.
     * <p>
     * The distance is defined as the smallest number of superclass or interface
     * hops required to reach {@code target} starting from {@code from}. A distance
     * of {@code 0} indicates the types are identical. If {@code target} is not
     * reachable from {@code from}, {@code -1} is returned.
     * <p>
     * The search explores all inheritance paths and revisits types when a shorter
     * path is discovered, ensuring correct results even in complex multiple‑inheritance
     * or diamond‑shaped hierarchies.
     * <p>
     * Results are cached to avoid repeated traversal of the same class pairs.
     *
     * @param from   the starting type
     * @param target the type being searched for
     * @return the minimal inheritance distance, or {@code -1} if unreachable
     */
    private int distance(@NotNull Class<?> from, @NotNull Class<?> target) {
        ClassPair key = new ClassPair(from, target);
        Integer cached = distanceCache.get(key);
        if (cached != null)
            return cached;

        record Node(Class<?> type, int depth) {}

        Map<Class<?>, Integer> bestDepth = new HashMap<>();
        Deque<Node> queue = new ArrayDeque<>();

        queue.add(new Node(from, 0));
        bestDepth.put(from, 0);

        while (!queue.isEmpty()) {
            Node node = queue.removeFirst();
            Class<?> type = node.type();
            int depth = node.depth();

            if (type == target) {
                distanceCache.put(key, depth);
                return depth;
            }

            for (Class<?> anInterface : type.getInterfaces()) {
                int nextDepth = depth + 1;
                Integer prev = bestDepth.get(anInterface);
                if (prev == null || nextDepth < prev) {
                    bestDepth.put(anInterface, nextDepth);
                    queue.addLast(new Node(anInterface, nextDepth));
                }
            }

            Class<?> superclass = type.getSuperclass();
            if (superclass != null && superclass != Object.class) {
                int nextDepth = depth + 1;
                Integer prev = bestDepth.get(superclass);
                if (prev == null || nextDepth < prev) {
                    bestDepth.put(superclass, nextDepth);
                    queue.addLast(new Node(superclass, nextDepth));
                }
            }
        }

        distanceCache.put(key, -1);
        return -1;
    }

    private record ClassPair(Class<?> from, Class<?> to) {}

    /**
     * A builder for constructing {@link Instantiator Instantiators} with a predefined
     * set of constructor parameters.
     * <p>
     * Builders are created via the {@link Instantiator#withParameters()} method, which returns
     * a new, empty builder. Parameters are supplied by mapping a constructor's
     * declared parameter types to concrete values, and the resulting instantiator
     * will inject these values when creating new objects.
     * <p>
     * Example usage:
     * <pre>{@code
     * Instantiator instantiator = Instantiator.withParameters()
     *     .set(Logger.class, logger)
     *     .set(Config.class, config)
     *     .build();
     * }</pre>
     */
    @ApiStatus.AvailableSince("1.0.0")
    public static final class Builder {
        private final Map<Class<?>, Supplier<?>> parameterMap = new HashMap<>();
        private boolean strict = false;

        private Builder() {

        }

        /**
         * Enables or disables the strict parameter-matching mode for this builder.
         * <p>
         * When strict mode is enabled, constructor parameters must be matched by
         * <em>exact</em> declared type. Assignable-type resolution (e.g., using a
         * subclass or implementing type to satisfy a parameter) is disabled, and any
         * parameter not present in the parameter map will cause instantiation to fail.
         * <p>
         * When strict mode is disabled, the instantiator will attempt to resolve
         * parameters using assignable-type matching, selecting the closest compatible
         * type according to the inheritance hierarchy.
         *
         * @param strict whether strict parameter matching should be enabled
         * @return this builder for chaining
         */
        public @NotNull Builder strict(boolean strict) {
            this.strict = strict;
            return this;
        }

        /**
         * Adds a constructor parameter to this builder.
         * <p>
         * The provided value is wrapped in a {@link Supplier}, allowing the instantiator
         * to retrieve the value lazily during construction. If a parameter of the same
         * type already exists, it is replaced.
         * <p>
         * Parameter resolution uses assignable‑type matching unless strict mode is
         * enabled. Supertypes are not automatically removed; the most specific matching
         * type will be selected during instantiation.
         *
         * @param type  the parameter's class
         * @param value the parameter value
         * @param <P>   the parameter type
         * @return this builder for chaining
         */
        public <P> @NotNull Builder set(@NotNull Class<P> type, @NotNull P value) {
            Objects.requireNonNull(value);
            return setProvider(type, () -> value);
        }

        /**
         * Adds a constructor parameter to this builder using a provider function.
         * <p>
         * The provided {@link Supplier} is invoked each time the parameter is needed,
         * allowing dynamic or lazily‑constructed values. If a parameter of the same
         * type already exists, it is replaced.
         * <p>
         * Parameter resolution uses assignable‑type matching unless strict mode is
         * enabled. Supertypes are not automatically removed; the most specific matching
         * type will be selected during instantiation.
         *
         * @param type     the parameter's class
         * @param supplier the provider function that supplies the parameter value
         * @param <P>      the parameter type
         * @return this builder for chaining
         */
        public <P> @NotNull Builder setProvider(@NotNull Class<P> type, @NotNull Supplier<P> supplier) {
            Objects.requireNonNull(type);
            Objects.requireNonNull(supplier);

            parameterMap.put(type, supplier);
            return this;
        }

        /**
         * Creates a new {@link Builder} that inherits all parameter mappings from this
         * builder.
         * <p>
         * The returned builder is independent and may be modified without affecting the
         * original. This is useful for creating scoped instantiation contexts where a
         * base configuration is reused but selectively overridden.
         *
         * @return a new builder containing a copy of this builder's parameter mappings
         */
        public @NotNull Builder extend() {
            Builder builder = new Builder();
            builder.parameterMap.putAll(this.parameterMap);
            builder.strict = this.strict;
            return builder;
        }

        /**
         * Builds a new {@link Instantiator} using the configured parameters.
         * <p>
         * The resulting instantiator is immutable and may be reused safely. It supports
         * assignable‑type resolution, supplied parameter values, strict mode
         * enforcement, and internal caching of resolved parameter types and inheritance
         * distances.
         *
         * @return a new instantiator
         */
        public @NotNull Instantiator build() {
            return new Instantiator(Map.copyOf(parameterMap), strict);
        }
    }
}
