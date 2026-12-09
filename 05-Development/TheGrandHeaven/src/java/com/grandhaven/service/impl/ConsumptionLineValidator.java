// Khai báo package: lớp thuộc tầng service/impl của Module 6.
package com.grandhaven.service.impl;

// Nhập AncillaryCategory: nhóm món minibar/amenity (đồ uống, đồ ăn vặt...).
import com.grandhaven.constant.AncillaryCategory;
// Nhập GarmentCategory: loại quần áo gửi giặt (áo sơ mi, váy...).
import com.grandhaven.constant.GarmentCategory;
// Nhập LaundryLineRequest: một dòng đồ giặt do form gửi lên (loại đồ + số lượng).
import com.grandhaven.dto.request.LaundryLineRequest;
// Nhập MinibarLineRequest: một dòng minibar do form gửi lên (mã món + số lượng).
import com.grandhaven.dto.request.MinibarLineRequest;
// Nhập BusinessException: lỗi nghiệp vụ có mã (M6-001...) và mã HTTP, để hiển thị cho người dùng.
import com.grandhaven.exception.BusinessException;
// Nhập AncillaryItem: món trong danh mục minibar lấy từ database.
import com.grandhaven.model.AncillaryItem;
// Nhập LaundryRequestItem: dòng đồ giặt đã được kiểm tra, sẵn sàng lưu.
import com.grandhaven.model.LaundryRequestItem;
// Nhập MinibarConsumption: dòng minibar đã được kiểm tra, sẵn sàng lưu.
import com.grandhaven.model.MinibarConsumption;
// Nhập HousekeepingPolicy: các giới hạn cấu hình (số dòng tối đa, số lượng tối đa...).
import com.grandhaven.util.HousekeepingPolicy;
// Các import java.util bên dưới: danh sách, tập hợp, bản đồ dùng trong hàm kiểm tra.
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ============================================================================
 * THÀNH PHẦN KIỂM TRA TÍNH HỢP LỆ DỮ LIỆU TIÊU DÙNG DỊCH VỤ (SERVICE HELPER)
 * ============================================================================
 * Layer   : Service Helper
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Giặt ủi), UC29 (Minibar)
 * BR      : Data BR #14 (Chặn số lượng âm, vượt hạn mức tối đa)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Kiểm tra tính hợp lệ dữ liệu tiêu dùng đầu vào (Input Validation) trước khi xử lý tài chính.
 * - Đảm bảo số lượng vật phẩm > 0, không vượt quá định mức quy định của phòng nghỉ resort.
 * ============================================================================
 */
// Lớp final: chỉ chứa hàm static kiểm tra và chuẩn hóa dữ liệu form minibar/giặt (không tính tiền).
public final class ConsumptionLineValidator {
    // Constructor private: không cho tạo đối tượng.
    private ConsumptionLineValidator() {
    }

