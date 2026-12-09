package com.grandhaven.service;

import com.grandhaven.dto.request.VillaSearchCriteria;
import com.grandhaven.dto.response.VillaCatalogResponse;
import com.grandhaven.model.Amenity;
import com.grandhaven.model.VillaCategory;
import com.grandhaven.model.VillaCategoryBookingInfo;
import com.grandhaven.model.VillaCategoryImage;
import com.grandhaven.util.PricingPolicy;
import java.sql.SQLException;
import java.util.List;

/**
 * Hợp đồng Service cung cấp danh mục villa, thông tin hiển thị và số lượng còn trống theo ngày.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC06, UC07, UC09
 * <p>BR: Data BR #8 — lọc loại villa theo sức chứa và trạng thái đang bán
 *
 * @author Student 2
 */
public interface VillaService {
    /** UC06 — Lấy các loại villa đang mở bán và gắn giá đã gồm thuế/phí. */
    List<VillaCategory> getActiveCategories() throws SQLException;
    /** UC06 — Tra cứu loại villa đang hoạt động; trả null nếu không tồn tại hoặc đã ngừng bán. */
    VillaCategory getCategoryById(int categoryId) throws SQLException;

    /**
     * UC06/UC07: tìm kiếm, lọc và sắp xếp danh mục có thể đặt.
     * Khi truyền đủ hai ngày, kết quả kèm tồn kho theo loại villa; {@code onlyAvailable} loại loại đã hết suất.
     */
    VillaCatalogResponse searchCatalog(VillaSearchCriteria criteria, java.time.LocalDate checkIn,
                                       java.time.LocalDate checkOut, boolean onlyAvailable) throws SQLException;

    /** Lấy ảnh nổi bật và ảnh thư viện của một loại villa theo thứ tự hiển thị. */
    List<VillaCategoryImage> getImages(int categoryId) throws SQLException;

    /** Lấy tiện nghi của một loại villa cùng thông tin tiện nghi bao gồm hay tùy chọn. */
    List<Amenity> getAmenities(int categoryId) throws SQLException;

    /** Số villa còn trống theo villa_category_id cho khoảng [checkIn, checkOut). */
    java.util.Map<Integer, Integer> getAvailability(java.time.LocalDate checkIn,
                                                    java.time.LocalDate checkOut) throws SQLException;

    /** Lấy tỷ lệ thuế và phí dịch vụ hiện hành dùng để tính giá hiển thị cho khách. */
    PricingPolicy getPricingPolicy() throws SQLException;

    /** Lấy nội dung chi tiết phòng cho luồng đặt chỗ, ánh xạ theo villa_category_id. */
    java.util.Map<Integer, VillaCategoryBookingInfo> getBookingInfos() throws SQLException;
}
