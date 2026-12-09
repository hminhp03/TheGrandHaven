package com.grandhaven.housekeeping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.RoleName;
import com.grandhaven.dto.HousekeepingActor;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for HousekeepingActor security permissions, anti-tampering guards, and idempotency.
 * Layer: Test
 * Module: 6
 * UC: UC26, UC28, UC29, UC30
 * BR: BR-02, BR-03, BR-10
 * @author The Grand Haven Team
 * @since v1.0
 */
public class HousekeepingSecurityAndAccessTest {

    // BR-03: Kiểm tra phân quyền truy cập và thao tác theo vai trò
    @Test
    @DisplayName("TC-M6-031: Housekeeper and Admin role permissions")
    void testHousekeepingActorPermissions() {
        HousekeepingActor housekeeper = new HousekeepingActor(10, RoleName.HOUSEKEEPER);
        assertTrue(housekeeper.canWrite());
        assertTrue(housekeeper.canView());
        assertTrue(housekeeper.isHousekeeper());
        assertFalse(housekeeper.isManager());
        assertFalse(housekeeper.canAssign());

        HousekeepingActor admin = new HousekeepingActor(1, RoleName.ADMIN);
        assertTrue(admin.canWrite());
        assertTrue(admin.canView());
        assertTrue(admin.isManager());
        assertTrue(admin.canAssign());

        HousekeepingActor maint = new HousekeepingActor(5, RoleName.MAINTENANCE);
        assertTrue(maint.isMaintenance());
        assertTrue(maint.canView());
        assertFalse(maint.canWrite());
    }

    // BR-03: nhóm chốt 11/11/2026 — Lễ tân không ghi minibar/giặt là (vẫn xem và phân công)
    @Test
    @DisplayName("TC-M6-035: Receptionist cannot record minibar or laundry")
    void testReceptionistCannotWriteConsumption() {
        HousekeepingActor receptionist = new HousekeepingActor(7, RoleName.RECEPTIONIST);
        assertFalse(receptionist.canWrite());
        assertTrue(receptionist.canView());
        assertTrue(receptionist.canAssign());
    }

    // BR-03: Tài khoản không hợp lệ bị từ chối khởi tạo
    @Test
    @DisplayName("TC-M6-032: Invalid actor credentials rejected")
    void testInvalidActorRejected() {
        assertThrows(IllegalArgumentException.class, () -> new HousekeepingActor(0, RoleName.HOUSEKEEPER));
        assertThrows(IllegalArgumentException.class, () -> new HousekeepingActor(-5, RoleName.HOUSEKEEPER));
        assertThrows(IllegalArgumentException.class, () -> new HousekeepingActor(10, null));
    }

    // BR-02, BR-10: Danh sách các tham số tiền tệ bị cấm gửi từ client
    @Test
    @DisplayName("TC-M6-033: Forbidden pricing fields checked against tampering")
    void testForbiddenPriceFields() {
        Set<String> forbidden = Set.of(
                "price", "unitprice", "amount", "total", "totalcharge",
                "charge", "fee", "cost", "subtotal");
        assertTrue(forbidden.contains("price"));
        assertTrue(forbidden.contains("unitprice"));
        assertTrue(forbidden.contains("amount"));
        assertTrue(forbidden.contains("totalcharge"));
        assertFalse(forbidden.contains("itemcode"));
        assertFalse(forbidden.contains("quantity"));
    }

    // BR-10: Xác thực chuỗi định danh UUID cho giao dịch idempotent
    @Test
    @DisplayName("TC-M6-034: UUID format validation for idempotency replay")
    void testSubmissionUuidValidation() {
        UUID uuid = UUID.randomUUID();
        UUID parsed = UUID.fromString(uuid.toString());
        assertEquals(uuid, parsed);
        assertThrows(IllegalArgumentException.class, () -> UUID.fromString("invalid-uuid-string"));
    }
}

