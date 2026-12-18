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

import com.google.common.collect.ImmutableMap;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.engine.core.util.Color;
import dev.engine.core.util.builder.IBuilder;
import dev.engine.core.util.reflect.Types;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * A class that represents an issue,
 * intended to be thrown as an {@linkplain IssueReport issue report}.
 */
@ApiStatus.AvailableSince("1.0.0")
public final class Issue {
    /**
     * The default message for when no message was provided.
     */
    public static final String NO_MESSAGE = "No message provided";

    /**
     * The severity of this issue.
     */
    private final @NotNull Severity severity;

    /**
     * The cause of this issue.
     */
    private final @Nullable Throwable cause;

    /**
     * A message describing this issue.
     */
    private final @Nullable String message;

    /**
     * The properties of this issue.
     */
    private final @NotNull ImmutableMap<Property<?>, Object> properties;

    /**
     * Creates a new issue builder.
     *
     * @return the issue builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new issue.
     *
     * @param builder the issue builder
     */
    private Issue(Builder builder) {
        this.message = builder.message;
        this.severity = builder.severity;
        this.cause = builder.cause;
        this.properties = builder.properties.buildKeepingLast();
    }

    /**
     * {@return the severity of this issue}
     */
    public @NotNull Severity getSeverity() {
        return severity;
    }

    /**
     * {@return the cause of this issue}
     */
    public @Nullable Throwable getCause() {
        return cause;
    }

    /**
     * {@return a message describing this issue}
     */
    public @Nullable String getMessage() {
        return message;
    }

    /**
     * Gets the display message for this issue.
     * <p>
     * This is different from {@link #getMessage()} as this
     * never returns {@code null}.
     *
     * @return the display message for this issue
     */
    public @NotNull String getDisplayMessage() {
        return message != null ? message : NO_MESSAGE;
    }

    /**
     * Gets the property map for this issue.
     *
     * @return the property map
     */
    public @NotNull Map<Property<?>, Object> getPropertyMap() {
        return properties;
    }

    /**
     * Gets the property from this issue.
     *
     * @param property the property
     * @param <V>      the type of property
     * @return the value of the property
     */
    public <V> Optional<V> getProperty(Property<V> property) {
        return Optional.ofNullable(Types.cast(properties.get(property)));
    }

    /**
     * The severity of an issue.
     */
    @ApiStatus.AvailableSince("1.0.0")
    public enum Severity {
        /**
         * This is a warning that can be silently ignored
         * without being displayed to the end-user.
         */
        QUIET(Color.AQUA),
        /**
         * This is a warning that can be ignored,
         * but should still be displayed to the end-user.
         */
        WARNING(Color.YELLOW),
        /**
         * This is an error that must be handled or thrown.
         */
        ERROR(Color.RED);

        /**
         * The color of this severity.
         * <p>
         * Used for user interfaces.
         */
        public final @NotNull Color color;

        Severity(@NotNull Color color) {
            this.color = color;
        }

        /**
         * Checks if the given severity is equal
         * to or higher than this severity.
         *
         * @param severity the severity
         * @return {@code true} if the given severity
         *         is equal to or higher than this
         *         severity, {@code false} otherwise
         */
        boolean higherThan(@NotNull Severity severity) {
            return this.ordinal() >= severity.ordinal();
        }
    }

    /**
     * A builder class for issues.
     */
    @ApiStatus.AvailableSince("1.0.0")
    public static final class Builder implements IBuilder<Issue, Builder> {
        private @NotNull Severity severity = Severity.ERROR;
        private @Nullable Throwable cause;
        private @Nullable String message;
        private final ImmutableMap.Builder<Property<?>, Object> properties = ImmutableMap.builder();

        private Builder() {}

        /**
         * Sets the severity of the issue.
         *
         * @param severity the severity of the issue
         * @return this builder for chaining
         */
        public @NotNull Builder severity(@NotNull Severity severity) {
            this.severity = Objects.requireNonNull(severity);
            return this;
        }

        /**
         * Sets the cause of the issue.
         *
         * @param cause the cause of the issue
         * @return this builder for chaining
         */
        public @NotNull Builder cause(@Nullable Throwable cause) {
            this.cause = cause;
            return this;
        }

        /**
         * Sets the message for the issue.
         *
         * @param message the message for the issue
         * @return this builder for chaining
         */
        public @NotNull Builder message(@Nullable String message) {
            this.message = message;
            return this;
        }

