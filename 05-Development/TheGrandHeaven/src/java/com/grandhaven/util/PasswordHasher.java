package com.grandhaven.util;

// Nhập lớp Logger của Java để ghi log cảnh báo khi kiểm tra BCrypt bị lỗi.
import java.util.logging.Logger;

/**
 * Utility class để xác minh mật khẩu (hỗ trợ plain-text và BCrypt).
 * Layer: Util
 * Module: 1
 * UC: UC05
 * BR: BR-01 (xác thực danh tính trước khi xóa dữ liệu)
 * @author TheGrandHaven Team
 */
// Lớp chứa hàm kiểm tra mật khẩu: hỗ trợ cả mật khẩu lưu dạng chữ thường (dữ liệu mẫu) và dạng băm BCrypt.
public class PasswordHasher {

    // Logger của riêng lớp này, dùng ghi cảnh báo (không bao giờ ghi nội dung mật khẩu).
    private static final Logger LOGGER = Logger.getLogger(PasswordHasher.class.getName());

    // Constructor private: lớp tiện ích, chỉ gọi hàm static, không cho tạo đối tượng.
    private PasswordHasher() {

    }

    // verify: so mật khẩu người dùng vừa gõ (plainPassword) với giá trị lưu trong DB (storedHash).
    public static boolean verify(String plainPassword, String storedHash) {
        // Thiếu một trong hai giá trị thì không thể xác minh, trả về sai ngay để tránh lỗi null.
        if (plainPassword == null || storedHash == null) {
            return false;
        }

        // Cách 1: trường hợp dữ liệu mẫu lưu mật khẩu dạng chữ thường (chưa băm) nên so sánh trực tiếp.
        // 1. So sánh plain-text trực tiếp
        // Chỉ so trực tiếp khi giá trị lưu KHÔNG bắt đầu bằng $2a$, $2b$, $2y$ (đây là tiền tố của chuỗi băm BCrypt),
        // để một chuỗi băm không bao giờ bị coi nhầm là mật khẩu chữ thường.
        if (!storedHash.startsWith("$2a$") && !storedHash.startsWith("$2b$")
                // Nếu không phải dạng BCrypt và chuỗi lưu đúng bằng mật khẩu nhập thì khớp.
                && !storedHash.startsWith("$2y$") && storedHash.equals(plainPassword)) {
            // Khớp: trả về true.
            return true;
        }

        // Cách 2: giá trị lưu là chuỗi băm BCrypt.

        // Nhận biết BCrypt qua tiền tố $2a$ / $2b$ / $2y$ (các phiên bản của thuật toán).
        if (storedHash.startsWith("$2a$") || storedHash.startsWith("$2b$") || storedHash.startsWith("$2y$")) {
            // Bọc trong try vì thư viện BCrypt có thể ném lỗi nếu chuỗi băm bị hỏng.
            try {
                // BCrypt.checkpw băm lại mật khẩu nhập với đúng muối nằm trong chuỗi lưu rồi so sánh; trả về true nếu khớp.
                return org.mindrot.jbcrypt.BCrypt.checkpw(plainPassword, storedHash);
            // Nếu BCrypt ném lỗi (ví dụ chuỗi băm sai định dạng) thì rơi vào nhánh này.
            } catch (Exception e) {
                // Chỉ ghi nội dung lỗi vào log, không ghi mật khẩu hay chuỗi băm.
                LOGGER.warning("BCrypt verification failed: " + e.getMessage());
                // Lỗi thì coi như không khớp, trả về false (không cho đăng nhập).
                return false;
            }
        }

        // Không rơi vào cách 1 hay cách 2: không khớp, trả về false.
        return false;
    }

    // hash: băm một mật khẩu bằng BCrypt (dùng khi cần nâng cấp bảo mật, ví dụ khi đổi mật khẩu).
    public static String hash(String plainPassword) {
        // gensalt(10) sinh muối ngẫu nhiên với độ khó 10 (2^10 vòng); hashpw trả chuỗi băm đã chứa sẵn muối nên không cần lưu muối riêng.
        return org.mindrot.jbcrypt.BCrypt.hashpw(plainPassword, org.mindrot.jbcrypt.BCrypt.gensalt(10));
    }
}
