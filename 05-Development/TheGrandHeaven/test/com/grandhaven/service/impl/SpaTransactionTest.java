package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.dto.request.SpaBookingRequest;
import com.grandhaven.spa.support.BusinessException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TC-UNIT-021 — khung transaction: ánh xạ lỗi SQL Server (ADR-M3-001). */
class SpaTransactionTest {

    private static String bookWithFailure(FakeSpaDb db, int errorCode) {
        db.failOn.put("lockTherapist", new SQLException("simulated", "40001", errorCode));
        return assertThrows(BusinessException.class, () -> db.services(FakeSpaDb.clockBase()).guest()
                .bookIncludedSession(1002, 102, new SpaBookingRequest(11, LocalDateTime.parse("2026-10-21T10:00"), 21,
                        null))).getCode();
    }

    @Test
    @DisplayName("TC-UNIT-021 1205 / 1222 → M3-007; lỗi khác → M3-017; luôn rollback, trả LOCK_TIMEOUT, đóng connection")
    void sqlErrorMapping() {
        for (int[] row : new int[][] {{1205, 7}, {1222, 7}, {547, 17}}) {
            FakeSpaDb db = FakeSpaDb.fixture();
            assertEquals(row[1] == 7 ? "M3-007" : "M3-017", bookWithFailure(db, row[0]));
            assertTrue(db.calls.contains("rollback"));
            assertTrue(db.calls.contains("sql:SET LOCK_TIMEOUT -1"));
            assertTrue(db.calls.contains("autoCommit:true"));
            assertTrue(db.calls.contains("close"));
            assertEquals(0, db.countCalls("insert"));
            assertTrue(db.indexOfCall("sql:SET LOCK_TIMEOUT 5000") < db.indexOfCall("lockRoomBooking"));
        }
    }
}
