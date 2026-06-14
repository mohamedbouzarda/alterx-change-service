package org.dxc.changeservice.seedwork.utils;

import java.util.regex.Pattern;

/**
 * Contract for string utils.
 */
public class StringUtils {

    private StringUtils() { /* utility class */ }

    /**
     * Capitalizes the first letter of the given text.
     *
     * @param input input value
     * @return result
     */
    public static String capitalizeFirstLetter(String input) {
        if (input == null || input.isEmpty()) return input;
        return input.substring(0, 1).toUpperCase() + input.substring(1);
    }

    /**
     * Strips leading/trailing whitespace and collapses internal runs of
     * whitespace to a single space. Returns null if the input is null or
     * results in an empty string after stripping.
     */
    public static String normalize(String value) {
        final Pattern WHITESPACE = Pattern.compile("\\s+");
        if (value == null) return null;
        String stripped = value.strip();
        return stripped.isEmpty() ? null : WHITESPACE.matcher(stripped).replaceAll(" ");
    }
}
