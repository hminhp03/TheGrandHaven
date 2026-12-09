package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TC-UNIT-010 — hạn mức dùng chung của phòng (D3, L5, L6, Q6). */
class CreditCalculatorTest {

    @Test
    @DisplayName("TC-UNIT-010 Bảng quyết định remainingTotal / remainingForService / bookable / paidAllowed")
    void table() {
        int[][] rows = {
            // included, used, quota, usedSvc, remTotal, remSvc, bookable, paid
            {3, 0, 2, 0, 3, 2, 1, 0},
            {3, 2, 2, 1, 1, 1, 1, 0},
            {3, 3, 2, 1, 0, 1, 0, 1},
            {3, 2, 2, 2, 1, 0, 0, 1},   // Q6 (sua 2026-10-14): dich vu het quota, phong con buoi → DUOC tra phi
            {3, 2, 1, 0, 1, 1, 1, 0},   // L6: used gom ca No-Show
            {0, 0, 0, 0, 0, 0, 0, 1},
            {3, 1, 0, 0, 2, 0, 0, 1}};  // Q6: dich vu ngoai goi (quota 0), phong con buoi → DUOC tra phi
        CreditCalculator calc = new CreditCalculator();
        for (int[] r : rows) {
            CreditStatus s = calc.remaining(r[0], r[1], r[2], r[3]);
            String label = java.util.Arrays.toString(r);
            assertEquals(r[4], s.remainingTotal(), label);
            assertEquals(r[5], s.remainingForService(), label);
            assertEquals(r[6] == 1, s.includedBookable(), label);
            assertEquals(r[7] == 1, s.paidAllowed(), label);   // Oracle: Q6 — paidAllowed = !includedBookable
        }
    }
}
