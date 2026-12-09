package com.grandhaven.util;

import java.text.MessageFormat;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.Set;

/**
 * SpaI18n — song ngữ Việt / Anh cho màn hình Module 3.
 *
 * <ul>
 *   <li>Chuỗi nằm trong {@code com/grandhaven/i18n/spa.properties} (tiếng Việt, mặc định) và
 *       {@code spa_en.properties} (tiếng Anh). File viết dạng {@code \\uXXXX} để NetBeans mở không lỗi font.</li>
 *   <li>Ngôn ngữ của request hiện tại giữ trong {@link ThreadLocal}: {@code SpaLocaleFilter} đặt khi request vào và
 *       xoá khi xong. Nhờ vậy getter nhãn của DTO / enum ({@code getStatusLabel()}, {@code getDateLabel()}…) tự ra
 *       đúng ngôn ngữ lúc JSP render, không phải đổi chữ ký Service.</li>
 *   <li>Ngoài request (unit test, job nền) → tiếng Việt.</li>
 * </ul>
 *
 * <p>Layer:   Utility
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → SpaLocaleFilter → SpaI18n.set() / messages() → JSP ({@code ${L['key']}}) → SpaI18n.clear()
 *   DTO / enum getter nhãn → [SpaI18n.t()] → com/grandhaven/i18n/spa*.properties
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaI18n {

    public static final String VI = "vi";
    public static final String EN = "en";
    public static final String BUNDLE = "com.grandhaven.i18n.spa";

    private static final Locale LOCALE_VI = Locale.forLanguageTag("vi");
    private static final ThreadLocal<Locale> CURRENT = new ThreadLocal<>();
    /** Không rơi về locale mặc định của JVM (máy cài tiếng Anh sẽ lấy nhầm spa_en). */
    private static final ResourceBundle.Control NO_FALLBACK =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    private SpaI18n() {
    }

    /**
     * Chuẩn hoá mã ngôn ngữ.
     *
     * @param lang mã ngôn ngữ từ tham số / cookie
     * @return "vi" / "en"; giá trị khác → {@code null}
     */
    public static String normalize(String lang) {
        if (lang == null) {
            return null;
        }
        String normalizedLang = lang.trim().toLowerCase(Locale.ROOT);
        return VI.equals(normalizedLang) || EN.equals(normalizedLang) ? normalizedLang : null;
    }

    /**
     * Đặt ngôn ngữ cho thread hiện tại (gọi từ filter).
     *
     * @param lang "en" → tiếng Anh; giá trị khác → tiếng Việt
     */
    public static void set(String lang) {
        CURRENT.set(EN.equals(normalize(lang)) ? Locale.ENGLISH : LOCALE_VI);
    }

    /** Xoá ngôn ngữ của thread hiện tại (filter gọi khi request xong). */
    public static void clear() {
        CURRENT.remove();
    }

    /**
     * Thread hiện tại đã được đặt ngôn ngữ chưa.
     *
     * @return {@code true} nếu đã gọi {@link #set(String)} và chưa {@link #clear()}
     */
    public static boolean isSet() {
        return CURRENT.get() != null;
    }

    /**
     * Locale của thread hiện tại.
     *
     * @return locale đã đặt; chưa đặt → tiếng Việt
     */
    public static Locale locale() {
        Locale currentLocale = CURRENT.get();
        return currentLocale == null ? LOCALE_VI : currentLocale;
    }

    /**
     * Mã ngôn ngữ của thread hiện tại.
     *
     * @return "vi" hoặc "en"
     */
    public static String lang() {
        return EN.equals(locale().getLanguage()) ? EN : VI;
    }

    /**
     * Ngôn ngữ hiện tại có phải tiếng Anh.
     *
     * @return {@code true} khi đang hiển thị tiếng Anh
     */
    public static boolean isEnglish() {
        return EN.equals(lang());
    }

    /**
     * Bundle chuỗi theo ngôn ngữ của thread hiện tại.
     *
     * @return bundle {@code spa} / {@code spa_en}
     */
    public static ResourceBundle bundle() {
        return bundle(lang());
    }

    /**
     * Bundle chuỗi theo ngôn ngữ chỉ định (không rơi về locale mặc định của JVM).
     *
     * @param lang "en" → {@code spa_en}; giá trị khác → {@code spa}
     * @return bundle tương ứng
     */
    public static ResourceBundle bundle(String lang) {
        Locale targetLocale = EN.equals(normalize(lang)) ? Locale.ENGLISH : LOCALE_VI;
        return ResourceBundle.getBundle(BUNDLE, targetLocale, SpaI18n.class.getClassLoader(), NO_FALLBACK);
    }

    /**
     * Chuỗi theo khoá; thiếu khoá → "??khoá??" để dễ thấy khi test màn hình.
     *
     * @param key khoá trong file properties
     * @return chuỗi theo ngôn ngữ hiện tại
     */
    public static String t(String key) {
        try {
            return bundle().getString(key);
        } catch (MissingResourceException e) {
            return "??" + key + "??";
        }
    }

    /**
     * Chuỗi có tham số {0}, {1}… theo {@link MessageFormat} (dấu ' trong mẫu phải viết thành '').
     *
     * @param key  khoá trong file properties
     * @param args giá trị thay vào {0}, {1}…
     * @return chuỗi đã thay tham số
     */
    public static String t(String key, Object... args) {
        String pattern = t(key);
        if (args == null || args.length == 0) {
            return pattern;
        }
        MessageFormat messageFormat = new MessageFormat(pattern, locale());
        return messageFormat.format(plain(args));
    }

    /** Tham số số in nguyên dạng (MessageFormat mặc định sẽ in 1.234 / 1,234 theo locale). */
    private static Object[] plain(Object[] args) {
        Object[] plainArgs = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            plainArgs[i] = args[i] instanceof Number ? String.valueOf(args[i]) : args[i];
        }
        return plainArgs;
    }

    /**
     * Bảng chuỗi cho JSP: {@code ${L['booking.title']}}, có tham số: {@code ${L.f('key', a, b)}}.
     *
     * @return map chỉ đọc bọc {@link #t(String)}
     */
    public static Messages messages() {
        return new Messages();
    }

    /** Map chỉ đọc bọc {@link #t(String)} — EL đọc bằng {@code L['key']}. */
    public static final class Messages extends AbstractMap<String, String> {

        @Override
        public String get(Object key) {
            return t(String.valueOf(key));
        }

        @Override
        public boolean containsKey(Object key) {
            return key != null && bundle().containsKey(String.valueOf(key));
        }

        @Override
        public Set<Entry<String, String>> entrySet() {
            return Collections.emptySet();
        }

        /**
         * Chuỗi có tham số cho EL: {@code ${L.f('key', a, b)}}.
         *
         * @param key  khoá trong file properties
         * @param args giá trị thay vào {0}, {1}…
         * @return chuỗi đã thay tham số
         */
        public String f(String key, Object... args) {
            return t(key, args);
        }
    }
}
