package com.grandhaven.dto.request;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * ============================================================================
 * DTO YÊU CẦU HOÀN TẤT NHIỆM VỤ DỌN PHÒNG (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Request
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC27 (Dọn phòng theo Checklist tiêu chuẩn AHLA)
 * BR      : BR-11 (Nghiệm thu buồng phòng đầy đủ checklist)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Chứa taskId, danh sách các mục checklist đã thực hiện và ghi chú hiện trường.
 * - Dùng để truyền dữ liệu từ form hoàn thành nhiệm vụ dọn phòng vào Service xử lý.
 * ============================================================================
 */
public final class CompleteTaskRequest {
    private final int taskId;
    private final Set<String> checkedItems;
    private final String note;

    public CompleteTaskRequest(int taskId, Set<String> checkedItems, String note) {
        if (taskId <= 0 || note != null && note.length() > 500) {
            throw new IllegalArgumentException("Invalid task completion data");
        }
        this.taskId = taskId;
        this.checkedItems = checkedItems == null
                ? Collections.emptySet()
                : Collections.unmodifiableSet(new LinkedHashSet<>(checkedItems));
        this.note = note == null ? "" : note.trim();
    }

    public int getTaskId() { return taskId; }
    public Set<String> getCheckedItems() { return checkedItems; }
    public String getNote() { return note; }
}
