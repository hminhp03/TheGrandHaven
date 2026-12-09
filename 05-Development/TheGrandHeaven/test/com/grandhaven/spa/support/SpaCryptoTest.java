package com.grandhaven.spa.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.util.EncryptionUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * SpaCryptoTest — kiểm tra {@link SpaCrypto} đọc được cả hai định dạng bản mã sau khi merge (Data BR #5, BR-03).
 *
 * <p>Layer:   Test
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC13
 * <p>BR:      BR-03, Data BR #5
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
class SpaCryptoTest {

    @Test
    @DisplayName("Ghi chú của Module 3: mã hoá ra 'v1:' khác bản rõ và giải mã khứ hồi đúng")
    void v1RoundTrip() {
        String plain = "Prefer gentle pressure around lower back";
        String stored = SpaCrypto.encrypt(plain);
        assertTrue(stored.startsWith("v1:"));
        assertFalse(stored.contains("lower back"));
        assertEquals(plain, SpaCrypto.decrypt(stored));
    }

    @Test
    @DisplayName("Hồ sơ sức khoẻ do Module 1 ghi bằng EncryptionUtil (không tiền tố) vẫn giải mã được")
    void decryptsModule1Format() throws Exception {
        String stored = EncryptionUtil.encrypt("Lower back pain - avoid deep pressure");
        assertFalse(stored.startsWith("v1:"));
        assertEquals("Lower back pain - avoid deep pressure", SpaCrypto.decrypt(stored));
    }

    @Test
    @DisplayName("Rỗng, null, dữ liệu giả (seed ENC_NOTES_...) hoặc 'v1:' hỏng → SpaCryptoException, không trả bản rõ sai")
    void invalidInputFailsClosed() {
        assertThrows(SpaCryptoException.class, () -> SpaCrypto.decrypt(null));
        assertThrows(SpaCryptoException.class, () -> SpaCrypto.decrypt(""));
        assertThrows(SpaCryptoException.class, () -> SpaCrypto.decrypt("ENC_NOTES_BACK_PAIN"));
        assertThrows(SpaCryptoException.class, () -> SpaCrypto.decrypt("v1:not-valid-ciphertext"));
    }

    @Test
    @DisplayName("encrypt từ chối chuỗi rỗng")
    void encryptRejectsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> SpaCrypto.encrypt(""));
        assertThrows(IllegalArgumentException.class, () -> SpaCrypto.encrypt(null));
    }
}
