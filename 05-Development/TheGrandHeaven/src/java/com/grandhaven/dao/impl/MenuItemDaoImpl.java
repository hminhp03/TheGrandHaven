package com.grandhaven.dao.impl;

import com.grandhaven.dao.MenuItemDao;
import com.grandhaven.model.MenuItem;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * MenuItemDaoImpl — Đọc và ghi {@code menu_item} bằng PreparedStatement.
 *
 * <p>Layer:   DAO (implementation)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC19
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// DAO bảng menu_item: M4 đọc thực đơn; trang Admin quản lý món cũng dùng (insert, update, setAvailable).
public class MenuItemDaoImpl implements MenuItemDao {

    // COLUMNS: các cột của menu_item dùng chung cho mọi SELECT (khớp map()).
    // [DỊCH SQL → TIẾNG VIỆT] COLUMNS — các cột lấy từ bảng menu_item (thực đơn): mã món, tên món, mô tả, nhóm món
    //   (category), loại bữa (meal_type),
    // NÚT BẤM / TRANG: Hiện tên, mô tả, giá, ảnh món trên trang chọn món, trang Gọi thêm và trang quản trị.
    // giá, chất gây dị ứng (allergens), nhãn chế độ ăn (dietary_tags), đường dẫn ảnh (image_path), còn phục vụ không
    //   (is_available).
    private static final String COLUMNS =  // = [các cột món ở trên]
            // = mã món, tên món, mô tả, nhóm món, loại bữa, giá, chất gây dị ứng, nhãn chế độ ăn, đường dẫn ảnh, còn
            //   phục vụ
            "menu_item_id, item_name, description, category, meal_type, price, allergens, dietary_tags, image_path, is_available";

    /** Additive migration so existing local databases can immediately store Dining images. */
    // ENSURE_IMAGE_COLUMN: tự thêm cột image_path nếu database cũ chưa có (ảnh món ăn).
    // [DỊCH SQL → TIẾNG VIỆT] ENSURE_IMAGE_COLUMN — IF COL_LENGTH(...) IS NULL = nếu bảng menu_item CHƯA có cột
    //   image_path thì ALTER TABLE ... ADD image_path NVARCHAR(260) NULL
    // NÚT BẤM / TRANG: Chạy tự động khi DAO cần cột ảnh; không gắn với nút nào.
    //   (tự thêm cột ảnh cho database cũ; có rồi thì không làm gì).
    private static final String ENSURE_IMAGE_COLUMN =
            // = IF COL_LENGTH(N'thực đơn(menu_item)', N'đường dẫn ảnh') chưa có
            "IF COL_LENGTH(N'dbo.menu_item', N'image_path') IS NULL "
            // = sửa cấu trúc bảng thực đơn(menu_item) thêm cột đường dẫn ảnh NVARCHAR(260) NULL
            + "ALTER TABLE dbo.menu_item ADD image_path NVARCHAR(260) NULL";
    // imageColumnReady: đã kiểm tra cột image_path chưa (volatile để các luồng thấy giá trị mới).
    private static volatile boolean imageColumnReady;

