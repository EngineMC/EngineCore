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

import net.minecraft.ChatFormatting;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

/**
 * A utility class for working with colors.
 * <p>
 * Decimal values use the ARGB format: {@code 0xAARRGGBB}
 *
 * @author SCsupercraft
 */
@ApiStatus.AvailableSince("1.0.0")
public class Color {
    /**
     * The color black.
     *
     * @see ChatFormatting#BLACK
     */
    public static final @NotNull Color BLACK = fromFormatting(ChatFormatting.BLACK);
    /**
     * The color dark blue.
     *
     * @see ChatFormatting#DARK_BLUE
     */
    public static final @NotNull Color DARK_BLUE = fromFormatting(ChatFormatting.DARK_BLUE);
    /**
     * The color dark green.
     *
     * @see ChatFormatting#DARK_GREEN
     */
    public static final @NotNull Color DARK_GREEN = fromFormatting(ChatFormatting.DARK_GREEN);
    /**
     * The color dark aqua.
     *
     * @see ChatFormatting#DARK_AQUA
     */
    public static final @NotNull Color DARK_AQUA = fromFormatting(ChatFormatting.DARK_AQUA);
    /**
     * The color dark red.
     *
     * @see ChatFormatting#DARK_RED
     */
    public static final @NotNull Color DARK_RED = fromFormatting(ChatFormatting.DARK_RED);
    /**
     * The color dark purple.
     *
     * @see ChatFormatting#DARK_PURPLE
     */
    public static final @NotNull Color DARK_PURPLE = fromFormatting(ChatFormatting.DARK_PURPLE);
    /**
     * The color gold.
     *
     * @see ChatFormatting#GOLD
     */
    public static final @NotNull Color GOLD = fromFormatting(ChatFormatting.GOLD);
    /**
     * The color gray.
     *
     * @see ChatFormatting#GRAY
     */
    public static final @NotNull Color GRAY = fromFormatting(ChatFormatting.GRAY);
    /**
     * The color dark gray.
     *
     * @see ChatFormatting#DARK_GRAY
     */
    public static final @NotNull Color DARK_GRAY = fromFormatting(ChatFormatting.DARK_GRAY);
    /**
     * The color blue.
     *
     * @see ChatFormatting#BLUE
     */
    public static final @NotNull Color BLUE = fromFormatting(ChatFormatting.BLUE);
    /**
     * The color green.
     *
     * @see ChatFormatting#GREEN
     */
    public static final @NotNull Color GREEN = fromFormatting(ChatFormatting.GREEN);
    /**
     * The color aqua.
     *
     * @see ChatFormatting#AQUA
     */
    public static final @NotNull Color AQUA = fromFormatting(ChatFormatting.AQUA);
    /**
     * The color red.
     *
     * @see ChatFormatting#RED
     */
    public static final @NotNull Color RED = fromFormatting(ChatFormatting.RED);
    /**
     * The color light purple.
     *
     * @see ChatFormatting#LIGHT_PURPLE
     */
    public static final @NotNull Color LIGHT_PURPLE = fromFormatting(ChatFormatting.LIGHT_PURPLE);
    /**
     * The color yellow.
     *
     * @see ChatFormatting#YELLOW
     */
    public static final @NotNull Color YELLOW = fromFormatting(ChatFormatting.YELLOW);
    /**
     * The color white.
     *
     * @see ChatFormatting#WHITE
     */
    public static final @NotNull Color WHITE = fromFormatting(ChatFormatting.WHITE);

    private final int value;

    private Color(int value) {
        this.value = value;
    }

    /**
     * {@return the integer value of this color}
     * <p>
     * This is in ARGB format: {@code 0xAARRGGBB}
     */
    public int getARGB() {
        return value;
    }

    /**
     * {@return the alpha component of this color}
     */
    public int alpha() {
        return (value >> 24) & 0xFF;
    }

    /**
     * {@return the red component of this color}
     */
    public int red() {
        return (value >> 16) & 0xFF;
    }

    /**
     * {@return the green component of this color}
     */
    public int green() {
        return (value >> 8) & 0xFF;
    }

    /**
     * {@return the blue component of this color}
     */
    public int blue() {
        return value & 0xFF;
    }

    /**
     * Creates a new color from an integer value.
     * <p>
     * This should follow the ARGB format: {@code 0xAARRGGBB}
     *
     * @param color the integer value of the color
     * @return the color
     */
    public static Color ofARGB(int color) {
        return new Color(color);
    }

    /**
     * Creates a new color from the red, green, blue, and alpha components.
     *
     * @param alpha the alpha component
     * @param red   the red component
     * @param green the green component
     * @param blue  the blue component
     * @return the color
     */
    public static Color ofARGB(int alpha, int red, int green, int blue) {
        alpha &= 0xFF;
        red &= 0xFF;
        green &= 0xFF;
        blue &= 0xFF;
        return ofARGB((alpha << 24) | (red << 16) | (green << 8) | blue);
    }

