package com.grandhaven.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Xác thực webhook SePay bằng HMAC có timestamp hoặc API key cấu hình tại môi trường triển khai.
 *
 * <p>Layer: Utility
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: BR-03
 *
 * @author TheGrandHaven Team
 */
public final class SepayWebhookAuth {
    private SepayWebhookAuth() { }
    /** BR-03: từ chối nếu xác thực không đầy đủ; khi có HMAC thì không fallback sang API key. */
    public static boolean verify(byte[] body, String authorization, String timestamp, String signature,
            String secret, String apiKey, long now) {
        try {
            if (secret != null && !secret.isBlank()) {
                long signedAt = Long.parseLong(timestamp);
                if (signedAt < now - 300 || signedAt > now + 300) return false;
                Mac mac = Mac.getInstance("HmacSHA256");
                mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
                mac.update((timestamp + ".").getBytes(StandardCharsets.UTF_8));
                String expected = "sha256=" + HexFormat.of().formatHex(mac.doFinal(body));
                return equal(expected, signature);
            }
            return apiKey != null && !apiKey.isBlank() && equal("Apikey " + apiKey, authorization);
        } catch (Exception ex) { return false; }
    }
    /** Xác thực webhook bằng cấu hình bí mật từ môi trường và thời gian hiện tại của máy chủ. */
    public static boolean verify(byte[] body, String authorization, String timestamp, String signature) {
        return verify(body, authorization, timestamp, signature, System.getenv("SEPAY_WEBHOOK_SECRET"),
                System.getenv("SEPAY_API_KEY"), Instant.now().getEpochSecond());
    }
    private static boolean equal(String a, String b) {
        return b != null && MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
