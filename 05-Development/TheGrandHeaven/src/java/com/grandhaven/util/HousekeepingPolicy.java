// Khai báo package: lớp tiện ích/cấu hình dùng chung (util).
package com.grandhaven.util;

// Nhập CleaningTaskType: các loại việc dọn phòng (dọn khi trả phòng, dọn khi khách ở, dọn sau bảo trì, dọn phòng spa).
import com.grandhaven.constant.CleaningTaskType;
// Nhập LocalTime: kiểu giờ trong ngày (dùng cho giờ chạy kiểm toán đêm).
import java.time.LocalTime;
// Nhập ZoneId: múi giờ của resort.
import java.time.ZoneId;
// Nhập Properties: bảng cấu hình dạng khóa=giá trị đọc từ file .properties.
import java.util.Properties;

/**
 * ============================================================================
 * LỚP THIẾT LẬP CHÍNH SÁCH VẬN HÀNH BUỒNG PHÒNG & BẢO TRÌ (UTILITY LAYER)
 * ============================================================================
 * Layer   : Utility / Configuration Policy
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26–UC30
 * BR      : BR-08, BR-09, BR-10
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Lưu trữ các tham số cấu hình chính sách vận hành của The Grand Haven Resort:
 *   1. Múi giờ hệ thống (ZoneId: Asia/Ho_Chi_Minh).
 *   2. Tần suất tự động làm mới Kanban Dashboard (refreshSeconds).
 *   3. Giới hạn số lượng tối đa cho phép mỗi dòng kiểm kê minibar (maxQuantityPerLine).
 *   4. Ngưỡng thời gian giao đồ giặt là tiêu chuẩn (24h) và hỏa tốc (4h).
 * ============================================================================
 */
// Lớp final lưu các tham số vận hành của Module 6; một khi tạo xong thì không đổi (các trường đều final).
public final class HousekeepingPolicy {
    // Số giây tự làm mới dashboard dọn phòng.
    private final int refreshSeconds;
    // Thời gian chờ tối đa (mili giây) khi xin khóa dòng dữ liệu trong database.
    private final int lockTimeoutMs;
    // Chu kỳ (phút) của tiến trình quét tự động mở/khóa phòng bảo trì.
    private final int lockSweepMinutes;
    // Bật/tắt các tiến trình chạy nền của Module 6.
    private final boolean jobEnabled;
    // Giờ chạy kiểm toán đêm mỗi ngày.
    private final LocalTime nightAuditTime;
    // Múi giờ dùng để tính ngày/giờ cho mọi nghiệp vụ của module.
    private final ZoneId zone;
    // Số dòng minibar tối đa trong một lần ghi nhận.
    private final int maxMinibarLines;
    // Số lượng tối đa của một dòng minibar.
    private final int maxQuantityPerLine;
    // Số món đồ giặt tối đa trong một phiếu giặt.
    private final int maxLaundryItems;

    // Constructor private: chỉ tạo qua hàm load/defaults. Đọc từng tham số từ Properties, thiếu thì dùng giá trị mặc định.
    private HousekeepingPolicy(Properties properties) {
        // Chu kỳ làm mới dashboard, mặc định 60 giây; positive() bắt buộc là số dương.
        refreshSeconds = positive(properties, "housekeeping.dashboard.refreshSeconds", 60);
        // Thời gian chờ khóa dữ liệu, mặc định 5000 ms (5 giây).
        lockTimeoutMs = positive(properties, "housekeeping.lock.timeoutMs", 5000);
        // Chu kỳ quét khóa phòng bảo trì, mặc định 5 phút.
        lockSweepMinutes = positive(properties, "housekeeping.job.lockSweepMinutes", 5);
        // Có chạy tiến trình nền hay không, mặc định true. Boolean.parseBoolean đổi chuỗi "true"/"false" thành boolean.
        jobEnabled = Boolean.parseBoolean(properties.getProperty("housekeeping.job.enabled", "true"));
        // Giờ chạy kiểm toán đêm, mặc định 00:00 (nửa đêm); LocalTime.parse đọc chuỗi giờ dạng HH:mm.
        nightAuditTime = LocalTime.parse(properties.getProperty("housekeeping.job.nightAuditTime", "00:00"));
        // Múi giờ, mặc định Asia/Ho_Chi_Minh.
        zone = ZoneId.of(properties.getProperty("housekeeping.zone", "Asia/Ho_Chi_Minh"));
        // Tối đa 30 dòng minibar mỗi lần ghi.
        maxMinibarLines = positive(properties, "housekeeping.minibar.maxLines", 30);
        // Tối đa 50 cái cho mỗi dòng minibar.
        maxQuantityPerLine = positive(properties, "housekeeping.minibar.maxQuantityPerLine", 50);
        // Tối đa 200 món cho mỗi phiếu giặt.
        maxLaundryItems = positive(properties, "housekeeping.laundry.maxItems", 200);
    }

