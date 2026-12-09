package com.grandhaven.constant;

/**
 * Vai trò của hệ thống và tên tương ứng trong bảng {@code role}.
 *
 * Layer: Constant
 * Module: 1
 * UC: UC01, UC03
 * BR: BR-03
 * @author TheGrandHaven Team
 */
public enum RoleName {
    GUEST("Guest"),
    RECEPTIONIST("Receptionist"),
    THERAPIST("Spa Therapist"),
    CHEF("Chef"),
    ADMIN("Admin"),
    HOUSEKEEPER("Housekeeper"),
    MANAGER("Manager"),
    MAINTENANCE("Maintenance Staff");

    private final String dbName;

    RoleName(String dbName) {
        this.dbName = dbName;
    }

    public String getDbName() {
        return dbName;
    }

    public static RoleName fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim();
        for (RoleName role : values()) {
            if (role.dbName.equalsIgnoreCase(normalized)
                    || role.name().equalsIgnoreCase(normalized)) {
                return role;
            }
        }
        return null;
    }
}
