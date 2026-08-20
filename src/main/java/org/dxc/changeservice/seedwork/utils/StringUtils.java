package org.dxc.changeservice.seedwork.utils;

import java.util.regex.Pattern;

/**
 * Utility functions for string manipulation and normalization.
 */
public final class StringUtils {

    private StringUtils() {
        throw new AssertionError("StringUtils is a utility class and must not be instantiated.");
    }

    /**
     * Capitalizes the first letter of the given text.
     *
     * @param input the input string
     * @return the string with its first letter capitalized, or the original input if null or empty
     */
    public static String capitalizeFirstLetter(String input) {
        if (input == null || input.isEmpty()) return input;
        return input.substring(0, 1).toUpperCase() + input.substring(1);
    }

    /**
     * Strips leading/trailing whitespace and collapses internal runs of
     * whitespace to a single space. Returns null if the input is null or
     * results in an empty string after stripping.
     *
     * @param value the string to normalize
     * @return normalized string, or null if input is null or blank
     */
    public static String normalize(String value) {
        final Pattern WHITESPACE = Pattern.compile("\\s+");
        if (value == null) return null;
        String stripped = value.strip();
        return stripped.isEmpty() ? null : WHITESPACE.matcher(stripped).replaceAll(" ");
    }
}
