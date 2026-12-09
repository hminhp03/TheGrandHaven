package com.grandhaven.util;

/**
 * Quy tắc mật khẩu dùng chung cho đăng ký và đổi mật khẩu.
 *
 * Layer: Service policy utility. Module: 1. UC: UC01, UC02. BR: Không có.
 * @author TheGrandHaven Team
 */
// Lớp final (không cho kế thừa) chứa luật mật khẩu dùng chung cho đăng ký và đổi mật khẩu.
public final class PasswordPolicy {
    // Constructor private: lớp chỉ có hàm static nên không cho tạo đối tượng bằng new.
    private PasswordPolicy() { }

    /** Yêu cầu 8–32 ký tự, có chữ hoa, chữ thường, chữ số và ký tự đặc biệt. */
    // Đọc hiểu: Yêu cầu 8–32 ký tự, đủ chữ hoa, chữ thường, chữ số và ký tự đặc biệt.
    // Hàm kiểm tra một mật khẩu có hợp lệ theo chính sách hay không; trả về true nếu hợp lệ.
    public static boolean isValid(String password) {
        // Điều kiện 1: mật khẩu không được null (tránh lỗi NullPointerException ở các điều kiện sau).
        // Điều kiện 2–3: độ dài từ 8 đến 32 ký tự.
        return password != null && password.length() >= 8 && password.length() <= 32
                // Điều kiện 4: có ít nhất một chữ HOA (A–Z). Điều kiện 5: có ít nhất một chữ thường (a–z).
                // matches(".*[A-Z].*") nghĩa là: ở vị trí bất kỳ trong chuỗi có một ký tự thuộc nhóm đó.
                && password.matches(".*[A-Z].*") && password.matches(".*[a-z].*")
                // Điều kiện 6: có ít nhất một chữ số. Điều kiện 7: có ít nhất một ký tự đặc biệt (không phải chữ cái hay số).
                // Cả 7 điều kiện nối bằng && nên chỉ cần một điều kiện sai là hàm trả về false.
                && password.matches(".*[0-9].*") && password.matches(".*[^A-Za-z0-9].*");
    }
}
