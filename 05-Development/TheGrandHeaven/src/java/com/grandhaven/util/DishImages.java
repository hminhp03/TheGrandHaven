package com.grandhaven.util;

import com.grandhaven.dao.impl.MenuItemDaoImpl;
import com.grandhaven.model.MenuItem;
import java.util.Collections;
import java.util.HashMap;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Ảnh món ăn mà Admin đã đặt trong Dữ liệu danh mục ({@code menu_item.image_path}) — dùng chung cho
 * sách thực đơn /dining và các trang chọn món của khách, để đổi ảnh ở Admin là cập nhật ở mọi nơi.
 * Món chưa có ảnh riêng thì dùng ảnh minh hoạ mặc định {@code images/fnb/dishes/<slug>.svg}.
 *
 * <p>Layer:   Utility
 * <p>Module:  4 — Dietary & F&B
 * <p>UC:      UC15–UC16
 * <p>BR:      Không có
 *
 * <p>Khoá tra cứu là slug của tên món (xem {@link FnbI18nUtil#dishSlug}).
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.7
 */
public final class DishImages {

    private static final long TTL_MS = 5_000L;
    /** Ảnh thật mặc định (slug → images/uploads/...) đóng gói cùng ứng dụng, dùng khi Admin/DB chưa đặt ảnh riêng. */
    private static final Map<String, String> DEFAULT_PHOTOS = loadDefaultPhotos();
    private static volatile Map<String, String> cache = DEFAULT_PHOTOS;
    private static volatile long loadedAt;

    private DishImages() {
    }

    private static Map<String, String> loadDefaultPhotos() {
        Map<String, String> map = new HashMap<>();
        try (InputStream in = DishImages.class.getResourceAsStream("/com/grandhaven/i18n/dish-photos.properties")) {
            if (in != null) {
                Properties props = new Properties();
                props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                for (String slug : props.stringPropertyNames()) {
                    String path = safe(props.getProperty(slug));
                    if (path != null) {
                        map.put(slug, path);
                    }
                }
            }
        } catch (IOException ex) {
            // Không đọc được file: dùng ảnh minh hoạ mặc định
        }
        return Collections.unmodifiableMap(map);
    }

    /** Bảng slug → đường dẫn ảnh của Admin (chỉ món có ảnh riêng), làm mới tối đa mỗi 5 giây. */
    public static Map<String, String> bySlug() {
        long now = System.currentTimeMillis();
        if (now - loadedAt < TTL_MS) {
            return cache;
        }
        synchronized (DishImages.class) {
            if (now - loadedAt < TTL_MS) {
                return cache;
            }
            try {
                List<MenuItem> items = new MenuItemDaoImpl().findAll();
                Map<String, String> map = new HashMap<>();
                for (MenuItem item : items) {
                    String path = safe(item.getImagePath());
                    if (path != null) {
                        map.putIfAbsent(FnbI18nUtil.dishSlug(item.getItemName()), path);
                    }
                }
                Map<String, String> merged = new HashMap<>(DEFAULT_PHOTOS);
                merged.putAll(map);
                cache = Collections.unmodifiableMap(merged);
            } catch (Exception ex) {
                // Không đọc được DB: giữ bảng cũ, trang vẫn dùng ảnh mặc định
            }
            loadedAt = System.currentTimeMillis();
            return cache;
        }
    }

    /** Ảnh thật mặc định đóng gói sẵn của món (theo tên), hoặc null nếu chưa có. */
    public static String defaultPhoto(String itemName) {
        return DEFAULT_PHOTOS.get(FnbI18nUtil.dishSlug(itemName));
    }

    /** Xoá bộ nhớ đệm để lần xem sau đọc lại DB ngay (gọi sau khi Admin lưu món). */
    public static void invalidate() {
        loadedAt = 0L;
    }

    /**
     * Đường dẫn ảnh của món, tính từ gốc ứng dụng (không có dấu / đầu).
     *
     * @param overrides bảng slug → ảnh của Admin (có thể null)
     * @param itemName  tên món hoặc slug
     * @return ảnh Admin đặt nếu có, nếu không thì ảnh minh hoạ mặc định
     */
    public static String image(Map<String, String> overrides, String itemName) {
        String slug = FnbI18nUtil.dishSlug(itemName);
        String custom = overrides == null ? null : safe(overrides.get(slug));
        return custom != null ? custom : "images/fnb/dishes/" + slug + ".svg";
    }

    /** Chỉ nhận đường dẫn tương đối dưới /images (cùng quy tắc với Admin), tránh http:// hay ../ */
    static String safe(String path) {
        if (path == null) {
            return null;
        }
        String p = path.trim();
        while (p.startsWith("/")) {
            p = p.substring(1);
        }
        if (p.isEmpty() || !p.startsWith("images/") || p.contains("..") || p.contains("://")
                || p.indexOf('\\') >= 0 || p.indexOf('"') >= 0 || p.indexOf('<') >= 0) {
            return null;
        }
        return p;
    }
}
