package com.grandhaven.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits newline-separated text columns (one item per line) into a list.
 *
 * <p>Layer: Utility
 * <p>Module: 2
 * <p>UC: UC06, UC07
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public final class TextLines {

    private TextLines() {
    }

    /** One entry per non-blank line; empty list for null. */
    public static List<String> split(String text) {
        List<String> lines = new ArrayList<>();
        if (text != null) {
            for (String line : text.split("\\R")) {
                if (!line.isBlank()) {
                    lines.add(line.trim());
                }
            }
        }
        return lines;
    }
}
