package com.grandhaven.service.impl;

import com.grandhaven.constant.FnbErrorCode;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dto.request.OrderItemLine;
import com.grandhaven.dto.response.MenuItemDto;
import com.grandhaven.dto.response.OrderLineDto;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.MenuItem;
import com.grandhaven.util.FnbDisplayUtil;
import com.grandhaven.util.MoneyUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * FnbServiceSupport — Hàm dùng chung của 2 Service Module 4: đổi Model → DTO, gộp dòng món,
 * ghi audit, xử lý transaction.
 *
 * <p>Layer:   Service (helper nội bộ package)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC17, UC18, UC19
 * <p>BR:      Data Rule #9 (audit chỉ INSERT, không chứa dữ liệu sức khoẻ)
 * <p>Actor:   —
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// Hàm dùng chung cho 2 Service M4: đổi DTO, gộp dòng món, làm tròn tiền, ghi audit, rollback, tạo lỗi, tạo JSON.
final class FnbServiceSupport {

    // Số suất tối đa của 1 món trong 1 đơn.
    static final int MAX_QUANTITY = 10;
    // Độ dài tối đa của ghi chú cho bếp.
    static final int MAX_INSTRUCTIONS = 500;

    // Logger ghi lỗi ra log Tomcat.
    private static final Logger LOG = Logger.getLogger(FnbServiceSupport.class.getName());

    // Constructor private: chỉ dùng hàm static.
    private FnbServiceSupport() {}

    // Đổi MenuItem (model) → MenuItemDto (dữ liệu cho JSP).
    static MenuItemDto toDto(MenuItem item) {
        // Tạo DTO: id, tên, mô tả, nhóm, giá, giá dạng chuỗi, mã nhãn chế độ ăn, nhãn "Contains …".
        return new MenuItemDto(item.getMenuItemId(), item.getItemName(), item.getDescription(),
                item.getCategory(), item.getPrice(), FnbDisplayUtil.money(item.getPrice()),
                FnbDisplayUtil.tagCodes(item.getDietaryTags()), FnbDisplayUtil.containsLabel(item.getAllergens()));
    }

    // Đổi 1 dòng món đã đặt → OrderLineDto: item (có thể null nếu món đã xoá), fallbackName, quantity, unitPrice.
    static OrderLineDto toLine(MenuItem item, String fallbackName, int quantity, BigDecimal unitPrice) {
        // name = tên món, hoặc tên dự phòng nếu món không còn.
        String name = item != null ? item.getItemName() : fallbackName;
        // price = giá lúc đặt (null → 0).
        BigDecimal price = unitPrice == null ? BigDecimal.ZERO : unitPrice;
        // Tạo DTO: tên, số suất, đơn giá, thành tiền (giá × số suất), nhãn chế độ ăn, nhãn dị ứng.
        return new OrderLineDto(name, quantity, FnbDisplayUtil.money(price),
                FnbDisplayUtil.money(price.multiply(BigDecimal.valueOf(quantity))),
                item != null ? FnbDisplayUtil.tagCodes(item.getDietaryTags()) : "",
                item != null ? FnbDisplayUtil.containsLabel(item.getAllergens()) : "");
    }

    /**
     * Gộp các dòng trùng món, bỏ dòng 0 suất, kiểm tra số suất 1..10 (M4-001).
     *
     * @return map menuItemId → số suất, giữ thứ tự
     */
    // Gộp danh sách dòng món: cùng món cộng số suất; kiểm tra số hợp lệ.
    static Map<Integer, Integer> mergeLines(List<OrderItemLine> lines) {
        // merged: menuItemId → tổng số suất (giữ thứ tự).
        Map<Integer, Integer> merged = new LinkedHashMap<>();
        // Duyệt từng dòng:
        for (OrderItemLine line : lines) {
            // dòng null hoặc 0 suất →
            if (line == null || line.getQuantity() == 0) {
                // bỏ qua;
                continue;
            }
            // id món ≤ 0 hoặc số suất âm (form bị sửa) →
            if (line.getMenuItemId() <= 0 || line.getQuantity() < 0) {
                // M4-001;
                throw FnbErrorCode.VALIDATION.exception();
            }
            // cộng số suất vào món tương ứng.
            merged.merge(line.getMenuItemId(), line.getQuantity(), Integer::sum);
        }
        // Duyệt tổng số suất từng món,
        for (int quantity : merged.values()) {
            // quá MAX_QUANTITY →
            if (quantity > MAX_QUANTITY) {
                // M4-001 kèm câu giải thích.
                throw FnbErrorCode.VALIDATION.exception("You can order at most " + MAX_QUANTITY
                        + " servings of one dish.");
            }
        }
        // Trả map đã gộp.
        return merged;
    }

