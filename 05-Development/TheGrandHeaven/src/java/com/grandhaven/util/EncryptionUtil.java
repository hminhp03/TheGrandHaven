package com.grandhaven.util;

// Cipher: đối tượng thực hiện mã hoá / giải mã.
import javax.crypto.Cipher;
// Mac: tạo mã xác thực HMAC, dùng cho fingerprint.
import javax.crypto.Mac;
// SecretKey: kiểu của khoá bí mật dùng cho AES.
import javax.crypto.SecretKey;
// GCMParameterSpec: tham số của chế độ GCM (độ dài tag và IV).
import javax.crypto.spec.GCMParameterSpec;
// SecretKeySpec: biến mảng byte thành khoá AES / HMAC.
import javax.crypto.spec.SecretKeySpec;
// StandardCharsets: dùng bộ mã UTF-8 khi đổi chuỗi sang byte và ngược lại.
import java.nio.charset.StandardCharsets;
// SecureRandom: bộ sinh số ngẫu nhiên an toàn, dùng sinh IV.
import java.security.SecureRandom;
// Base64: đổi dữ liệu nhị phân sang chuỗi chữ để lưu trong cột văn bản của DB.
import java.util.Base64;

/**
 * Tiện ích mã hóa và giải mã dữ liệu bằng AES-256-GCM.
 * Layer: Util
 * Module: 1, 2
 * UC: UC08
 * BR: BR-04, BR-06
 *
 * @author TheGrandHaven Team
 */
// Lớp tiện ích mã hoá dữ liệu nhạy cảm (số giấy tờ, ghi chú sức khoẻ…) bằng AES-256-GCM.
public class EncryptionUtil {

    // Thuật toán: AES, chế độ GCM (vừa mã hoá vừa kiểm tra dữ liệu có bị sửa không), không cần độn (NoPadding).
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    // Độ dài tag xác thực của GCM: 128 bit. Giải mã sẽ báo lỗi nếu tag không khớp, tức dữ liệu đã bị sửa.
    private static final int TAG_LENGTH_BIT = 128;
    // Độ dài IV (số dùng một lần): 12 byte, kích thước khuyến nghị cho GCM.
    private static final int IV_LENGTH_BYTE = 12;

    // Lấy khoá bí mật dùng cho mã hoá.
    private static SecretKey getSecretKey() {
        // Ưu tiên đọc khoá từ biến môi trường AES_SECRET_KEY để khoá không nằm trong mã nguồn.
        String keyString = System.getenv("AES_SECRET_KEY");
        // Nếu chưa đặt biến môi trường (hoặc rỗng) thì dùng khoá dự phòng.
        if (keyString == null || keyString.isEmpty()) {
            // (chú thích gốc) Khoá dự phòng chỉ để phát triển.
            // Khóa dự phòng phục vụ môi trường phát triển, có độ dài 32 byte cho AES-256.
            // Khoá dự phòng 32 ký tự = 32 byte = 256 bit cho AES-256. Chỉ dùng khi phát triển, khi triển khai thật phải đặt AES_SECRET_KEY.
            keyString = "12345678901234567890123456789012"; 
        }
        // Đổi chuỗi khoá thành mảng byte UTF-8 rồi tạo khoá AES.
        return new SecretKeySpec(keyString.getBytes(StandardCharsets.UTF_8), "AES");
    }

    // encrypt: mã hoá một chuỗi, trả về chuỗi Base64 gồm IV ghép với bản mã.
    public static String encrypt(String plainText) throws Exception {
        // Dữ liệu null thì giữ nguyên null, không mã hoá.
        if (plainText == null) return null;
        
        // Tạo mảng 12 byte để chứa IV.
        byte[] iv = new byte[IV_LENGTH_BYTE];
        // Điền IV bằng số ngẫu nhiên an toàn: mỗi lần mã hoá một IV mới nên cùng một nội dung vẫn cho bản mã khác nhau.
        new SecureRandom().nextBytes(iv);
        
        // Tạo bộ mã hoá AES/GCM/NoPadding.
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        // Gói độ dài tag (128 bit) và IV vào tham số GCM.
        GCMParameterSpec parameterSpec = new GCMParameterSpec(TAG_LENGTH_BIT, iv);
        // Khởi tạo bộ mã hoá ở chế độ MÃ HOÁ với khoá bí mật và tham số GCM.
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey(), parameterSpec);
        
