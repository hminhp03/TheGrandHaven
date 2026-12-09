package com.grandhaven.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Works out which facilities a package rate includes (breakfast, lunch, dinner, spa treatment, spa lounge) from the
 * benefit lines written in the package collection, so the booking screens can show them and filter on them.
 * Lines that only say something is available or charged separately do not count as included.
 *
 * <p>Layer: Utility
 * <p>Module: 2
 * <p>UC: UC06, UC07
 * <p>BR: Không có
 *
 * @author Phan Hải Minh
 */
public final class PackageFacilities {

    public static final String BREAKFAST = "breakfast";
    public static final String LUNCH = "lunch";
    public static final String DINNER = "dinner";
    public static final String SPA = "spa";
    public static final String SPA_LOUNGE = "lounge";

    /** Facilities guests can filter on, in display order, with the label shown to them. */
    public static final Map<String, String> FILTERABLE = new LinkedHashMap<>();
    /** Every facility shown on a rate. */
    public static final Map<String, String> LABELS = new LinkedHashMap<>();

    static {
        FILTERABLE.put(SPA, "Spa treatment");
        FILTERABLE.put(BREAKFAST, "Breakfast");
        FILTERABLE.put(LUNCH, "Lunch");
        FILTERABLE.put(DINNER, "Dinner");
        LABELS.put(BREAKFAST, "Breakfast");
        LABELS.put(LUNCH, "Lunch");
        LABELS.put(DINNER, "Dinner");
        LABELS.put(SPA, "Spa treatment");
        LABELS.put(SPA_LOUNGE, "Spa lounge & sauna");
    }

    private static final Pattern NOT_INCLUDED = Pattern.compile(
            "(?i)à la carte|a la carte|charged|additional meals|available|no treatment|none:|optional");
    private static final Pattern ALL_MEALS = Pattern.compile(
            "(?i)all meals|full board|all inclusive|three (?:plant-forward )?meals");
    private static final Pattern LOUNGE = Pattern.compile("(?i)^\\s*access to the spa relaxation lounge");
    private static final Pattern SPA_TREATMENT = Pattern.compile(
            "(?i)\\bspa treatments?\\b|\\bmassage|\\brestorative treatments?\\b|\\bexpress treatments?\\b"
                    + "|\\brelaxation treatments?\\b|\\b\\d+-minute [a-z ,'-]*(?:treatments?|rituals?|scrub|wrap)\\b"
                    + "|\\bspa rituals?\\b|\\bbody (?:scrub|wrap)\\b");

    private PackageFacilities() {
    }

    /** Codes of the facilities included according to the given benefit / highlight lines. */
    public static Set<String> detect(Collection<String> lines, String mealPlan) {
        Set<String> found = new LinkedHashSet<>();
        List<String> all = new ArrayList<>(lines);
        if (mealPlan != null) {
            all.add(mealPlan);
        }
        for (String line : all) {
            if (line == null || NOT_INCLUDED.matcher(line).find()) {
                continue;
            }
            String text = line.toLowerCase(Locale.ROOT);
            if (LOUNGE.matcher(line).find()) {
                found.add(SPA_LOUNGE);
                continue;
            }
            if (text.contains("breakfast") || ALL_MEALS.matcher(line).find()) {
                found.add(BREAKFAST);
            }
            if (text.contains("lunch") || ALL_MEALS.matcher(line).find()) {
                found.add(LUNCH);
            }
            if (text.contains("dinner") || ALL_MEALS.matcher(line).find()) {
                found.add(DINNER);
            }
            if (SPA_TREATMENT.matcher(line).find()) {
                found.add(SPA);
            }
        }
        // keep the display order
        Set<String> ordered = new LinkedHashSet<>();
        for (String code : LABELS.keySet()) {
            if (found.contains(code)) {
                ordered.add(code);
            }
        }
        return ordered;
    }
}
