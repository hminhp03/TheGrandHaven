package com.grandhaven.dto.response;

/**
 * Một người có hồ sơ sức khỏe có thể xoá ở trang tổng quan hồ sơ sức khỏe: tên, gói lưu trú và số dòng còn dữ liệu.
 * {@code ended} = kỳ lưu trú đã kết thúc (chỉ khi đó mới xoá được); gói đang lưu trú vẫn hiện nhưng không chọn được.
 *
 * <p>Layer: DTO
 * <p>Module: 1
 * <p>UC: UC05
 * <p>BR: BR-04
 *
 * @author TheGrandHaven Team
 */
public class CompanionDeleteTarget {

    private final String name;
    private final int bookingId;
    private final int declarationId;
    private final String packageName;
    private final String bookingCode;
    private final String villaNumber;
    private final int rows;
    private final boolean ended;

    public CompanionDeleteTarget(String name, int bookingId, int declarationId, String packageName, String bookingCode,
            String villaNumber, int rows, boolean ended) {
        this.name = name;
        this.bookingId = bookingId;
        this.declarationId = declarationId;
        this.packageName = packageName;
        this.bookingCode = bookingCode;
        this.villaNumber = villaNumber;
        this.rows = rows;
        this.ended = ended;
    }

    public String getName() { return name; }
    public int getBookingId() { return bookingId; }
    public int getDeclarationId() { return declarationId; }
    public String getPackageName() { return packageName; }
    public String getBookingCode() { return bookingCode; }
    public String getVillaNumber() { return villaNumber; }
    public int getRows() { return rows; }
    public boolean isEnded() { return ended; }
}
