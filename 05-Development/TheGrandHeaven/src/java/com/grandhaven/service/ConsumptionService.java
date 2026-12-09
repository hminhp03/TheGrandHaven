package com.grandhaven.service;

import com.grandhaven.constant.LaundryStatus;
import com.grandhaven.dto.HousekeepingActor;
import com.grandhaven.dto.request.LaundryRecordRequest;
import com.grandhaven.dto.request.LaundryTicketFilter;
import com.grandhaven.dto.request.MinibarRecordRequest;
import com.grandhaven.dto.response.LaundryPageResponse;
import com.grandhaven.dto.response.LaundryTicketResponse;
import com.grandhaven.dto.response.MinibarHistoryView;
import com.grandhaven.dto.response.MinibarPageResponse;
import com.grandhaven.dto.response.MinibarRecordResponse;
import com.grandhaven.dto.response.VillaStayView;
import java.util.List;
import java.util.UUID;

/**
 * ============================================================================
 * INTERFACE DỊCH VỤ KIỂM KÊ TIÊU THỤ MINIBAR VÀ DỊCH VỤ GIẶT LÀ (SERVICE LAYER)
 * ============================================================================
 * Layer   : Service Interface
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Kiểm kê đồ uống minibar và tiện ích tiêu hao tại villa),
 *           UC30 (Tiếp nhận và giao trả đồ giặt là buồng phòng)
 * BR      : BR-02 (Biểu giá niêm yết DB), BR-03 (Phân quyền 2 tầng Housekeeper),
 *           BR-07 (Đẩy tự động chi phí tiêu thụ vào Folio của khách tại Module 5),
 *           BR-10 (Chống sửa giá - nhân viên chỉ nhập số lượng tiêu thụ)
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Đảm bảo nguyên tắc bảo vệ doanh thu resort: Nhân viên buồng phòng khi kiểm kê
 *   chỉ được nhập số lượng hàng hóa (Quantity-only). Hệ thống tự động khớp đơn giá niêm yết
 *   trong CSDL và đẩy tức thời dòng nợ vào Folio của khách hàng đang lưu trú.
 * - Xử lý tính toán chính xác bằng BigDecimal chống sai số làm tròn tiền tệ.
 * - Áp dụng Idempotency Key (UUID submissionId) chống ghi nhận trùng lặp giao dịch.
 * ============================================================================
 * @author Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * @since v1.0
 */
public interface ConsumptionService {

    /**
     * UC28, UC30 — Lấy danh sách các kỳ lưu trú đang hoạt động (phòng đang có khách Checked-in).
     * 
     * @param actor nhân viên thao tác
     * @return danh sách các kỳ lưu trú đang mở Folio
     */
    List<VillaStayView> getOpenActiveStays(HousekeepingActor actor);

    /**
     * UC28 — Lấy lịch sử các đợt kiểm kê minibar gần nhất phục vụ giám sát.
     * 
     * @param actor nhân viên thao tác
     * @param limit số lượng bản ghi tối đa cần lấy
     * @return danh sách các đợt kiểm kê minibar
     */
    List<MinibarHistoryView> getRecentMinibarHistory(HousekeepingActor actor, int limit);

    /**
     * UC28 — Nạp dữ liệu khởi tạo cho màn hình kiểm kê minibar tại một villa xác định.
     * 
     * @param actor   nhân viên thao tác
     * @param villaId mã villa cần kiểm kê
     * @return MinibarPageResponse chứa danh mục đồ uống, tiện ích và lịch sử tiêu thụ
     */
    MinibarPageResponse getMinibarPage(HousekeepingActor actor, int villaId);

    /**
     * UC28, BR-07, BR-10 — Ghi nhận kiểm kê tiêu thụ minibar và tự động đẩy phí vào Folio khách.
     * Mở JDBC Transaction đảm bảo tính toàn vẹn ACID giữa Module 6 và Module 5.
     * 
     * @param actor   nhân viên buồng phòng ghi nhận
     * @param request chứa villaId, UUID submissionId và số lượng từng món đồ tiêu thụ
     * @return MinibarRecordResponse kết quả ghi nhận và tổng số tiền đã tính vào Folio
     */
    MinibarRecordResponse recordMinibar(HousekeepingActor actor, MinibarRecordRequest request);

    /**
     * UC28 — Tra cứu lại biên lai kiểm kê minibar dựa trên mã UUID submissionId.
     * 
     * @param actor        nhân viên thao tác
     * @param submissionId mã giao dịch duy nhất
     * @return thông tin chi tiết đợt kiểm kê
     */
    MinibarRecordResponse getMinibarRecord(HousekeepingActor actor, UUID submissionId);

    /**
     * UC30 — Nạp dữ liệu danh mục biểu giá và tùy chọn dịch vụ cho màn hình giặt là.
     * 
     * @param actor   nhân viên thao tác
     * @param villaId mã villa gửi đồ giặt
     * @return LaundryPageResponse chứa danh mục trang phục, loại dịch vụ, thời gian trả
     */
    LaundryPageResponse getLaundryPage(HousekeepingActor actor, int villaId);

    /**
     * UC30, BR-07, BR-10 — Tạo phiếu dịch vụ giặt là mới và tự động đẩy phí vào Folio khách.
     * 
     * @param actor   nhân viên buồng phòng nhận đồ
     * @param request chứa danh sách trang phục, loại dịch vụ (Wash/Dry/Press), thời gian trả (Standard/Express)
     * @return LaundryTicketResponse phiếu biên nhận giặt là
     */
    LaundryTicketResponse recordLaundry(HousekeepingActor actor, LaundryRecordRequest request);

    /**
     * UC30 — Lấy danh sách các phiếu giặt là theo bộ lọc (villa, trạng thái xử lý).
     * 
     * @param actor  nhân viên thao tác
     * @param filter bộ lọc theo villaId và trạng thái LaundryStatus
     * @return danh sách các phiếu giặt là
     */
    List<LaundryTicketResponse> getLaundryTickets(HousekeepingActor actor, LaundryTicketFilter filter);

    /**
     * UC30 — Tra cứu thông tin chi tiết một phiếu giặt là theo mã định danh.
     * 
     * @param actor     nhân viên thao tác
     * @param laundryId mã phiếu giặt là
     * @return LaundryTicketResponse chi tiết phiếu và các dòng trang phục
     */
    LaundryTicketResponse getLaundryTicket(HousekeepingActor actor, int laundryId);

    /**
     * UC30 — Xác nhận nhân viên đã giao trả đồ giặt sạch tận phòng cho khách lưu trú.
     * 
     * @param actor     nhân viên thực hiện giao đồ
     * @param laundryId mã phiếu giặt là cần hoàn tất
     * @return phiếu giặt là sau khi cập nhật trạng thái DELIVERED
     */
    LaundryTicketResponse deliverLaundry(HousekeepingActor actor, int laundryId);
}
