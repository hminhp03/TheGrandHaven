package com.grandhaven.housekeeping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.CleaningChecklist;
import com.grandhaven.constant.CleaningTaskType;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for UC27 cleaning sanitation checklist items and completion validation.
 * Layer: Test
 * Module: 6
 * UC: UC27
 * BR: BR-11
 * @author The Grand Haven Team
 * @since v1.0
 */
public class CleaningChecklistTest {

    // BR-11: Departure clean requires 7 distinct checklist items
    @Test
    @DisplayName("TC-M6-009: Departure clean checklist contains all 7 standard guestroom items")
    void testDepartureCleanChecklistItems() {
        List<CleaningChecklist> items = CleaningChecklist.itemsFor(CleaningTaskType.DEPARTURE_CLEAN);
        assertEquals(7, items.size());
        assertTrue(items.contains(CleaningChecklist.BED_LINEN));
        assertTrue(items.contains(CleaningChecklist.BATHROOM_SANITIZED));
        assertTrue(items.contains(CleaningChecklist.FLOOR_DUST));
        assertTrue(items.contains(CleaningChecklist.AMENITIES_RESTOCKED));
        assertTrue(items.contains(CleaningChecklist.MINIBAR_CHECKED));
        assertTrue(items.contains(CleaningChecklist.EQUIPMENT_CHECKED));
        assertTrue(items.contains(CleaningChecklist.WASTE_REMOVED));
        assertFalse(items.contains(CleaningChecklist.TREATMENT_BED_SANITIZED));
    }

    // BR-11: Stayover service does not require equipment check
    @Test
    @DisplayName("TC-M6-010: Stayover service checklist contains 6 items, omitting EQUIPMENT_CHECKED")
    void testStayoverChecklistItems() {
        List<CleaningChecklist> items = CleaningChecklist.itemsFor(CleaningTaskType.STAYOVER_SERVICE);
        assertEquals(6, items.size());
        assertTrue(items.contains(CleaningChecklist.BED_LINEN));
        assertTrue(items.contains(CleaningChecklist.BATHROOM_SANITIZED));
        assertTrue(items.contains(CleaningChecklist.FLOOR_DUST));
        assertTrue(items.contains(CleaningChecklist.AMENITIES_RESTOCKED));
        assertTrue(items.contains(CleaningChecklist.MINIBAR_CHECKED));
        assertTrue(items.contains(CleaningChecklist.WASTE_REMOVED));
        assertFalse(items.contains(CleaningChecklist.EQUIPMENT_CHECKED));
    }

    // BR-11: Post maintenance clean does not require minibar check
    @Test
    @DisplayName("TC-M6-011: Post-maintenance clean requires 6 items, omitting MINIBAR_CHECKED")
    void testPostMaintenanceChecklistItems() {
        List<CleaningChecklist> items = CleaningChecklist.itemsFor(CleaningTaskType.POST_MAINTENANCE_CLEAN);
        assertEquals(6, items.size());
        assertTrue(items.contains(CleaningChecklist.BED_LINEN));
        assertTrue(items.contains(CleaningChecklist.BATHROOM_SANITIZED));
        assertTrue(items.contains(CleaningChecklist.FLOOR_DUST));
        assertTrue(items.contains(CleaningChecklist.AMENITIES_RESTOCKED));
        assertTrue(items.contains(CleaningChecklist.EQUIPMENT_CHECKED));
        assertTrue(items.contains(CleaningChecklist.WASTE_REMOVED));
        assertFalse(items.contains(CleaningChecklist.MINIBAR_CHECKED));
    }

    // BR-11: Spa room reset requires treatment bed sanitized
    @Test
    @DisplayName("TC-M6-012: Spa room reset checklist includes TREATMENT_BED_SANITIZED")
    void testSpaResetChecklistItems() {
        List<CleaningChecklist> items = CleaningChecklist.itemsFor(CleaningTaskType.SPA_ROOM_RESET);
        assertEquals(5, items.size());
        assertTrue(items.contains(CleaningChecklist.TREATMENT_BED_SANITIZED));
        assertTrue(items.contains(CleaningChecklist.FLOOR_DUST));
        assertTrue(items.contains(CleaningChecklist.AMENITIES_RESTOCKED));
        assertTrue(items.contains(CleaningChecklist.EQUIPMENT_CHECKED));
        assertTrue(items.contains(CleaningChecklist.WASTE_REMOVED));
        assertFalse(items.contains(CleaningChecklist.BED_LINEN));
        assertFalse(items.contains(CleaningChecklist.MINIBAR_CHECKED));
    }

    // BR-11: missing() method accurately detects uncompleted checklist items
    @Test
    @DisplayName("TC-M6-013: Detection of missing checklist items prevents premature completion")
    void testMissingItemsDetection() {
        Set<String> checked = new HashSet<>();
        checked.add("BED_LINEN");
        checked.add("BATHROOM_SANITIZED");

        Set<String> missing = CleaningChecklist.missing(CleaningTaskType.DEPARTURE_CLEAN, checked);
        assertEquals(5, missing.size());
        assertTrue(missing.contains("FLOOR_DUST"));
        assertTrue(missing.contains("AMENITIES_RESTOCKED"));
        assertTrue(missing.contains("MINIBAR_CHECKED"));
        assertTrue(missing.contains("EQUIPMENT_CHECKED"));
        assertTrue(missing.contains("WASTE_REMOVED"));

        // When all required items are checked:
        for (CleaningChecklist item : CleaningChecklist.itemsFor(CleaningTaskType.DEPARTURE_CLEAN)) {
            checked.add(item.name());
        }
        Set<String> noMissing = CleaningChecklist.missing(CleaningTaskType.DEPARTURE_CLEAN, checked);
        assertTrue(noMissing.isEmpty());
    }

    @Test
    @DisplayName("TC-M6-014: Validation of valid and invalid checklist codes")
    void testCodeValidation() {
        assertTrue(CleaningChecklist.containsCode("BED_LINEN"));
        assertTrue(CleaningChecklist.containsCode("TREATMENT_BED_SANITIZED"));
        assertFalse(CleaningChecklist.containsCode("INVALID_CHECK"));
        assertFalse(CleaningChecklist.containsCode(null));
    }
}

