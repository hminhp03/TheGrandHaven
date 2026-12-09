package com.grandhaven.model;

/**
 * TreatmentRoom — entity bảng {@code treatment_room} (master data — Module 1 sở hữu; Module 3 chỉ đọc và khoá
 * UPDLOCK).
 *
 * <p>Layer:   Model
 * <p>Module:  3 — Spa & Therapy Scheduling (chỉ đọc)
 * <p>UC:      UC12, UC11, UC15
 * <p>BR:      BR-01 (khoá phòng trị liệu cùng transaction với therapist)
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>ADR: ADR-M3-004
 *
 * <p>Mỗi phòng thường có {@code capacity = 1}: một phòng chỉ nhận một buổi tại một thời điểm (I4). Phòng đôi có
 * {@code capacity = 2}: nhận tối đa 2 buổi trùng giờ, cùng dịch vụ và cùng một phòng villa (xem {@code RoomSharing}).
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   TreatmentRoomDaoImpl ↔ [TreatmentRoom] ↔ DB (treatment_room)
 *   → SlotFinderInput → SpaSlotFinder (UC12); SpaBookingEngine → SpaResourceLockDao.lockTreatmentRoom()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class TreatmentRoom {

    private int treatmentRoomId;
    private String roomName;
    private String roomType;
    private String status;
    private int capacity = 1;

    public TreatmentRoom() {
    }

    /** Phòng 1 chỗ ({@code capacity = 1}). */
    public TreatmentRoom(int treatmentRoomId, String roomName, String roomType, String status) {
        this(treatmentRoomId, roomName, roomType, status, 1);
    }

    public TreatmentRoom(int treatmentRoomId, String roomName, String roomType, String status, int capacity) {
        this.capacity = capacity;
        this.treatmentRoomId = treatmentRoomId;
        this.roomName = roomName;
        this.roomType = roomType;
        this.status = status;
    }

    public int getTreatmentRoomId() { return treatmentRoomId; }
    public void setTreatmentRoomId(int treatmentRoomId) { this.treatmentRoomId = treatmentRoomId; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
