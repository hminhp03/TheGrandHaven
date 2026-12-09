package com.grandhaven.service;

import com.grandhaven.model.RetreatPackage;
import com.grandhaven.dto.response.PackageDetailResponse;
import com.grandhaven.model.PackageVillaRate;
import java.sql.SQLException;
import java.util.Map;
import java.util.List;

/**
 * Hợp đồng Service truy vấn gói retreat đang bán, giá theo loại villa và nội dung trang chi tiết.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC06
 * <p>BR: Không có
 * @author Student 2
 */
public interface RetreatPackageService {
    /** UC06 — Lấy danh sách các gói đang mở bán. */
    List<RetreatPackage> getActivePackages() throws SQLException;

    /**
     * UC06: Tìm gói đang bán theo mục tiêu, từ khóa tên dạng văn bản thường và loại villa tùy chọn.
     *
     * @throws com.grandhaven.exception.BusinessException for invalid filters
     */
    List<RetreatPackage> searchActivePackages(String goalCategory, String keyword, Integer villaCategoryId)
            throws SQLException;

    /** UC06: Lấy các mục tiêu xuất hiện trong những gói đang bán. */
    List<String> getActiveGoalCategories() throws SQLException;
    /** UC06 — Returns an active package, or {@code null} when it does not exist. */
    RetreatPackage getPackageById(int packageId) throws SQLException;

    /** Lấy tên các loại villa áp dụng cho từng gói, ánh xạ theo package_id. */
    Map<Integer, List<String>> getPackageVillaNames() throws SQLException;

    /** Lấy toàn bộ mức giá, ánh xạ package_id → villa_category_id → mức giá tương ứng. */
    Map<Integer, Map<Integer, PackageVillaRate>> getAllRates() throws SQLException;

    /** Lấy giá một gói tại loại villa; trả null nếu gói không được bán ở loại đó. */
    PackageVillaRate getRate(int packageId, int villaCategoryId) throws SQLException;

    /** Lấy giá khởi điểm đã gồm thuế/phí của từng gói đang bán, ánh xạ theo package_id. */
    Map<Integer, java.math.BigDecimal> getStartingPrices() throws SQLException;

    /** Dựng dữ liệu trang chi tiết gồm thông tin gói, giá theo villa và các quyền lợi liên quan. */
    PackageDetailResponse getPackageDetail(int packageId) throws SQLException;
}