        // Mã hoá nội dung (đổi sang byte UTF-8 trước); doFinal trả về bản mã đã kèm tag xác thực.
        byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        
        // (chú thích gốc) Ghép IV vào đầu bản mã để lúc giải mã tách lại được.
        // Ghép IV ngẫu nhiên với bản mã để khi giải mã có thể tách lại đúng hai phần.
        // Tạo mảng message đủ chứa IV (12 byte) và bản mã.
        byte[] message = new byte[IV_LENGTH_BYTE + cipherText.length];
        // Chép IV vào 12 byte đầu của message.
        System.arraycopy(iv, 0, message, 0, IV_LENGTH_BYTE);
        // Chép bản mã vào phần còn lại của message, ngay sau IV.
        System.arraycopy(cipherText, 0, message, IV_LENGTH_BYTE, cipherText.length);
        
        // Đổi message sang Base64 để lưu trong DB dưới dạng chuỗi và trả về.
        return Base64.getEncoder().encodeToString(message);
    }

    // decrypt: giải mã chuỗi Base64 do encrypt tạo, trả lại nội dung gốc.
    public static String decrypt(String encryptedText) throws Exception {
        // Chuỗi rỗng hoặc null thì trả null, không giải mã.
        if (encryptedText == null || encryptedText.isEmpty()) return null;
        
        // Đổi Base64 về mảng byte message (IV + bản mã).
        byte[] message = Base64.getDecoder().decode(encryptedText);
        
        // Tạo mảng 12 byte để chứa IV.
        byte[] iv = new byte[IV_LENGTH_BYTE];
        // Tách IV: chép 12 byte đầu của message.
        System.arraycopy(message, 0, iv, 0, IV_LENGTH_BYTE);
        
        // Tạo mảng cho bản mã: độ dài = tổng độ dài trừ 12 byte IV.
        byte[] cipherText = new byte[message.length - IV_LENGTH_BYTE];
        // Tách bản mã: chép phần còn lại sau IV.
        System.arraycopy(message, IV_LENGTH_BYTE, cipherText, 0, cipherText.length);
        
        // Tạo bộ giải mã AES/GCM/NoPadding.
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        // Gói độ dài tag và IV vừa tách vào tham số GCM (phải đúng IV đã dùng khi mã hoá).
        GCMParameterSpec parameterSpec = new GCMParameterSpec(TAG_LENGTH_BIT, iv);
        // Khởi tạo bộ giải mã ở chế độ GIẢI MÃ.
        cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), parameterSpec);
        
        // Giải mã; nếu khoá sai hoặc dữ liệu bị sửa thì doFinal ném lỗi (nhờ tag xác thực của GCM).
        byte[] plainText = cipher.doFinal(cipherText);
        
        // Đổi byte về chuỗi UTF-8 và trả về.
        return new String(plainText, StandardCharsets.UTF_8);
    }

    // (chú thích gốc) BR-06: kiểm tra trùng giấy tờ mà không lưu số giấy tờ dạng rõ.
    // BR-06: hỗ trợ kiểm tra trùng giấy tờ mà không phải lưu số giấy tờ dạng rõ.
    // fingerprint: tạo dấu vân tay cố định từ một giá trị (cùng đầu vào luôn ra cùng kết quả) để so khớp mà không cần giải mã.
    public static String fingerprint(String value) throws Exception {
        // Giá trị null thì trả null.
        if (value == null) return null;
        // Tạo bộ tính HMAC dùng thuật toán SHA-256.
        Mac mac = Mac.getInstance("HmacSHA256");
        // Khởi tạo HMAC với khoá dẫn xuất từ khoá bí mật (thêm tiền tố "fingerprint:" để tách khoá này khỏi khoá mã hoá).
        // Nhờ có khoá bí mật nên người ngoài không tự tính ngược được dấu vân tay từ số giấy tờ.
        mac.init(new SecretKeySpec(("fingerprint:" + new String(getSecretKey().getEncoded(), StandardCharsets.UTF_8))
                .getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        // Tính HMAC của giá trị, được dãy byte digest.
        byte[] digest = mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
        // Chuẩn bị chuỗi hex, dài gấp đôi số byte (mỗi byte thành 2 ký tự hex).
        StringBuilder hex = new StringBuilder(digest.length * 2);
        // Duyệt từng byte của digest.
        for (byte b : digest) {
            // Đổi mỗi byte sang 2 ký tự thập lục phân (%02x) rồi nối vào chuỗi.
            hex.append(String.format("%02x", b));
        }
        // Trả về chuỗi hex (64 ký tự) làm dấu vân tay.
        return hex.toString();
    }
}
