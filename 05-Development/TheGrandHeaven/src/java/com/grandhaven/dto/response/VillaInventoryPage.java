package com.grandhaven.dto.response;

import com.grandhaven.model.Villa;

import java.util.ArrayList;
import java.util.List;

/**
 * One page of the villa inventory (admin "Villas" tab).
 *
 * <p>Layer: DTO Response
 * <p>Module: 1
 * <p>UC: UC04
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public class VillaInventoryPage {

    /** A villa row with its category name. */
    public static class Row {
        private final Villa villa;
        private final String categoryName;

        public Row(Villa villa, String categoryName) {
            this.villa = villa;
            this.categoryName = categoryName;
        }

        public Villa getVilla() { return villa; }
        public String getCategoryName() { return categoryName; }
    }

    private final List<Row> rows;
    private final int total;
    private final int page;
    private final int pageSize;

    public VillaInventoryPage(List<Row> rows, int total, int page, int pageSize) {
        this.rows = rows != null ? rows : new ArrayList<>();
        this.total = total;
        this.page = page;
        this.pageSize = pageSize;
    }

    public List<Row> getRows() { return rows; }
    public int getTotal() { return total; }
    public int getPage() { return page; }
    public int getPageSize() { return pageSize; }
    public int getTotalPages() { return Math.max(1, (total + pageSize - 1) / pageSize); }
    public boolean isHasPrevious() { return page > 1; }
    public boolean isHasNext() { return page < getTotalPages(); }
}