    // Làm tròn tiền theo quy tắc chung của dự án.
    static BigDecimal money(BigDecimal value) {
        // Gọi MoneyUtil.round.
        return MoneyUtil.round(value);
    }

    /** Ghi 1 dòng audit trên Connection của transaction. {@code details} là JSON không chứa dữ liệu sức khoẻ. */
    // Ghi 1 dòng audit_log trên Connection của transaction: accountId, action (CREATE/UPDATE/READ), entity
    //   ("daily_meal_order#12"…), JSON chi tiết, thời điểm.
    // [DB] INSERT bảng audit_log (dùng chung): ghi nhật ký ai làm gì, lúc nào
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM audit_log ORDER BY log_id DESC;
    static void audit(AuditLogDao auditLogDao, Connection conn, int accountId, String action, String entity,
                      String detailsJson, LocalDateTime now) throws SQLException {
        // log = dòng audit mới:
        AuditLog log = new AuditLog();
        // tài khoản thao tác,
        log.setAccountId(accountId);
        // hành động,
        log.setAction(action);
        // đối tượng bị tác động,
        log.setEntityAffected(entity);
        // thời điểm,
        log.setTimestamp(now);
        // chi tiết JSON.
        log.setDetails(detailsJson);
        // INSERT audit_log bằng conn (cùng transaction với thao tác chính).
        auditLogDao.insert(conn, log);
    }

    /** Huỷ transaction an toàn, không che lỗi gốc. */
    // Rollback mà không ném lỗi.
    static void rollbackQuietly(Connection conn) {
        // Không có Connection →
        if (conn == null) {
            // thôi.
            return;
        }
        try {
            // Rollback transaction.
            conn.rollback();
        // Rollback lỗi →
        } catch (SQLException e) {
            // chỉ ghi log cảnh báo.
            LOG.log(Level.WARNING, "Rollback thất bại", e);
        }
    }

    /** Đổi SQLException thành M4-013; chi tiết chỉ ghi vào log server. */
    // Biến lỗi database thành BusinessException M4-013 và ghi log.
    static BusinessException internal(String where, Exception cause) {
        // Ghi log SEVERE kèm nơi xảy ra (where) và lỗi gốc.
        LOG.log(Level.SEVERE, "Module 4 lỗi tại " + where, cause);
        // Trả BusinessException M4-013 INTERNAL (khách chỉ thấy câu chung, không lộ chi tiết SQL).
        return FnbErrorCode.INTERNAL.exception();
    }

    /** Chuỗi JSON an toàn cho {@code audit_log.details} (chỉ số và mã, không có văn bản tự do). */
    // Tạo chuỗi JSON đơn giản từ cặp key, value (dùng cho audit_log.details).
    static String json(Object... keyValues) {
        // sb bắt đầu bằng "{".
        StringBuilder sb = new StringBuilder("{");
        // Duyệt từng cặp (key, value):
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            // không phải cặp đầu →
            if (i > 0) {
                // thêm dấu phẩy.
                sb.append(", ");
            }
            // ghi "key": ,
            sb.append('"').append(keyValues[i]).append("\": ");
            // value = giá trị,
            Object value = keyValues[i + 1];
            // số hoặc boolean →
            if (value instanceof Number || value instanceof Boolean) {
                // ghi nguyên;
                sb.append(value);
            } else {
                // chuỗi → escape \ và " rồi bọc trong ngoặc kép.
                sb.append('"').append(String.valueOf(value).replace("\\", "\\\\").replace("\"", "\\\""))
                  .append('"');
            }
        }
        // Đóng "}" và trả chuỗi.
        return sb.append('}').toString();
    }
}
