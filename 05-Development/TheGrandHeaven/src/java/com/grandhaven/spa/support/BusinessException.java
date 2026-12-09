package com.grandhaven.spa.support;

/**
 * BusinessException — lỗi nghiệp vụ mang mã {@code M3-xxx} (unchecked).
 *
 * <p>Layer:   Exception
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11–UC15
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §8, §10. Khi merge: thay bằng {@code com.grandhaven.exception.BusinessException} của Module 1 (cùng
 * constructor {@code (String code)}, cùng {@link #getCode()}).
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   XxxServiceImpl → throw [BusinessException]("M3-xxx") → XxxServlet (catch) → SpaMessages.message()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String code;

    /**
     * Tạo lỗi nghiệp vụ.
     *
     * @param code mã lỗi {@code M3-001}..{@code M3-018} (hoặc {@code CSRF})
     */
    public BusinessException(String code) {
        super(code);
        this.code = code;
    }

    /**
     * Mã lỗi nghiệp vụ để Controller tra thông báo ({@code M3-xxx} hoặc {@code CSRF}).
     *
     * @return mã lỗi
     */
    public String getCode() {
        return code;
    }
}
