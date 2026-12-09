package com.grandhaven.constant;

import com.grandhaven.exception.BusinessException;

/**
 * FnbErrorCode — Bảng mã lỗi Module 4 (GRANDHAVEN-M4-IMP-002 §10).
 *
 * <p>Layer:   Constant
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC17, UC18, UC19
 * <p>BR:      Không có
 * <p>Actor:   Guest, Chef
 *
 * <p>Mã + câu thông báo đi ra View. KHÔNG đưa {@code SQLException.getMessage()} ra JSP.
 * {@code M4-011}, {@code M4-012} (thanh toán trả ngay) không dùng từ v1.3 — UC19 chỉ cộng vào phòng.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public enum FnbErrorCode {
    VALIDATION("M4-001", 400, "Please check your selection and try again."),
    CUTOFF_PASSED("M4-002", 409, "Ordering for this meal has closed."),
    NO_ACTIVE_STAY("M4-003", 403, "You don't have an active stay for this date."),
    FORBIDDEN("M4-004", 403, "You don't have permission to do this."),
    ITEM_UNAVAILABLE("M4-005", 409, "One of the dishes is no longer available."),
    NO_OPEN_FOLIO("M4-006", 409, "Your villa bill is not open, so extras cannot be charged right now."),
    INVALID_TRANSITION("M4-007", 409, "This order can no longer be changed that way."),
    NOT_IN_PACKAGE("M4-008", 409, "This meal is not included in your package."),
    ORDER_NOT_FOUND("M4-009", 404, "Order not found."),
    NOT_SAFE("M4-010", 409, "A dish you selected does not suit your dietary profile."),
    LUNCH_OR_DINNER("M4-014", 409, "Your package includes lunch or dinner each day. Please choose one of the two."),
    STAY_REQUIRED("M4-015", 409, "You are staying in more than one villa. Please choose the villa you are ordering for."),
    MEAL_IN_OTHER_VILLA("M4-016", 409, "You already chose this meal for another villa on this day. Clear it there first."),
    /** Quá số phút chỉnh sửa / huỷ kể từ lúc đặt (fnb.change.window.minutes, mặc định 5) — đơn đã chuyển cho bếp. */
    CHANGE_WINDOW_PASSED("M4-017", 409, "The time to change or cancel this order has passed. It has been sent to the kitchen."),
    INTERNAL("M4-013", 500, "Something went wrong. Please try again.");

    private final String code;
    private final int httpStatus;
    private final String message;

    FnbErrorCode(String code, int httpStatus, String message) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.message = message;
    }

    public String getCode() { return code; }
    public int getHttpStatus() { return httpStatus; }
    public String getMessage() { return message; }

    /** Tạo exception với câu mặc định. */
    public BusinessException exception() {
        return new BusinessException(code, message, httpStatus);
    }

    /** Tạo exception với câu cụ thể hơn (vẫn là câu cho người dùng, không chứa dữ liệu nhạy cảm). */
    public BusinessException exception(String detailMessage) {
        return new BusinessException(code, detailMessage, httpStatus);
    }
}