    // Hàm defaults: tạo chính sách với toàn bộ giá trị mặc định (dùng khi không có file cấu hình).
    public static HousekeepingPolicy defaults() {
        // Truyền một Properties rỗng nên mọi tham số rơi vào giá trị mặc định.
        return load(new Properties());
    }

    // Hàm load: tạo chính sách từ bảng cấu hình truyền vào.
    public static HousekeepingPolicy load(Properties properties) {
        // Không cho truyền null.
        if (properties == null) {
            // Ném lỗi tham số sai nếu thiếu cấu hình.
            throw new IllegalArgumentException("Properties are required");
        }
        // Tạo đối tượng chính sách (constructor ở trên sẽ đọc từng khóa).
        return new HousekeepingPolicy(properties);
    }

    // Hàm positive: đọc một tham số nguyên và bắt buộc nó phải lớn hơn 0; fallback là giá trị mặc định.
    private static int positive(Properties properties, String key, int fallback) {
        // Lấy giá trị chuỗi của khóa; null nếu file cấu hình không có khóa này.
        String value = properties.getProperty(key);
        // Biến lưu số nguyên sau khi đổi từ chuỗi.
        int parsed;
        // Dùng try vì đổi chuỗi sang số có thể lỗi.
        try {
            // Nếu không có giá trị thì dùng fallback, ngược lại đổi chuỗi sang số bằng Integer.parseInt.
            parsed = value == null ? fallback : Integer.parseInt(value);
        // Nếu chuỗi không phải số hợp lệ (ví dụ "abc") thì Java ném NumberFormatException.
        } catch (NumberFormatException exception) {
            // Báo lỗi rõ ràng tên khóa bị sai, giữ nguyên lỗi gốc để dễ tra cứu.
            throw new IllegalArgumentException("Invalid housekeeping property: " + key, exception);
        }
        // Kiểm tra giá trị phải dương (> 0).
        if (parsed <= 0) {
            // Giá trị bằng 0 hoặc âm thì ném lỗi, tránh cấu hình vô nghĩa (ví dụ chu kỳ 0 giây).
            throw new IllegalArgumentException("Property must be positive: " + key);
        }
        // Trả về số nguyên hợp lệ.
        return parsed;
    }

    // Các hàm getter bên dưới chỉ trả về giá trị tham số tương ứng (tên hàm giống tên tham số).
    public int refreshSeconds() { return refreshSeconds; }
    public int lockTimeoutMs() { return lockTimeoutMs; }
    public int lockSweepMinutes() { return lockSweepMinutes; }
    public boolean jobEnabled() { return jobEnabled; }
    public LocalTime nightAuditTime() { return nightAuditTime; }
    public ZoneId zone() { return zone; }
    public int maxMinibarLines() { return maxMinibarLines; }
    public int maxQuantityPerLine() { return maxQuantityPerLine; }
    public int maxLaundryItems() { return maxLaundryItems; }

    // Hàm estimateMinutes: ước tính thời gian (phút) cần để dọn xong theo loại việc, dùng để hiển thị trên dashboard.
    public int estimateMinutes(CleaningTaskType type) {
        // switch theo loại việc dọn.
        switch (type) {
            // Dọn khi khách trả phòng (DEPARTURE_CLEAN)...
            case DEPARTURE_CLEAN:
                // ...ước tính 45 phút.
                return 45;
            // Dọn nhẹ khi khách đang ở (STAYOVER_SERVICE)...
            case STAYOVER_SERVICE:
                // ...ước tính 20 phút.
                return 20;
            // Dọn sau khi bảo trì xong (POST_MAINTENANCE_CLEAN)...
            case POST_MAINTENANCE_CLEAN:
                // ...ước tính 60 phút (kỹ hơn vì có thể còn bụi, dụng cụ sửa chữa).
                return 60;
            // Dọn lại phòng trị liệu spa (SPA_ROOM_RESET)...
            case SPA_ROOM_RESET:
                // ...ước tính 15 phút.
                return 15;
            // Loại việc lạ chưa được hỗ trợ...
            default:
                // ...thì ném lỗi để lập trình viên biết cần bổ sung.
                throw new IllegalArgumentException("Unsupported cleaning task type: " + type);
        }
    }
}
