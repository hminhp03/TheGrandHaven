package com.grandhaven.dto.response;

/**
 * Một kỳ lưu trú (phòng Checked-In) cùng người đặt, cho ô "Gói lưu trú" trên màn hình spa của lễ tân (UC15).
 *
 * <p>Layer: DTO Response · Module: 3 · UC: UC15 · BR: Không có
 *
 * @author Võ Quang Trường
 */
public final class StayChoiceDto {

    private final int roomBookingId;
    private final String packageName;
    private final String bookingCode;
    private final String villaNumber;

    public StayChoiceDto(int roomBookingId, String packageName, String bookingCode, String villaNumber) {
        this.roomBookingId = roomBookingId;
        this.packageName = packageName;
        this.bookingCode = bookingCode;
        this.villaNumber = villaNumber;
    }

    public int getRoomBookingId() { return roomBookingId; }
    public String getPackageName() { return packageName; }
    public String getBookingCode() { return bookingCode; }
    public String getVillaNumber() { return villaNumber; }
}
