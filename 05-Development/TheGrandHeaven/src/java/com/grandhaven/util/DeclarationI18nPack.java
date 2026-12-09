package com.grandhaven.util;

import com.grandhaven.constant.ResidenceType;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Vietnamese names of the pick lists of the residence declaration (countries, reasons for staying, kinds of
 * address), as a pack for the browser dictionary {@code GH_I18N_EXTRA}. The page is always written in English and
 * the dictionary translates it in both directions when the receptionist toggles EN / VIE, so the lists that are
 * built from data need to hand their names to it. Fixed texts of the form live in {@code i18n-reception.js}.
 *
 * <p>Layer: Util
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-06
 *
 * @author Phan Hải Minh
 */
public final class DeclarationI18nPack {

    private static final Map<String, String> STAY_REASONS = Map.of(
            "Tourism / holiday", "Du lịch / nghỉ dưỡng",
            "Business", "Công tác",
            "Visiting family or friends", "Thăm thân nhân / bạn bè",
            "Health and wellness", "Chăm sóc sức khỏe");

    private static final Map<String, String> RESIDENCE_TYPES = Map.of(
            ResidenceType.PERMANENT.getLabel(), "Thường trú",
            ResidenceType.TEMPORARY.getLabel(), "Tạm trú",
            ResidenceType.OTHER.getLabel(), "Địa chỉ khác");

    private DeclarationI18nPack() {}

    /** A JSON object {@code {"phrases":{"English":"Tiếng Việt",...}}} ready to be pushed to {@code GH_I18N_EXTRA}. */
    public static String json() {
        Map<String, String> phrases = new LinkedHashMap<>();
        phrases.putAll(STAY_REASONS);
        phrases.putAll(RESIDENCE_TYPES);
        phrases.putAll(CountryCatalog.vietnameseNames());
        StringBuilder out = new StringBuilder("{\"phrases\":{");
        boolean first = true;
        for (Map.Entry<String, String> entry : phrases.entrySet()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append(quote(entry.getKey())).append(':').append(quote(entry.getValue()));
        }
        return out.append("}}").toString();
    }

    /** JSON string literal; also safe inside an inline {@code <script>} (no "</script>" can be formed). */
    private static String quote(String value) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '<' -> out.append("\\u003c");
                case '>' -> out.append("\\u003e");
                case '&' -> out.append("\\u0026");
                default -> out.append(c);
            }
        }
        return out.append('"').toString();
    }
}
