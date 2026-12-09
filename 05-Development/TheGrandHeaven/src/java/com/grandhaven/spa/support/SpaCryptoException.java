package com.grandhaven.spa.support;

/**
 * SpaCryptoException — lỗi mã hoá / giải mã dữ liệu sức khoẻ.
 *
 * <p>Layer:   Exception
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11, UC13
 * <p>BR:      Data BR #5
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Khi merge: thay bằng {@code com.grandhaven.exception.EncryptionException} của Module 1.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaCrypto.encrypt() / decrypt() → throw [SpaCryptoException] → SpaTransaction → M3-017
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class SpaCryptoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Tạo lỗi kèm nguyên nhân gốc.
     *
     * @param message mô tả kỹ thuật (không chứa bản rõ / bản mã / khoá)
     * @param cause   lỗi gốc của thư viện mã hoá
     */
    public SpaCryptoException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Tạo lỗi không có nguyên nhân gốc.
     *
     * @param message mô tả kỹ thuật (không chứa bản rõ / bản mã / khoá)
     */
    public SpaCryptoException(String message) {
        super(message);
    }
}