        /**
         * Sets the message for the issue.
         *
         * @implNote this is the equivalent of {@code builder.message(message.formatted(args))}
         *
         * @param message the message for the issue
         * @param args    the arguments for formatting the message
         * @return this builder for chaining
         */
        public @NotNull Builder message(@NotNull String message, @Nullable Object @NotNull ... args) {
            this.message = Objects.requireNonNull(message).formatted(args);
            return this;
        }

        /**
         * Sets the message for the issue.
         *
         * @implNote this is the equivalent of {@code Text.translatable(key, args).getString()}
         *
         * @param key the translation key for the issue
         * @param args the arguments for formatting the message
         * @return this builder for chaining
         */
        public @NotNull Builder translatedMessage(@NotNull String key, @Nullable Object @NotNull ... args) {
            this.message = Component.translatable(Objects.requireNonNull(key), args).getString();
            return this;
        }

        /**
         * Sets the provided property on this issue to the given value.
         *
         * @param property the property
         * @param value    the value
         * @param <V>      the type of property
         * @return this builder for chaining
         */
        public <V> @NotNull Builder property(@NotNull Property<V> property, @Nullable V value) {
            if (value != null) {
                property.assertAssignable(value);
                properties.put(property, value);
                property.onSet(this, value);
            }
            return this;
        }

        /**
         * Create an issue from this builder.
         *
         * @return the created issue
         */
        @Override
        public @NotNull Issue build() {
            return new Issue(this);
        }
    }

    /**
     * Creates a new property type.
     *
     * @param vClass the class representing the property type
     * @param name   the display name for this property
     * @param <V>    the type of property
     * @return the new property type
     */
    public static <V> @NotNull Property<V> property(
            @NotNull Class<V> vClass,
            @NotNull String name
    ) {
        return new Property<>(vClass, name, null, null);
    }

    /**
     * Creates a new property type.
     *
     * @param vClass   the class representing the property type
     * @param name     the display name for this property
     * @param toString the function for converting values into human-readable strings
     * @param <V>      the type of property
     * @return the new property type
     */
    public static <V> @NotNull Property<V> property(
            @NotNull Class<V> vClass,
            @NotNull String name,
            @NotNull Function<V, String> toString
    ) {
        return new Property<>(vClass, name, toString, null);
    }

    /**
     * Creates a new property type.
     *
     * @param vClass the class representing the property type
     * @param name   the display name for this property
     * @param onSet  the operation to run when the value of this property is set
     * @param <V>    the type of property
     * @return the new property type
     */
    public static <V> @NotNull Property<V> property(
            @NotNull Class<V> vClass,
            @NotNull String name,
            @NotNull BiConsumer<Builder, V> onSet
    ) {
        return new Property<>(vClass, name, null, onSet);
    }

    /**
     * Creates a new property type.
     *
     * @param vClass   the class representing the property type
     * @param name     the display name for this property
     * @param toString the function for converting values into human-readable strings
     * @param onSet    the operation to run when the value of this property is set
     * @param <V>      the type of property
     * @return the new property type
     */
    public static <V> @NotNull Property<V> property(
            @NotNull Class<V> vClass,
            @NotNull String name,
            @NotNull Function<V, String> toString,
            @NotNull BiConsumer<Builder, V> onSet
    ) {
        return new Property<>(vClass, name, toString, onSet);
    }

    /**
     * A class representing a property of an issue
     * to be displayed in error GUIs.
     *
     * @see #property(Class, String)
     * @param <V> the type of property
     */
    @ApiStatus.AvailableSince("1.0.0")
    public static final class Property<V> {
        private final Class<V> vClass;
        private final String name;
        private final Function<V, String> toString;
        private final BiConsumer<Builder, V> onSet;

        private Property(@NotNull Class<V> vClass, @NotNull String name, @Nullable Function<V, String> toString, @Nullable BiConsumer<Builder, V> onSet) {
            this.vClass = vClass;
            this.name = name;
            this.toString = toString;
            this.onSet = onSet;
        }

        /**
         * Gets the display name for this property.
         *
         * @return the display name
         */
        public @NotNull String getName() {
            return name;
        }

        /**
         * Converts the value into a human-readable string.
         *
         * @param value the value
         * @return the string
         */
        public @NotNull String display(V value) {
            return toString != null
                    ? toString.apply(value)
                    : value.toString();
        }

        private void assertAssignable(@NotNull Object value) {
            Class<?> aClass = value.getClass();

            if (!vClass.isAssignableFrom(aClass))
                throw new ClassCastException("Cannot cast %s to %s".formatted(aClass.getName(), vClass.getName()));
        }

        private void onSet(@NotNull Builder builder, @NotNull V value) {
            if (onSet != null)
                onSet.accept(builder, value);
        }
    }
}
