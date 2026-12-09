package com.grandhaven.dto.response;

import com.grandhaven.constant.SlotStatus;
import com.grandhaven.util.SpaFormat;
import java.time.LocalDateTime;

/**
 * SlotDto — một khung giờ trên lưới đặt lịch. Khung chọn được ({@code AVAILABLE} / {@code LAST_ONE}) đã gắn một
 * therapist (khách thấy tên — UC11 bước 5); khung không chọn được ({@code FULL} / {@code YOUR_BOOKING}) không có
 * therapist và chỉ để hiển thị (Q13).
 *
 * <p>KHÔNG có {@code treatmentRoomId}: phòng chọn lúc khoá (ADR-M3-001). Khung hết chỗ không lộ therapist nào bận.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC12, UC15
 * <p>BR:      BR-01 (số chỗ = min(therapist rảnh, phòng trống))
 * <p>Actor:   Guest, Receptionist
 *
 * <p>Spec: TS §8.3, Q13
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSlotFinder → [SlotDto] → SlotFinderResult → SlotSearchResponse → spa-time-slot.jsp / reception-spa.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SlotDto {

    /** Ranh giới nhóm Sáng / Chiều — khớp giờ đổi ca 1 → ca 2 (13:00, {@code resort.sql} mục 5b). */
    private static final int AFTERNOON_FROM_HOUR = 13;
    /** Ranh giới nhóm Chiều / Tối — khớp giờ đổi ca 2 → ca 3 (17:00). */
    private static final int EVENING_FROM_HOUR = 17;

    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final int therapistAccountId;
    private final String therapistName;
    private final int gridIndex;
    private final SlotStatus status;
    private final int capacity;
    private final int freeTherapistCount;
    private final int freeRoomCount;
    /** Liệu trình đôi (Q14): therapist của người thứ hai; {@code 0} với buổi một người. */
    private final int partnerTherapistAccountId;
    private final String partnerTherapistName;

    /**
     * Khung chọn được, đã gắn therapist gợi ý.
     *
     * @param gridIndex          thứ tự khung trên lưới trong ngày (tính từ {@code openTime}, bắt đầu từ 0)
     * @param startTime          giờ bắt đầu
     * @param endTime            giờ kết thúc
     * @param therapistAccountId therapist được gợi ý
     * @param therapistName      tên therapist hiển thị
     * @param freeTherapistCount số therapist rảnh ở khung này
     * @param freeRoomCount      số phòng đúng hạng mục còn trống ở khung này
     * @return khung {@code AVAILABLE} (≥ 2 chỗ) hoặc {@code LAST_ONE} (1 chỗ)
     */
    public static SlotDto bookable(int gridIndex, LocalDateTime startTime, LocalDateTime endTime,
            int therapistAccountId, String therapistName, int freeTherapistCount, int freeRoomCount) {
        int capacity = Math.min(freeTherapistCount, freeRoomCount);
        return new SlotDto(gridIndex, startTime, endTime, therapistAccountId, therapistName,
                SlotStatus.ofCapacity(capacity), capacity, freeTherapistCount, freeRoomCount);
    }

    /**
     * Liệu trình đôi (Q14): khung chọn được cho CẢ CẶP — hai therapist khác nhau, một phòng đôi trống hẳn.
     * Số chỗ = số cặp còn xếp được = min(số therapist rảnh / 2, số phòng đôi trống).
     *
     * @param gridIndex                 thứ tự khung trên lưới trong ngày
     * @param startTime                 giờ bắt đầu
     * @param endTime                   giờ kết thúc
     * @param therapistAccountId        therapist gợi ý cho người thứ nhất
     * @param therapistName             tên therapist thứ nhất
     * @param partnerTherapistAccountId therapist gợi ý cho người thứ hai
     * @param partnerTherapistName      tên therapist thứ hai
     * @param freeTherapistCount        số therapist rảnh ở khung này
     * @param freeRoomCount             số phòng đôi còn trống ở khung này
     * @return khung {@code AVAILABLE} / {@code LAST_ONE}
     */
    public static SlotDto bookablePair(int gridIndex, LocalDateTime startTime, LocalDateTime endTime,
            int therapistAccountId, String therapistName, int partnerTherapistAccountId, String partnerTherapistName,
            int freeTherapistCount, int freeRoomCount) {
        int capacity = Math.min(freeTherapistCount / 2, freeRoomCount);
        return new SlotDto(gridIndex, startTime, endTime, therapistAccountId, therapistName,
                SlotStatus.ofCapacity(capacity), capacity, freeTherapistCount, freeRoomCount,
                partnerTherapistAccountId, partnerTherapistName);
    }

    /**
     * Khung không chọn được — chỉ để hiển thị, không gắn therapist.
     *
     * @param gridIndex          thứ tự khung trên lưới trong ngày (tính từ {@code openTime}, bắt đầu từ 0)
     * @param startTime          giờ bắt đầu
     * @param endTime            giờ kết thúc
     * @param status             {@code FULL} hoặc {@code YOUR_BOOKING}
     * @param freeTherapistCount số therapist rảnh (cho lễ tân xem lý do hết chỗ)
     * @param freeRoomCount      số phòng còn trống (cho lễ tân xem lý do hết chỗ)
     * @return khung không có therapist, số chỗ = 0
     */
    public static SlotDto unavailable(int gridIndex, LocalDateTime startTime, LocalDateTime endTime,
            SlotStatus status, int freeTherapistCount, int freeRoomCount) {
        if (status.isBookable()) {
            throw new IllegalArgumentException("unavailable slot needs FULL or YOUR_BOOKING, got " + status);
        }
        return new SlotDto(gridIndex, startTime, endTime, 0, null, status, 0, freeTherapistCount, freeRoomCount);
    }

    private SlotDto(int gridIndex, LocalDateTime startTime, LocalDateTime endTime, int therapistAccountId,
            String therapistName, SlotStatus status, int capacity, int freeTherapistCount, int freeRoomCount) {
        this(gridIndex, startTime, endTime, therapistAccountId, therapistName, status, capacity, freeTherapistCount,
                freeRoomCount, 0, null);
    }

    private SlotDto(int gridIndex, LocalDateTime startTime, LocalDateTime endTime, int therapistAccountId,
            String therapistName, SlotStatus status, int capacity, int freeTherapistCount, int freeRoomCount,
            int partnerTherapistAccountId, String partnerTherapistName) {
        this.partnerTherapistAccountId = partnerTherapistAccountId;
        this.partnerTherapistName = partnerTherapistName;
        this.gridIndex = gridIndex;
        this.startTime = startTime;
        this.endTime = endTime;
        this.therapistAccountId = therapistAccountId;
        this.therapistName = therapistName;
        this.status = status;
        this.capacity = capacity;
        this.freeTherapistCount = freeTherapistCount;
        this.freeRoomCount = freeRoomCount;
    }

    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public int getTherapistAccountId() { return therapistAccountId; }
    public String getTherapistName() { return therapistName; }
    /** Thứ tự khung trên lưới trong ngày — hai khung liền nhau khi chỉ số liền nhau. */
    public int getGridIndex() { return gridIndex; }
    public SlotStatus getStatus() { return status; }
    /** Số chỗ còn lại = min(therapist rảnh, phòng trống); 0 với khung không chọn được. */
    public int getCapacity() { return capacity; }
    public int getFreeTherapistCount() { return freeTherapistCount; }
    public int getFreeRoomCount() { return freeRoomCount; }
    /** Liệu trình đôi: therapist của người thứ hai ({@code 0} với buổi một người). */
    public int getPartnerTherapistAccountId() { return partnerTherapistAccountId; }
    public String getPartnerTherapistName() { return partnerTherapistName; }
    /** Khung của một cặp liệu trình đôi. */
    public boolean isCouple() { return partnerTherapistAccountId > 0; }

    /** Tên therapist hiển thị: "Lan" hoặc, với liệu trình đôi, "Lan &amp; Mai". */
    public String getTherapistLabel() {
        if (!isCouple()) {
            return therapistName;
        }
        return therapistName + " & " + partnerTherapistName;
    }

    /** Giá trị gửi lên form: {@code <giờ>|<therapist>} hoặc, với liệu trình đôi, {@code <giờ>|<therapist>|<therapist 2>}. */
    public String getSlotValue() {
        String value = getStartIso() + "|" + therapistAccountId;
        return isCouple() ? value + "|" + partnerTherapistAccountId : value;
    }

    /** Khung có chọn được không ({@code AVAILABLE} / {@code LAST_ONE}). */
    public boolean isBookable() { return status.isBookable(); }
    /** Giá trị gửi lên form: {@code 2026-10-21T10:30}. */
    public String getStartIso() { return startTime.toString(); }
    /** Giờ bắt đầu, vd "10:30". */
    public String getTimeLabel() { return SpaFormat.time(startTime); }
    /** Khoảng giờ, vd "10:30 – 11:30". */
    public String getRangeLabel() { return SpaFormat.range(startTime, endTime); }

    /** Buổi trong ngày để nhóm slot, khớp ca làm: sáng (&lt; 13h), chiều (13h–17h), tối (từ 17h). */
    public String getPeriod() {
        int startHour = startTime.getHour();
        return startHour < AFTERNOON_FROM_HOUR ? "MORNING" : (startHour < EVENING_FROM_HOUR ? "AFTERNOON" : "EVENING");
    }
}
