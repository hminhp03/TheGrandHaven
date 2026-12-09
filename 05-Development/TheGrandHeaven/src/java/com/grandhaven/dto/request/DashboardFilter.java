package com.grandhaven.dto.request;

/**
 * ============================================================================
 * DTO BỘ LỌC BẢNG ĐIỀU KHIỂN BUỒNG PHÒNG (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Request
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26 (Dashboard Kanban Buồng phòng)
 * BR      : BR-08 (Lọc theo khu vực và trạng thái ưu tiên)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Chứa các tiêu chí lọc: Khu vực (Zone), Hạng phòng (Villa Category), Chỉ xem việc của tôi (Mine Only).
 * ============================================================================
 */
public final class DashboardFilter {
    private final Integer villaCategoryId;
    private final String zone;
    private final boolean includeVillas;
    private final boolean includeSpaRooms;
    private final boolean mineOnly;
    private final String scope;

    public DashboardFilter(Integer villaCategoryId, String zone, String scope) {
        if (villaCategoryId != null && villaCategoryId <= 0) {
            throw new IllegalArgumentException("Villa category must be positive");
        }
        this.villaCategoryId = villaCategoryId;
        this.zone = normalize(zone);
        String s = (scope == null) ? "all" : scope.trim().toLowerCase();
        this.scope = s;
        if ("mine".equals(s)) {
            this.includeVillas = true;
            this.includeSpaRooms = false;
            this.mineOnly = true;
        } else {
            // "all", "villas" or fallback
            this.includeVillas = true;
            this.includeSpaRooms = false;
            this.mineOnly = false;
        }
    }

    public DashboardFilter(Integer villaCategoryId) {
        this(villaCategoryId, null, "all");
    }

    public Integer getVillaCategoryId() {
        return villaCategoryId;
    }

    public String getZone() { return zone; }
    public boolean isIncludeVillas() { return includeVillas; }
    public boolean isIncludeSpaRooms() { return includeSpaRooms; }
    public boolean isMineOnly() { return mineOnly; }
    public String getScope() { return scope; }

    private static String normalize(String value) {
        if (value == null || value.trim().isEmpty() || "all".equalsIgnoreCase(value.trim())) {
            return null;
        }
        String normalized = value.trim();
        if (normalized.length() > 50) {
            return normalized.substring(0, 50);
        }
        return normalized;
    }
}
