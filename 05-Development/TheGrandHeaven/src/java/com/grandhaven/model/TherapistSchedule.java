package com.grandhaven.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * TherapistSchedule — entity bảng {@code therapist_schedule}, ca làm do {@code resort.sql} sinh sẵn (Q11).
 *
 * <p>Module 3 chỉ đọc. Hiện truy vấn tìm slot đọc ca làm qua read model {@code TherapistShift}
 * (Q-SHIFT), chưa có DAO nào trả về class này.
 *
 * <p>Layer:   Model
 * <p>Module:  3 — Spa & Therapy Scheduling (chỉ đọc)
 * <p>UC:      UC12
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (therapist_schedule) ↔ [TherapistSchedule]   (TherapistScheduleDaoImpl dùng TherapistShift thay thế)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class TherapistSchedule {

    private int scheduleId;
    private int therapistAccountId;
    private LocalDate workDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean available;

    public int getScheduleId() { return scheduleId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }

    public int getTherapistAccountId() { return therapistAccountId; }
    public void setTherapistAccountId(int therapistAccountId) { this.therapistAccountId = therapistAccountId; }

    public LocalDate getWorkDate() { return workDate; }
    public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