    /**
     * Creates a new color from an integer value.
     * <p>
     * This should follow the RGB format: {@code 0xRRGGBB}
     *
     * @param color the integer value of the color
     * @return the color
     */
    public static Color ofRGB(int color) {
        return ofARGB(color | 0xFF000000);
    }

    /**
     * Creates a new color from the red, green, and blue components.
     *
     * @param red   the red component
     * @param green the green component
     * @param blue  the blue component
     * @return the color
     */
    public static Color ofRGB(int red, int green, int blue) {
        red &= 0xFF;
        green &= 0xFF;
        blue &= 0xFF;
        return ofRGB((red << 16) | (green << 8) | blue);
    }

    /**
     * Creates a new color from a hue, saturation, and brightness.
     *
     * @param hue        the hue
     * @param saturation the saturation
     * @param brightness the brightness
     * @return the color
     */
    public static Color ofHSB(int hue, int saturation, int brightness) {
        return ofRGB(HSBtoRGB(hue, saturation, brightness));
    }

    /**
     * Creates a new color from a hex code.
     * <p>
     * This should follow the ARGB format: {@code #AARRGGBB}
     * <br>
     * The RGB format is also supported: {@code #RRGGBB}
     *
     * @param hexCode the hex code of the color
     * @return the color
     */
    public static Color fromHexCode(String hexCode) {
        if (hexCode.startsWith("#")) hexCode = hexCode.substring(1);
        int value = Integer.parseInt(hexCode, 16);

        if (hexCode.length() == 8)
            return ofARGB(value);
        if (hexCode.length() == 6)
            return ofRGB(value);
        throw new NumberFormatException("Invalid hexadecimal color of #" + hexCode);
    }

    /**
     * Creates a new color from an enum constant for the {@link ChatFormatting} enum.
     *
     * @param formatting the formatting
     * @return the color
     * @throws IllegalArgumentException if the formatting doesn't have a color
     */
    public static Color fromFormatting(ChatFormatting formatting) {
        Integer color = formatting.getColor();
        if (color == null)
            throw new IllegalArgumentException("ChatFormatting of " + formatting.getName() + " has no color");
        return ofRGB(color);
    }

    /**
     * Converts the components of a color, as specified by the HSB
     * model, to an equivalent set of values for the RGB model.
     * <p>
     * The {@code saturation} and {@code brightness} components
     * should be floating-point values between zero and one
     * (numbers in the range 0.0-1.0).
     * <p>
     * The {@code hue} component can be any floating-point number.
     *
     * @param hue        the hue component of the color
     * @param saturation the saturation of the color
     * @param brightness the brightness of the color
     * @return the RGB value of the color with the
     *         indicated hue, saturation, and brightness.
     */
    public static int HSBtoRGB(float hue, float saturation, float brightness) {
        int r = 0, g = 0, b = 0;
        if (saturation == 0) {
            r = g = b = (int) (brightness * 255.0f + 0.5f);
        } else {
            float h = (hue - (float)Math.floor(hue)) * 6.0f;
            float f = h - (float)java.lang.Math.floor(h);
            float p = brightness * (1.0f - saturation);
            float q = brightness * (1.0f - saturation * f);
            float t = brightness * (1.0f - (saturation * (1.0f - f)));
            switch ((int) h) {
                case 0:
                    r = (int) (brightness * 255.0f + 0.5f);
                    g = (int) (t * 255.0f + 0.5f);
                    b = (int) (p * 255.0f + 0.5f);
                    break;
                case 1:
                    r = (int) (q * 255.0f + 0.5f);
                    g = (int) (brightness * 255.0f + 0.5f);
                    b = (int) (p * 255.0f + 0.5f);
                    break;
                case 2:
                    r = (int) (p * 255.0f + 0.5f);
                    g = (int) (brightness * 255.0f + 0.5f);
                    b = (int) (t * 255.0f + 0.5f);
                    break;
                case 3:
                    r = (int) (p * 255.0f + 0.5f);
                    g = (int) (q * 255.0f + 0.5f);
                    b = (int) (brightness * 255.0f + 0.5f);
                    break;
                case 4:
                    r = (int) (t * 255.0f + 0.5f);
                    g = (int) (p * 255.0f + 0.5f);
                    b = (int) (brightness * 255.0f + 0.5f);
                    break;
                case 5:
                    r = (int) (brightness * 255.0f + 0.5f);
                    g = (int) (p * 255.0f + 0.5f);
                    b = (int) (q * 255.0f + 0.5f);
                    break;
            }
        }
        return 0xff000000 | (r << 16) | (g << 8) | b;
    }
}
