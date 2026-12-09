package com.grandhaven.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Adapts the number of guests a package says it serves to the party the guest is booking for. The stored text keeps
 * the package maximum ("up to 10 registered guests"); the booking screens show "up to 2" when two guests book.
 * Fixed lists such as "for 2 guests (4 guests in the Presidential Royal Villa)" are left as written.
 *
 * <p>Layer: Utility
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: Data BR #8
 *
 * @author Phan Hải Minh
 */
public final class GuestCoverage {

    private static final Pattern UP_TO = Pattern.compile("(?i)\\bup to (\\d+) ((?:registered )?)guests?\\b");
    private static final Pattern OCCUPANCY = Pattern.compile("(?i)^\\s*(\\d+) adults?\\s*$");

    private GuestCoverage() {
    }

    /** Lowers every "up to N … guests" in the line to the number of guests booked; a larger party keeps N. */
    public static String cap(String line, int guests) {
        if (line == null || guests < 1) {
            return line;
        }
        Matcher matcher = UP_TO.matcher(line);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            int shown = Math.min(Integer.parseInt(matcher.group(1)), guests);
            matcher.appendReplacement(out, Matcher.quoteReplacement(
                    "up to " + shown + " " + matcher.group(2) + (shown == 1 ? "guest" : "guests")));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    public static List<String> cap(List<String> lines, int guests) {
        List<String> result = new ArrayList<>(lines.size());
        for (String line : lines) {
            result.add(cap(line, guests));
        }
        return result;
    }

    /**
     * "10 adults" becomes the party actually booking, e.g. "2 adults" or "2 adults, 1 child". A party larger than the
     * package maximum shows the maximum.
     */
    public static String occupancy(String text, int adults, int children) {
        Matcher matcher = text == null ? null : OCCUPANCY.matcher(text);
        if (matcher == null || !matcher.matches() || adults + children < 1) {
            return text;
        }
        int max = Integer.parseInt(matcher.group(1));
        if (adults + children > max) {
            return text;
        }
        String label = adults + (adults == 1 ? " adult" : " adults");
        if (children > 0) {
            label += ", " + children + (children == 1 ? " child" : " children");
        }
        return label;
    }
}
