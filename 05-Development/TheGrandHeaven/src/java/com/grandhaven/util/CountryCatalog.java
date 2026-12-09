package com.grandhaven.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The countries a declaration can name, as ISO 3166-1 alpha-2 codes with English names. A fixed list replaces the
 * free-text nationality so "Vietnam", "Viet Nam" and "Việt Nam" are one value and the document rules can rely on it.
 * Vietnam is listed first.
 *
 * <p>Layer: Util
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-06
 *
 * @author Phan Hải Minh
 */
public final class CountryCatalog {

    public static final String VIETNAM = "VN";

    /** One selectable country. */
    public record Country(String code, String name) {
        public String getCode() { return code; }
        public String getName() { return name; }
    }

    private static final Map<String, Country> BY_CODE = new LinkedHashMap<>();

    static {
        List<Country> countries = new ArrayList<>();
        for (String code : Locale.getISOCountries()) {
            String name = new Locale("", code).getDisplayCountry(Locale.ENGLISH);
            if (name != null && !name.isBlank() && !name.equals(code)) {
                countries.add(new Country(code, name));
            }
        }
        countries.sort(Comparator.comparing(Country::name));
        Country vietnam = null;
        for (Country country : countries) {
            if (VIETNAM.equals(country.code())) {
                vietnam = country;
            }
        }
        if (vietnam == null) {
            vietnam = new Country(VIETNAM, "Vietnam");
        }
        BY_CODE.put(VIETNAM, vietnam);
        for (Country country : countries) {
            BY_CODE.putIfAbsent(country.code(), country);
        }
    }

    private CountryCatalog() {}

    /** Every country, Vietnam first then A-Z. */
    public static List<Country> all() {
        return List.copyOf(BY_CODE.values());
    }

    /** English name → Vietnamese name of every country, for the Vietnamese version of the country lists. */
    public static Map<String, String> vietnameseNames() {
        Map<String, String> names = new LinkedHashMap<>();
        Locale vi = new Locale("vi");
        for (Country country : BY_CODE.values()) {
            String name = new Locale("", country.code()).getDisplayCountry(vi);
            if (name != null && !name.isBlank() && !name.equals(country.code()) && !name.equals(country.name())) {
                names.put(country.name(), name);
            }
        }
        return names;
    }

    /** The country for a code such as "VN" (any case); null when the code is not in the list. */
    public static Country find(String code) {
        return code == null ? null : BY_CODE.get(code.trim().toUpperCase(Locale.ROOT));
    }

    public static boolean isVietnam(String code) {
        return VIETNAM.equalsIgnoreCase(code == null ? "" : code.trim());
    }
}