    /** {@inheritDoc} */
    @Override
    // Món còn bán của 1 loại bữa ("Breakfast", "Lunch", "Dinner", "A-la-carte").
    // [DB] SELECT bảng menu_item (dữ liệu do Admin, Module 1): món còn bán theo bữa
    // [DB] Xem trong SSMS: SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags, is_available
    //   FROM menu_item;
    public List<MenuItem> findAvailableByMealType(String mealType) throws SQLException {
        // sql: lọc meal_type và is_available = 1, sắp theo nhóm rồi tên.
        // [DỊCH SQL → TIẾNG VIỆT] Lấy các món ĐANG PHỤC VỤ của 1 loại bữa: WHERE meal_type = ? (đúng bữa) AND
        //   is_available = 1 (còn bán); ORDER BY nhóm món rồi tên món.
        // NÚT BẤM / TRANG: Trang chọn món (nút "Xác nhận món trong ngày") và trang Gọi thêm: danh sách món khách chọn.
        String sql = "SELECT " + COLUMNS + " FROM menu_item "  // = lấy [các cột món ở trên] từ thực đơn(menu_item)
                   // = ĐIỀU KIỆN: loại bữa = ? VÀ còn phục vụ = 1 sắp theo nhóm món, tên món
                   + "WHERE meal_type = ? AND is_available = 1 ORDER BY category, item_name";
        // items: kết quả.
        List<MenuItem> items = new ArrayList<>();
        // Mở Connection riêng (try-with-resources tự đóng).
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Bảo đảm có cột image_path.
            ensureImageColumn(conn);
            // ? 1 = mealType.
            ps.setString(1, mealType);
            // Chạy truy vấn,
            try (ResultSet rs = ps.executeQuery()) {
                // mỗi dòng →
                while (rs.next()) {
                    // đổi thành MenuItem (map) và thêm vào items.
                    items.add(map(rs));
                }
            }
        }
        // Trả danh sách món.
        return items;
    }

    @Override
    // Mọi món (kể cả hết hàng) — trang Admin dùng.
    // [DB] SELECT bảng menu_item: tất cả món (trang Master Data của Admin dùng)
    // [DB] Xem trong SSMS: SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags, is_available
    //   FROM menu_item;
    public List<MenuItem> findAll() throws SQLException {
        // sql: sắp theo loại bữa, nhóm, tên.
        // [DỊCH SQL → TIẾNG VIỆT] Lấy TẤT CẢ món trong thực đơn (kể cả món tạm ngưng — dùng cho trang quản lý), sắp
        //   theo bữa → nhóm → tên.
        // NÚT BẤM / TRANG: Trang quản trị Master Data (admin/master-data): bảng món ăn.
        // = lấy [các cột món ở trên] từ thực đơn(menu_item) sắp theo loại bữa, nhóm món, tên món
        String sql = "SELECT " + COLUMNS + " FROM menu_item ORDER BY meal_type, category, item_name";
        // items: kết quả.
        List<MenuItem> items = new ArrayList<>();
        // Mở Connection.
        try (Connection conn = DbContext.getConnection()) {
            // Bảo đảm có cột image_path.
            ensureImageColumn(conn);
            // Chạy truy vấn,
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                // mỗi dòng →
                while (rs.next()) {
                    // đổi thành MenuItem và thêm vào items.
                    items.add(map(rs));
                }
            }
        }
        // Trả danh sách.
        return items;
    }

    @Override
    // Tìm 1 món theo id.
    // [DB] SELECT bảng menu_item: một món theo mã
    // [DB] Xem trong SSMS: SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags, is_available
    //   FROM menu_item;
    public MenuItem findById(int menuItemId) throws SQLException {
        // sql: lọc menu_item_id.
        // [DỊCH SQL → TIẾNG VIỆT] Lấy 1 món theo mã món (menu_item_id = ?).
        // NÚT BẤM / TRANG: Trang quản trị Master Data: mở form sửa 1 món.
        // = lấy [các cột món ở trên] từ thực đơn(menu_item) ĐIỀU KIỆN: mã món = ?
        String sql = "SELECT " + COLUMNS + " FROM menu_item WHERE menu_item_id = ?";
        // Mở Connection.
        try (Connection conn = DbContext.getConnection()) {
            // Bảo đảm có cột image_path.
            ensureImageColumn(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                // ? 1 = menuItemId.
                ps.setInt(1, menuItemId);
                // Chạy truy vấn,
                try (ResultSet rs = ps.executeQuery()) {
                    // có → MenuItem; không → null.
                    return rs.next() ? map(rs) : null;
                }
            }
        }
    }

    @Override
    // Kiểm tra trùng tên món trong cùng loại bữa (Admin thêm / sửa món), bỏ qua chính món đang sửa.
    // [DB] SELECT bảng menu_item: kiểm tra trùng tên món trong cùng bữa (Admin dùng)
    // [DB] Xem trong SSMS: SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags, is_available
    //   FROM menu_item;
    public boolean existsByNameAndMealType(String itemName, String mealType, int excludeId) throws SQLException {
        // sql: có dòng nào cùng tên, cùng loại bữa, khác id không.
        // [DỊCH SQL → TIẾNG VIỆT] KIỂM TRA TRÙNG TÊN: có món nào khác (menu_item_id <> ?) cùng tên (item_name = ?) và
        //   cùng bữa (meal_type = ?) không? Có dòng trả về = trùng.
        // NÚT BẤM / TRANG: Trang quản trị Master Data: nút lưu món (chặn tên món trùng trong cùng bữa).
        //   SELECT 1 chỉ cần biết 'có / không', không cần lấy dữ liệu.
        // = lấy 1 từ thực đơn(menu_item) ĐIỀU KIỆN: tên món = ? VÀ loại bữa = ? VÀ mã món khác ?
        String sql = "SELECT 1 FROM menu_item WHERE item_name = ? AND meal_type = ? AND menu_item_id <> ?";
        // Mở Connection và chuẩn bị câu lệnh.
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            // ? 1 = tên món.
            ps.setString(1, itemName);
            // ? 2 = loại bữa.
            ps.setString(2, mealType);
            // ? 3 = id cần bỏ qua.
            ps.setInt(3, excludeId);
            // Chạy truy vấn,
            try (ResultSet rs = ps.executeQuery()) {
                // có dòng → true (trùng).
                return rs.next();
            }
        }
    }

    @Override
    // INSERT 1 món mới (Admin); trả menu_item_id mới.
    // [DB] INSERT bảng menu_item: Admin thêm món (Module 1, Master Data)
    // [DB] Xem trong SSMS: SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags, is_available
    //   FROM menu_item;
    public int insert(MenuItem item) throws SQLException {
        // sql: 9 cột, 9 dấu ?.
        // [DỊCH SQL → TIẾNG VIỆT] THÊM món mới vào thực đơn: ghi (tên, mô tả, nhóm, bữa, giá, dị ứng, nhãn chế độ ăn,
        //   ảnh, còn phục vụ) = 9 dấu ? điền bên dưới; mã món DB tự sinh.
        // NÚT BẤM / TRANG: Trang quản trị Master Data: nút lưu khi THÊM món mới.
        // = THÊM 1 dòng vào thực đơn(menu_item) (tên món, mô tả, nhóm món, loại bữa, giá, chất gây dị ứng, nhãn chế
        //   độ ăn, đường dẫn ảnh, còn phục vụ)
        String sql = "INSERT INTO menu_item (item_name, description, category, meal_type, price, allergens, dietary_tags, image_path, is_available) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";  // = với giá trị (?, ?, ?, ?, ?, ?, ?, ?, ?)
        // Mở Connection.
        try (Connection conn = DbContext.getConnection()) {
            // Bảo đảm có cột image_path.
            ensureImageColumn(conn);
            // Chuẩn bị câu lệnh, yêu cầu trả khoá tự tăng.
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                // Gán 9 tham số từ item (bindForSave).
                bindForSave(ps, item);
                // Chạy INSERT.
                ps.executeUpdate();
                // Đọc khoá vừa sinh,
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    // có →
                    if (keys.next()) {
                        // trả id mới.
                        return keys.getInt(1);
                    }
                }
            }
        }
        // Không có khoá → ném SQLException.
        throw new SQLException("Không thể tạo mã món ăn mới.");
    }

    @Override
    // Cập nhật 1 món (Admin).
    // [DB] UPDATE bảng menu_item: Admin sửa món (Module 1, Master Data)
    // [DB] Xem trong SSMS: SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags, is_available
    //   FROM menu_item;
    public void update(MenuItem item) throws SQLException {
        // sql: cập nhật 9 cột theo menu_item_id.
        // [DỊCH SQL → TIẾNG VIỆT] SỬA món có menu_item_id = ?: đổi cả 9 cột (tên, mô tả, nhóm, bữa, giá, dị ứng, nhãn
        //   chế độ ăn, ảnh, còn phục vụ). Số dòng sửa = 0 nghĩa là không có món đó.
        // NÚT BẤM / TRANG: Trang quản trị Master Data: nút lưu khi SỬA món.
        // = SỬA thực đơn(menu_item) đặt tên món = ?, mô tả = ?, nhóm món = ?, loại bữa = ?, giá = ?,
        String sql = "UPDATE menu_item SET item_name = ?, description = ?, category = ?, meal_type = ?, price = ?, "
                // = chất gây dị ứng = ?, nhãn chế độ ăn = ?, đường dẫn ảnh = ?, còn phục vụ = ? ĐIỀU KIỆN: mã món = ?
                + "allergens = ?, dietary_tags = ?, image_path = ?, is_available = ? WHERE menu_item_id = ?";
        // Nếu ẩn món: chỉ cho ẩn khi không còn đơn chưa giao (bữa trong gói hoặc gọi thêm) dùng món này.
        if (!item.isAvailable()) sql += " AND NOT EXISTS (SELECT 1 FROM meal_order_item mi JOIN daily_meal_order mo ON mo.meal_order_id=mi.meal_order_id WHERE mi.menu_item_id=menu_item.menu_item_id AND mo.order_status NOT IN ('Delivered','Cancelled')) AND NOT EXISTS (SELECT 1 FROM extra_fb_order_item ei JOIN extra_fb_order eo ON eo.extra_fb_order_id=ei.extra_fb_order_id WHERE ei.menu_item_id=menu_item.menu_item_id AND eo.order_status NOT IN ('Delivered','Cancelled'))";
        // Mở Connection.
        try (Connection conn = DbContext.getConnection()) {
            // Bảo đảm có cột image_path.
            ensureImageColumn(conn);
            // Chuẩn bị câu lệnh.
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                // Gán 9 tham số đầu từ item.
                bindForSave(ps, item);
                // ? 10 = menu_item_id.
                ps.setInt(10, item.getMenuItemId());
                // Không dòng nào đổi (món không có, hoặc còn đơn dở dang) →
                if (ps.executeUpdate() == 0) {
                    // ném SQLException.
                    throw new SQLException("This item is missing or has unfinished orders and cannot be hidden.");
                }
            }
        }
    }

    @Override
    // Bật / tắt còn bán của 1 món (Admin).
    // [DB] UPDATE bảng menu_item cột is_available: Admin bật / tắt món
    // [DB] Xem trong SSMS: SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags, is_available
    //   FROM menu_item;
    public void setAvailable(int menuItemId, boolean available) throws SQLException {
        // sql: cập nhật is_available.
        // [DỊCH SQL → TIẾNG VIỆT] BẬT / TẮT phục vụ: chỉ đổi cột is_available (1 = còn bán, 0 = tạm ngưng) cho món
        //   menu_item_id = ?.
        // NÚT BẤM / TRANG: Trang quản trị Master Data: công tắc Hoạt động / Tạm ngưng của món (POST
        //   /admin/master-data/toggle).
        // = SỬA thực đơn(menu_item) đặt còn phục vụ = ? ĐIỀU KIỆN: mã món = ?
        String sql = "UPDATE menu_item SET is_available = ? WHERE menu_item_id = ?";
        // Nếu tắt: chỉ cho tắt khi không còn đơn chưa giao dùng món này.
        if (!available) sql += " AND NOT EXISTS (SELECT 1 FROM meal_order_item mi JOIN daily_meal_order mo ON mo.meal_order_id=mi.meal_order_id WHERE mi.menu_item_id=menu_item.menu_item_id AND mo.order_status NOT IN ('Delivered','Cancelled')) AND NOT EXISTS (SELECT 1 FROM extra_fb_order_item ei JOIN extra_fb_order eo ON eo.extra_fb_order_id=ei.extra_fb_order_id WHERE ei.menu_item_id=menu_item.menu_item_id AND eo.order_status NOT IN ('Delivered','Cancelled'))";
        // Mở Connection và chuẩn bị câu lệnh.
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            // ? 1 = available.
            ps.setBoolean(1, available);
            // ? 2 = menuItemId.
            ps.setInt(2, menuItemId);
            // Không dòng nào đổi →
            if (ps.executeUpdate() == 0) {
                // ném SQLException.
                throw new SQLException("This item is missing or has unfinished orders and cannot be hidden.");
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    // đọc nhiều món theo mã (giá, trạng thái)
    // LUỒNG Xác nhận món · 6b → 7: MealOrderServiceImpl.java dòng 1349 (đơn mới → INSERT)
    // [DB] SELECT bảng menu_item theo nhiều mã (khoá đọc): giá và trạng thái các món khách chọn
    // [DB] Xem trong SSMS: SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags, is_available
    //   FROM menu_item;
    public Map<Integer, MenuItem> findByIds(Connection conn, Collection<Integer> ids) throws SQLException {
        // result: id → MenuItem (giữ thứ tự).
        Map<Integer, MenuItem> result = new LinkedHashMap<>();
        // Không có id →
        if (ids == null || ids.isEmpty()) {
            // trả map rỗng.
            return result;
        }
        // Bảo đảm có cột image_path.
        ensureImageColumn(conn);
        // placeholders: chuỗi "?, ?, ?" đúng số id (vẫn bind tham số, không nối giá trị vào SQL).
        StringBuilder placeholders = new StringBuilder();
        // Lặp theo số id,
        for (int i = 0; i < ids.size(); i++) {
            // thêm "?" hoặc ", ?".
            placeholders.append(i == 0 ? "?" : ", ?");
        }
        // sql: WITH (HOLDLOCK) giữ khoá đọc tới hết transaction (giá không đổi giữa chừng).
        // [DỊCH SQL → TIẾNG VIỆT] Lấy nhiều món cùng lúc: WHERE menu_item_id IN (?, ?, ...) (dấu ? được tạo theo số
        //   món). WITH (HOLDLOCK) giữ khoá đọc tới hết transaction
        // NÚT BẤM / TRANG: Nút "Xác nhận món trong ngày" và "Gọi thêm · Tính vào biệt thự": kiểm tra giá, tình trạng
        //   món rồi mới ghi đơn.
        //   để giá/tình trạng món không bị đổi giữa lúc kiểm tra và lúc ghi đơn.
        // = lấy [các cột món ở trên] từ thực đơn(menu_item) [giữ khoá đọc] ĐIỀU KIỆN: mã món thuộc ( [danh sách
        //   ?,?,...] )
        String sql = "SELECT " + COLUMNS + " FROM menu_item WITH (HOLDLOCK) WHERE menu_item_id IN (" + placeholders + ")";
        // Chuẩn bị câu lệnh trên conn.
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // index: vị trí dấu ? (bắt đầu 1).
            int index = 1;
            // Duyệt từng id,
            for (Integer id : ids) {
                // gán vào dấu ? kế tiếp.
                ps.setInt(index++, id);
            }
            // Chạy truy vấn,
            try (ResultSet rs = ps.executeQuery()) {
                // mỗi dòng →
                while (rs.next()) {
                    // đổi thành MenuItem,
                    MenuItem item = map(rs);
                    // đưa vào map theo id.
                    result.put(item.getMenuItemId(), item);
                }
            }
        }
        // Trả map.
        return result;
    }

    /** {@inheritDoc} */
    @Override
    // Bản tự mở Connection riêng (khi không trong transaction).
    public Map<Integer, MenuItem> findByIds(Collection<Integer> ids) throws SQLException {
        // Không có id →
        if (ids == null || ids.isEmpty()) {
            // map rỗng.
            return new LinkedHashMap<>();
        }
        // Mở Connection,
        try (Connection conn = DbContext.getConnection()) {
            // gọi bản có Connection ở trên.
            return findByIds(conn, ids);
        }
    }

    // Đổi 1 dòng ResultSet thành MenuItem.
    private MenuItem map(ResultSet rs) throws SQLException {
        // item = đối tượng mới:
        MenuItem item = new MenuItem();
        // menu_item_id,
        item.setMenuItemId(rs.getInt("menu_item_id"));
        // item_name,
        item.setItemName(rs.getString("item_name"));
        // description,
        item.setDescription(rs.getString("description"));
        // category,
        item.setCategory(rs.getString("category"));
        // meal_type,
        item.setMealType(rs.getString("meal_type"));
        // price,
        item.setPrice(rs.getBigDecimal("price"));
        // allergens (vd "Shellfish, Coconut"),
        item.setAllergens(rs.getString("allergens"));
        // dietary_tags (vd "Vegan, Gluten-Free"),
        item.setDietaryTags(rs.getString("dietary_tags"));
        // image_path (đường dẫn ảnh, có thể null),
        item.setImagePath(rs.getString("image_path"));
        // is_available.
        item.setAvailable(rs.getBoolean("is_available"));
        // Trả món.
        return item;
    }

    // Gán 9 tham số đầu của INSERT / UPDATE từ item.
    private static void bindForSave(PreparedStatement ps, MenuItem item) throws SQLException {
        // ? 1 = item_name.
        ps.setString(1, item.getItemName());
        // ? 2 = description.
        ps.setString(2, item.getDescription());
        // ? 3 = category.
        ps.setString(3, item.getCategory());
        // ? 4 = meal_type.
        ps.setString(4, item.getMealType());
        // ? 5 = price.
        ps.setBigDecimal(5, item.getPrice());
        // ? 6 = allergens.
        ps.setString(6, item.getAllergens());
        // ? 7 = dietary_tags.
        ps.setString(7, item.getDietaryTags());
        // ? 8 = image_path.
        ps.setString(8, item.getImagePath());
        // ? 9 = is_available.
        ps.setBoolean(9, item.isAvailable());
    }

    // Thêm cột image_path vào DB nếu chưa có (chỉ làm 1 lần mỗi lần chạy ứng dụng).
    private static void ensureImageColumn(Connection connection) throws SQLException {
        // Đã kiểm tra rồi →
        if (imageColumnReady) {
            // thôi.
            return;
        }
        // Khoá để 2 luồng không cùng chạy ALTER TABLE.
        synchronized (MenuItemDaoImpl.class) {
            // Kiểm tra lại sau khi lấy khoá,
            if (imageColumnReady) {
                // đã có thì thôi.
                return;
            }
            // Chuẩn bị câu IF … ALTER TABLE,
            try (PreparedStatement ps = connection.prepareStatement(ENSURE_IMAGE_COLUMN)) {
                // chạy,
                ps.executeUpdate();
                // đánh dấu đã sẵn sàng.
                imageColumnReady = true;
            }
        }
    }
}
