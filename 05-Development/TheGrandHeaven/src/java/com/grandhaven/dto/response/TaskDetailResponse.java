package com.grandhaven.dto.response;

import java.util.List;

/**
 * ============================================================================
 * DTO CHI TIẾT NHIỆM VỤ DỌN PHÒNG VÀ CHECKLIST (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC27 (Chi tiết ca dọn phòng và danh sách checklist)
 * BR      : BR-11 (Nghiệm thu dọn dẹp)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Đóng gói thông tin thẻ nhiệm vụ, danh mục các mục checklist đã làm / chưa làm và ghi chú tiến độ.
 * ============================================================================
 */
public final class TaskDetailResponse {
    private final TaskCardResponse card;
    private final List<ChecklistItemView> checklist;
    private final Integer openReportId;
    private final String savedNote;

    public TaskDetailResponse(
            TaskCardResponse card, List<ChecklistItemView> checklist, Integer openReportId) {
        this(card, checklist, openReportId, "");
    }

    public TaskDetailResponse(
            TaskCardResponse card, List<ChecklistItemView> checklist, Integer openReportId, String savedNote) {
        this.card = card;
        this.checklist = checklist;
        this.openReportId = openReportId;
        this.savedNote = savedNote != null ? savedNote : "";
    }

    public TaskCardResponse getCard() { return card; }
    public List<ChecklistItemView> getChecklist() { return checklist; }
    public Integer getOpenReportId() { return openReportId; }
    public String getSavedNote() { return savedNote; }
}