    // Ghi chú gốc: chỉ kiểm tra số lượng, tuyệt đối không nhận hay tính tiền ở bước này.
    // D-HK: validate quantities only; never accept or calculate a charge.
    // Hàm normalizeMinibar: kiểm tra các dòng minibar và gộp các dòng trùng món, trả về danh sách sạch.
    public static List<MinibarConsumption> normalizeMinibar(
            // lines: các dòng người dùng nhập; catalog: danh mục món đang có (mã món -> món).
            List<MinibarLineRequest> lines, Map<String, AncillaryItem> catalog,
            // policy: giới hạn cấu hình lấy từ HousekeepingPolicy.
            HousekeepingPolicy policy) {
        // Nếu không có dòng nào (null hoặc rỗng)...
        if (lines == null || lines.isEmpty()) {
            // ...ném lỗi M6-001 "chưa ghi nhận đơn" với mã HTTP 400 (yêu cầu sai).
            throw new BusinessException("M6-001", "Phòng chưa ghi nhận đơn", 400);
        }
        // Nếu số dòng vượt giới hạn cấu hình (mặc định 30 dòng)...
        if (lines.size() > policy.maxMinibarLines()) {
            // ...ném lỗi dữ liệu không hợp lệ ở trường lines.
            throw invalid("lines");
        }
        // Bản đồ mã món -> tổng số lượng; LinkedHashMap giữ nguyên thứ tự người dùng nhập.
        Map<String, Integer> quantities = new LinkedHashMap<>();
        // Duyệt từng dòng người dùng nhập.
        for (MinibarLineRequest line : lines) {
            // Dòng bị coi là sai nếu: dòng null, hoặc không có mã món, hoặc mã món chỉ là khoảng trắng,
            if (line == null || line.getItemCode() == null || line.getItemCode().trim().isEmpty()
                    // hoặc số lượng nhỏ hơn 1, hoặc lớn hơn số lượng tối đa cho mỗi dòng (mặc định 50).
                    || line.getQuantity() < 1 || line.getQuantity() > policy.maxQuantityPerLine()) {
                // Ném lỗi dữ liệu không hợp lệ ở trường quantity.
                throw invalid("quantity");
            }
            // Tra món trong danh mục theo mã (đã bỏ khoảng trắng hai đầu).
            AncillaryItem item = catalog.get(line.getItemCode().trim());
            // Món không tồn tại hoặc đang bị ẩn (không còn bán) thì không được ghi nhận.
            if (item == null || !item.isActive()) {
                // Ném lỗi không hợp lệ ở trường itemCode.
                throw invalid("itemCode");
            }
            // Cộng dồn: nếu cùng một món xuất hiện nhiều dòng thì cộng số lượng lại (getOrDefault trả 0 nếu chưa có).
            int combined = quantities.getOrDefault(item.getItemCode(), 0) + line.getQuantity();
            // Tổng sau khi cộng dồn cũng không được vượt số lượng tối đa cho mỗi món.
            if (combined > policy.maxQuantityPerLine()) {
                // Vượt thì ném lỗi trường quantity.
                throw invalid("quantity");
            }
            // Lưu tổng số lượng mới của món vào bản đồ.
            quantities.put(item.getItemCode(), combined);
        }
        // Danh sách kết quả: mỗi món chỉ còn một dòng đã gộp.
        List<MinibarConsumption> result = new ArrayList<>();
        // Duyệt từng cặp (mã món, tổng số lượng) trong bản đồ.
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            // Lấy lại thông tin món từ danh mục (để lấy tên, nhóm).
            AncillaryItem item = catalog.get(entry.getKey());
            // Tạo đối tượng dòng minibar mới.
            MinibarConsumption consumption = new MinibarConsumption();
            // Gán mã món.
            consumption.setItemCode(item.getItemCode());
            // Gán tên món.
            consumption.setItemName(item.getItemName());
            // Đổi nhóm món từ chuỗi trong database sang enum AncillaryCategory.
            consumption.setItemCategory(AncillaryCategory.fromDbValue(item.getItemCategory()));
            // Gán số lượng đã cộng dồn.
            consumption.setQuantity(entry.getValue());
            // Thêm vào danh sách kết quả.
            result.add(consumption);
        }
        // Trả về danh sách không cho sửa đổi (unmodifiable) để tầng sau không vô tình thay đổi dữ liệu đã kiểm tra.
        return Collections.unmodifiableList(result);
    }

    // Hàm normalizeLaundry: kiểm tra các dòng đồ giặt và gộp các dòng trùng loại quần áo.
    public static List<LaundryRequestItem> normalizeLaundry(
            // lines: các dòng người dùng nhập; policy: giới hạn cấu hình.
            List<LaundryLineRequest> lines, HousekeepingPolicy policy) {
        // Không có dòng nào thì phiếu giặt trống...
        if (lines == null || lines.isEmpty()) {
            // ...ném lỗi M6-001 "chưa ghi nhận đồ giặt là" mã HTTP 400.
            throw new BusinessException("M6-001", "Chưa ghi nhận đồ giặt là", 400);
        }
        // Bản đồ loại quần áo -> tổng số lượng, giữ nguyên thứ tự nhập.
        Map<GarmentCategory, Integer> quantities = new LinkedHashMap<>();
        // Biến đếm tổng số món của cả phiếu (để so với giới hạn tổng).
        int itemCount = 0;
        // Duyệt từng dòng đồ giặt.
        for (LaundryLineRequest line : lines) {
            // Dòng sai nếu: dòng null hoặc không có loại quần áo,
            if (line == null || line.getCategory() == null
                    // hoặc số lượng nhỏ hơn 1 hoặc lớn hơn 100 cho một dòng.
                    || line.getQuantity() < 1 || line.getQuantity() > 100) {
                // Ném lỗi trường quantity.
                throw invalid("quantity");
            }
            // Cộng dồn số lượng của cùng một loại quần áo.
            int combined = quantities.getOrDefault(line.getCategory(), 0) + line.getQuantity();
            // Một loại quần áo cộng dồn không được quá 100...
            if (combined > 100) {
                // ...vượt thì ném lỗi trường quantity.
                throw invalid("quantity");
            }
            // Lưu tổng mới của loại quần áo vào bản đồ.
            quantities.put(line.getCategory(), combined);
            // Cộng vào tổng số món của cả phiếu.
            itemCount += line.getQuantity();
            // Nếu tổng số món vượt giới hạn cấu hình (mặc định 200)...
            if (itemCount > policy.maxLaundryItems()) {
                // ...ném lỗi trường itemCount.
                throw invalid("itemCount");
            }
        }
        // Danh sách kết quả: mỗi loại quần áo chỉ còn một dòng.
        List<LaundryRequestItem> result = new ArrayList<>();
        // Duyệt từng cặp (loại quần áo, tổng số lượng).
        for (Map.Entry<GarmentCategory, Integer> entry : quantities.entrySet()) {
            // Tạo đối tượng dòng đồ giặt mới.
            LaundryRequestItem item = new LaundryRequestItem();
            // Gán loại quần áo.
            item.setGarmentCategory(entry.getKey());
            // Gán số lượng đã cộng dồn.
            item.setQuantity(entry.getValue());
            // Thêm vào danh sách kết quả.
            result.add(item);
        }
        // Trả về danh sách không cho sửa đổi.
        return Collections.unmodifiableList(result);
    }

    // Hàm itemCodes: lấy ra tập hợp các mã món minibar có trong form (để truy vấn danh mục một lần).
    public static Set<String> itemCodes(List<MinibarLineRequest> lines) {
        // LinkedHashSet: tập hợp không trùng, giữ thứ tự thêm vào.
        java.util.LinkedHashSet<String> codes = new java.util.LinkedHashSet<>();
        // Duyệt từng dòng form.
        for (MinibarLineRequest line : lines) {
            // Chỉ lấy dòng không null và có mã món.
            if (line != null && line.getItemCode() != null) {
                // Thêm mã món (đã bỏ khoảng trắng) vào tập hợp.
                codes.add(line.getItemCode().trim());
            }
        }
        // Trả về tập hợp không cho sửa đổi.
        return Collections.unmodifiableSet(codes);
    }

    // Hàm itemCount: tính tổng số lượng món của các dòng đồ giặt.
    public static int itemCount(List<LaundryRequestItem> items) {
        // Biến đếm bắt đầu từ 0.
        int count = 0;
        // Duyệt từng dòng đồ giặt.
        for (LaundryRequestItem item : items) {
            // Cộng số lượng của dòng vào tổng.
            count += item.getQuantity();
        }
        // Trả về tổng số món.
        return count;
    }

    // Hàm tiện ích tạo lỗi dữ liệu không hợp lệ cho một trường; để các chỗ trên gọi ngắn gọn.
    private static BusinessException invalid(String field) {
        // Mã M6-001, thông báo kèm tên trường sai, mã HTTP 400 (yêu cầu không hợp lệ).
        return new BusinessException("M6-001", "Dữ liệu không hợp lệ: " + field, 400);
    }
}
