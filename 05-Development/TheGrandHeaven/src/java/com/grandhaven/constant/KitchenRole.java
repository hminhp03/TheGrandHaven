package com.grandhaven.constant;

/**
 * KitchenRole — Ai đang dùng màn bếp và được làm bước nào của đơn món.
 *
 * <p>Layer:   Constant
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC17, UC18, UC20
 * <p>BR:      BR-03 (chỉ Chef thấy dị ứng / chế độ ăn)
 * <p>Actor:   Chef, F&amp;B Staff, Admin
 *
 * <p>Chef nấu: Ordered → Preparing → Ready for Delivery. F&amp;B Staff mang món: Ready for Delivery → Delivered,
 * không thấy dữ liệu sức khoẻ. Admin có toàn quyền thao tác để điều phối khi cần. Role {@code F&B Staff} chưa có trong {@code RoleName} (Module 1);
 * role và tài khoản mẫu (nina@staff.com) nằm trong {@code 03-Design/Database/resort.sql} (spec M4 §0.7).
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.5
 */
public enum KitchenRole {
    CHEF("Chef"),
    FNB_STAFF("F&B Staff"),
    VIEWER("Admin");

    private final String dbName;

    KitchenRole(String dbName) {
        this.dbName = dbName;
    }

    /** Giá trị {@code role.role_name} trong DB (cũng là {@code session.role} sau đăng nhập). */
    public String getDbName() {
        return dbName;
    }

    /**
     * Đọc role trong session.
     *
     * @param sessionRole giá trị {@code session.getAttribute("role")}
     * @return vai trò bếp; {@code null} nếu tài khoản không được vào màn bếp
     */
    public static KitchenRole fromSessionRole(Object sessionRole) {
        if (sessionRole == null) {
            return null;
        }
        String clean = sessionRole.toString().trim();
        for (KitchenRole role : values()) {
            if (role.dbName.equalsIgnoreCase(clean)) {
                return role;
            }
        }
        return null;
    }

    /** Chef hoặc Admin: bắt đầu nấu, báo nấu xong. */
    public boolean canCook() {
        return this == CHEF || this == VIEWER;
    }

    /** F&amp;B Staff hoặc Admin: báo đã mang món tới villa. */
    public boolean canDeliver() {
        return this == FNB_STAFF || this == VIEWER;
    }

    /** BR-03: F&amp;B Staff không thấy dị ứng / chế độ ăn (chỉ cần mã đơn, villa, món, giờ). */
    public boolean seesHealth() {
        return this != FNB_STAFF;
    }

    /**
     * Vai trò này có được chuyển đơn sang {@code next} không.
     *
     * @param next trạng thái muốn chuyển tới
     * @return Chef: Preparing, Ready for Delivery; F&amp;B Staff: Delivered; Admin: mọi bước vận hành
     */
    public boolean mayMoveTo(MealOrderStatus next) {
        if (next == null) {
            return false;
        }
        return switch (this) {
            case CHEF -> next == MealOrderStatus.PREPARING || next == MealOrderStatus.READY_FOR_DELIVERY;
            case FNB_STAFF -> next == MealOrderStatus.DELIVERED || next == MealOrderStatus.RETURNED;
            case VIEWER -> next == MealOrderStatus.PREPARING
                    || next == MealOrderStatus.READY_FOR_DELIVERY
                    || next == MealOrderStatus.DELIVERED
                    || next == MealOrderStatus.RETURNED;
        };
    }
}
