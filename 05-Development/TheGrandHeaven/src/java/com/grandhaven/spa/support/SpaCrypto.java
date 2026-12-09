package com.grandhaven.spa.support;

import com.grandhaven.util.EncryptionUtil;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.logging.Logger;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * SpaCrypto — mã hoá AES-256-GCM dạng {@code "v1:" + Base64(iv12 || ciphertext || tag16)} cho dữ liệu sức khoẻ.
 *
 * <p>Hai định dạng bản mã cùng tồn tại trong database sau khi merge:
 * <ul>
 *   <li>{@code "v1:..."} — định dạng của ADR-M1-002 (khoá {@code GH_DATA_KEY}). Module 3 ghi {@code spa_session.notes}
 *       theo định dạng này và dữ liệu mẫu trong {@code resort.sql} cũng vậy.</li>
 *   <li>Base64 không tiền tố — định dạng của {@code EncryptionUtil} hiện có trong project (Module 1, khoá
 *       {@code AES_SECRET_KEY}). {@code HealthProfileServiceImpl} ghi {@code health_profile.notes_encrypted} theo
 *       định dạng này, nên {@link #decrypt(String)} chuyển bản mã không có tiền tố cho {@code EncryptionUtil}
 *       giải mã (chỉ đọc, Module 3 không ghi theo định dạng này).</li>
 * </ul>
 *
 * <p>Khoá {@code v1:}: biến môi trường {@code GH_DATA_KEY} (Base64 của 32 byte). Chưa đặt → khoá dev cố định
 * (SHA-256 của chuỗi dev) — đúng khoá đã dùng để mã hoá seed. KHÔNG log bản rõ, bản mã hay khoá.
 *
 * <p>Layer:   Utility
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC13
 * <p>BR:      BR-03, Data BR #5
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Khi Module 1 chuyển {@code EncryptionUtil} sang định dạng {@code v1:} (ADR-M1-002), nhánh đọc không tiền tố
 * không còn dữ liệu để xử lý và có thể bỏ; nhánh {@code v1:} vẫn đọc đúng khi hai bên dùng chung {@code GH_DATA_KEY}.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl (ghi chú của khách) → [SpaCrypto].encrypt() → DB (spa_session)
 *   TherapistSessionServiceImpl → [SpaCrypto].decrypt() ← DB (health_profile, spa_session)
 *       "v1:..." → giải mã tại đây; không tiền tố → EncryptionUtil.decrypt() (Module 1)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaCrypto {

    private static final Logger LOGGER = Logger.getLogger(SpaCrypto.class.getName());
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String PREFIX = "v1:";
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final SecureRandom RANDOM = new SecureRandom();

    private static volatile SecretKey key = loadKeyFromEnvironment();

    private SpaCrypto() {
    }

    /**
     * SECURITY / Data BR #5 — mã hoá chuỗi khác rỗng trước khi lưu DB.
     *
     * @param plain bản rõ (không rỗng)
     * @return bản mã dạng {@code "v1:..."}
     * @throws IllegalArgumentException nếu {@code plain} rỗng
     * @throws SpaCryptoException nếu thư viện mã hoá lỗi
     */
    public static String encrypt(String plain) {
        if (plain == null || plain.isEmpty()) {
            throw new IllegalArgumentException("plain must not be empty");
        }
        try {
            // SECURITY: IV ngẫu nhiên 12 byte cho mỗi lần mã hoá (không dùng lại IV với cùng khoá)
            byte[] iv = new byte[IV_BYTES];
            RANDOM.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            byte[] cipherBytes = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
            byte[] payload = new byte[IV_BYTES + cipherBytes.length];
            System.arraycopy(iv, 0, payload, 0, IV_BYTES);
            System.arraycopy(cipherBytes, 0, payload, IV_BYTES, cipherBytes.length);
            return PREFIX + Base64.getEncoder().encodeToString(payload);
        } catch (GeneralSecurityException e) {
            throw new SpaCryptoException("Encryption failed", e);
        }
    }

    /**
     * SECURITY / BR-03 — giải mã bản mã {@code "v1:..."} hoặc bản mã không tiền tố của {@code EncryptionUtil}
     * (Module 1). Sai định dạng / sai khoá / bị sửa → {@link SpaCryptoException}.
     *
     * @param cipherText bản mã dạng {@code "v1:..."} hoặc Base64 của {@code iv || ciphertext || tag}
     * @return bản rõ
     * @throws SpaCryptoException nếu rỗng, sai định dạng, sai khoá hoặc dữ liệu bị sửa (tag GCM không khớp)
     */
    public static String decrypt(String cipherText) {
        if (cipherText == null || cipherText.isEmpty()) {
            throw new SpaCryptoException("Unsupported ciphertext format");
        }
        if (!cipherText.startsWith(PREFIX)) {
            // health_profile.notes_encrypted do Module 1 ghi bằng EncryptionUtil (không tiền tố)
            return decryptWithModule1(cipherText);
        }
        try {
            byte[] payload = Base64.getDecoder().decode(cipherText.substring(PREFIX.length()));
            if (payload.length < IV_BYTES + TAG_BITS / 8) {
                throw new SpaCryptoException("Ciphertext too short");
            }
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, payload, 0, IV_BYTES));
            // SECURITY: GCM kiểm tra tag — dữ liệu bị sửa sẽ ném lỗi thay vì trả bản rõ sai
            byte[] plainBytes = cipher.doFinal(payload, IV_BYTES, payload.length - IV_BYTES);
            return new String(plainBytes, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException | GeneralSecurityException e) {
            throw new SpaCryptoException("Decryption failed", e);
        }
    }

    /**
     * Giải mã bản mã không tiền tố bằng {@code EncryptionUtil} của Module 1 (chỉ đọc). Mọi lỗi (sai Base64, sai khoá,
     * dữ liệu giả như {@code ENC_NOTES_...} trong seed) đều quy về {@link SpaCryptoException} để
     * {@code SpaTransaction} trả {@code M3-017} và rollback — không trả dữ liệu sai.
     */
    private static String decryptWithModule1(String cipherText) {
        try {
            String plain = EncryptionUtil.decrypt(cipherText);
            if (plain == null) {
                throw new SpaCryptoException("Unsupported ciphertext format");
            }
            return plain;
        } catch (SpaCryptoException e) {
            throw e;
        } catch (Exception e) {
            // SECURITY: không đưa bản mã / bản rõ vào message
            throw new SpaCryptoException("Decryption failed", e);
        }
    }

    /**
     * Chỉ dùng trong test.
     *
     * @param testKey khoá AES 32 byte dùng cho test
     */
    public static void initForTest(byte[] testKey) {
        key = new SecretKeySpec(testKey.clone(), "AES");
    }

    private static SecretKey loadKeyFromEnvironment() {
        // SECURITY: khoá lấy từ biến môi trường, không ghi cứng trong code production
        String envKey = System.getenv("GH_DATA_KEY");
        if (envKey != null && !envKey.isBlank()) {
            byte[] rawKey;
            try {
                rawKey = Base64.getDecoder().decode(envKey.trim());
            } catch (IllegalArgumentException e) {
                throw new IllegalStateException("GH_DATA_KEY is not valid Base64");
            }
            if (rawKey.length != 32) {
                throw new IllegalStateException("GH_DATA_KEY must be 32 bytes (AES-256)");
            }
            return new SecretKeySpec(rawKey, "AES");
        }
        // SECURITY: chưa đặt GH_DATA_KEY → khoá dev cố định, chỉ dùng khi chạy thử
        LOGGER.warning("GH_DATA_KEY chua duoc dat - Module 3 dang dung KHOA DEV co dinh. KHONG dung o production.");
        try {
            byte[] rawKey = MessageDigest.getInstance("SHA-256")
                    .digest("grandhaven-dev-only-key-do-not-use-in-production".getBytes(StandardCharsets.UTF_8));
            return new SecretKeySpec(rawKey, "AES");
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
