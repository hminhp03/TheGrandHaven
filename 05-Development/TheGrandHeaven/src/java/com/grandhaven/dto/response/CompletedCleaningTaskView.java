package com.grandhaven.dto.response;

import com.grandhaven.constant.CleaningTaskType;
import java.time.LocalDateTime;

/**
 * ============================================================================
 * DTO HIỂN THỊ CÔNG VIỆC DỌN PHÒNG ĐÃ HOÀN TẤT HÔM NAY (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26 (Dashboard Kanban Buồng phòng)
 * BR      : BR-08, BR-11 (Lịch sử công việc hoàn thành trong ngày)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Hiển thị danh sách các phòng đã dọn xong trong ngày kèm thời gian và tên nhân viên hoàn thành.
 * ============================================================================
 */
public final class CompletedCleaningTaskView {
    private final int taskId;
    private final String locationName;
    private final String categoryName;
    private final CleaningTaskType taskType;
    private final LocalDateTime completedAt;
    private final String completedBy;
    private final boolean spaRoom;
    private final String frontDeskStatus;
    private final String housekeepingStatus;
    private final String notes;

    public CompletedCleaningTaskView(int taskId, String locationName, String categoryName,
            CleaningTaskType taskType, LocalDateTime completedAt, String completedBy,
            boolean spaRoom, String frontDeskStatus, String housekeepingStatus) {
        this(taskId, locationName, categoryName, taskType, completedAt, completedBy,
                spaRoom, frontDeskStatus, housekeepingStatus, null);
    }

    public CompletedCleaningTaskView(int taskId, String locationName, String categoryName,
            CleaningTaskType taskType, LocalDateTime completedAt, String completedBy,
            boolean spaRoom, String frontDeskStatus, String housekeepingStatus, String notes) {
        this.taskId = taskId;
        this.locationName = locationName;
        this.categoryName = categoryName;
        this.taskType = taskType;
        this.completedAt = completedAt;
        this.completedBy = completedBy;
        this.spaRoom = spaRoom;
        this.frontDeskStatus = frontDeskStatus;
        this.housekeepingStatus = housekeepingStatus;
        this.notes = notes;
    }

    public int getTaskId() { return taskId; }
    public String getLocationName() { return locationName; }
    public String getCategoryName() { return categoryName; }
    public CleaningTaskType getTaskType() { return taskType; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public String getCompletedBy() { return completedBy; }
    public boolean isSpaRoom() { return spaRoom; }
    public String getFrontDeskStatus() { return frontDeskStatus; }
    public String getHousekeepingStatus() { return housekeepingStatus; }
    public String getNotes() { return getDisplayNotes(); }
    public String getRawNotes() { return notes; }

    /**
     * BR-08, BR-11: Trích xuất nội dung ghi chú do nhân viên nhập để hiển thị trên giao diện.
     * Xử lý cả định dạng JSON checklist ({"v":1,"checklist":[...],"note":"..."}) lẫn văn bản thuần (plain text).
     * Nếu không có ghi chú hoặc ghi chú rỗng, trả về ký tự gạch ngang "—".
     *
     * @return Chuỗi ghi chú do nhân viên nhập hoặc "—" khi không có ghi chú
     */
    public String getDisplayNotes() {
        if (notes == null) {
            return "—";
        }
        String trimmed = notes.trim();
        if (trimmed.isEmpty()) {
            return "—";
        }
        // Nếu không bắt đầu bằng { thì đây là ghi chú văn bản thuần (ví dụ: tạo từ bảo trì)
        if (!trimmed.startsWith("{")) {
            return trimmed;
        }

        // Trường hợp chuỗi JSON (chứa checklist + ghi chú bàn giao)
        int noteKeyIndex = trimmed.indexOf("\"note\":");
        if (noteKeyIndex == -1) {
            return "—";
        }

        int startVal = trimmed.indexOf('"', noteKeyIndex + 7);
        if (startVal == -1) {
            return "—";
        }
        startVal++; // Bỏ qua dấu nháy kép mở đầu giá trị

        StringBuilder extracted = new StringBuilder();
        boolean escape = false;
        for (int i = startVal; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (escape) {
                if (c == '"' || c == '\\' || c == '/') {
                    extracted.append(c);
                } else if (c == 'b') {
                    extracted.append('\b');
                } else if (c == 'f') {
                    extracted.append('\f');
                } else if (c == 'n') {
                    extracted.append('\n');
                } else if (c == 'r') {
                    extracted.append('\r');
                } else if (c == 't') {
                    extracted.append('\t');
                } else if (c == 'u' && i + 4 < trimmed.length()) {
                    try {
                        int codePoint = Integer.parseInt(trimmed.substring(i + 1, i + 5), 16);
                        extracted.append((char) codePoint);
                        i += 4;
                    } catch (NumberFormatException e) {
                        extracted.append(c);
                    }
                } else {
                    extracted.append(c);
                }
                escape = false;
            } else if (c == '\\') {
                escape = true;
            } else if (c == '"') {
                // Gặp dấu nháy kép đóng giá trị note
                break;
            } else {
                extracted.append(c);
            }
        }

        String result = extracted.toString().trim();
        return result.isEmpty() ? "—" : result;
    }

    public String getFormattedCompletedAt() {
        if (completedAt == null) {
            return "—";
        }
        return completedAt.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getTaskTypeLabel() {
        if (taskType == null) {
            return "Dọn phòng";
        }
        switch (taskType) {
            case STAYOVER_SERVICE:
                return "Dọn phòng khách đang ở";
            case DEPARTURE_CLEAN:
                return "Dọn phòng khách trả";
            case POST_MAINTENANCE_CLEAN:
                return "Dọn sau bảo trì";
            case SPA_ROOM_RESET:
                return "Dọn phòng Spa";
            default:
                return taskType.toDbValue();
        }
    }

    public String getTaskTypeLabelEn() {
        if (taskType == null) {
            return "Cleaning";
        }
        return taskType.toDbValue();
    }
}
