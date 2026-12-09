package com.grandhaven.util;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * I18n - Utility quản lý đa ngôn ngữ (Tiếng Việt / English) cho The Grand Haven.
 * Tải trực tiếp properties dưới định dạng UTF-8, cung cấp Map cho EL trong JSP.
 *
 * Layer: Utility
 * Module: 1 & 6
 * UC: UC01A (Language Preference)
 * BR: Không có
 * @author TheGrandHaven Team
 */
public final class I18n {

    private static final Map<String, Map<String, String>> CACHE = new ConcurrentHashMap<>();

    private I18n() {}

    /**
     * Lấy bản đồ các chuỗi i18n cho ngôn ngữ chỉ định ("en" hoặc "vi").
     */
    public static Map<String, String> getBundleMap(String lang) {
        String normalized = "vi".equalsIgnoreCase(lang) ? "vi" : "en";
        return CACHE.computeIfAbsent(normalized, I18n::loadMap);
    }

    /**
     * Định dạng chuỗi có tham số (tương tự MessageFormat.format).
     */
    public static String format(String pattern, Object... args) {
        if (pattern == null) return "";
        if (args == null || args.length == 0) return pattern;
        try {
            return MessageFormat.format(pattern, args);
        } catch (Exception e) {
            return pattern;
        }
    }

    /**
     * Xóa cache khi cần tải lại properties.
     */
    public static void clearCache() {
        CACHE.clear();
    }

    private static Map<String, String> loadMap(String lang) {
        Map<String, String> map = new HashMap<>();

        // 1. Nạp file cơ sở messages.properties (English fallback)
        loadPropertiesIntoMap("messages.properties", map);

        // 2. Nạp đè file ngôn ngữ chuyên biệt (messages_vi.properties hoặc messages_en.properties)
        String specific = "vi".equals(lang) ? "messages_vi.properties" : "messages_en.properties";
        loadPropertiesIntoMap(specific, map);

        return Collections.unmodifiableMap(map);
    }

    private static void loadPropertiesIntoMap(String resourceName, Map<String, String> targetMap) {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl == null) {
            cl = I18n.class.getClassLoader();
        }

        try (InputStream in = cl.getResourceAsStream(resourceName)) {
            if (in != null) {
                try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    Properties props = new Properties();
                    props.load(reader);
                    for (String key : props.stringPropertyNames()) {
                        targetMap.put(key, props.getProperty(key));
                    }
                }
            }
        } catch (Exception e) {
            // Không ngắt luồng ứng dụng nếu thiếu file phụ trợ
        }
    }
}
