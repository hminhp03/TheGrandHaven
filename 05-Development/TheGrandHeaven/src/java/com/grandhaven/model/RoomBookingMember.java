package com.grandhaven.model;

import java.time.LocalDateTime;

/**
 * Thực thể ánh xạ bảng [room_booking_member], lưu thành viên đi cùng của một suất ở (M2-MIG-001 DEP-M2-2).
 * 
 * Layer: Model
 * Module: 2
 * UC: BF-NEW, UC10
 * BR: Không có
 * @author Phan Hải Minh
 */
public class RoomBookingMember {
    private int roomBookingMemberId;
    private int roomBookingId;
    private int guestProfileId;
    private LocalDateTime linkedAt;

    public RoomBookingMember() {}

    public int getRoomBookingMemberId() { return roomBookingMemberId; }
    public void setRoomBookingMemberId(int roomBookingMemberId) { this.roomBookingMemberId = roomBookingMemberId; }

    public int getRoomBookingId() { return roomBookingId; }
    public void setRoomBookingId(int roomBookingId) { this.roomBookingId = roomBookingId; }

    public int getGuestProfileId() { return guestProfileId; }
    public void setGuestProfileId(int guestProfileId) { this.guestProfileId = guestProfileId; }

    public LocalDateTime getLinkedAt() { return linkedAt; }
    public void setLinkedAt(LocalDateTime linkedAt) { this.linkedAt = linkedAt; }
}
