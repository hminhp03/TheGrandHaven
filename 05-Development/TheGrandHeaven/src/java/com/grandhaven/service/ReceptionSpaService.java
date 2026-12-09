package com.grandhaven.service;

import com.grandhaven.dto.request.ExtraSpaBookingRequest;
import com.grandhaven.dto.request.ReceptionCancelRequest;
import com.grandhaven.dto.request.SessionStatusRequest;
import com.grandhaven.dto.response.OverdueSessionDto;
import com.grandhaven.dto.response.ReceptionStayPageResponse;
import com.grandhaven.dto.response.SlotSearchResponse;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.dto.response.StaySearchResponse;
import java.time.LocalDate;
import java.util.List;

/**
 * ReceptionSpaService — UC15 lễ tân đặt buổi (trả phí, hoặc trong gói — gói C) cho người đang ở phòng; lễ tân huỷ
 * buổi (L21).
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC15 (include UC12)
 * <p>BR:      BR-01, BR-02, BR-03, BR-07
 * <p>Actor:   Receptionist
 *
 * <p>ADR: ADR-M3-001, ADR-M3-006, ADR-M3-007
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [ReceptionSpaServlet] → ReceptionSpaService.method() → ReceptionSpaServiceImpl
 *     → SpaBookingEngine / SpaAvailabilityService → SpaSessionDao, FolioDao → DB (spa_session, folio_line_item)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface ReceptionSpaService {

    /**
     * UC15 bước 1 — tìm kỳ lưu trú theo số villa, mã đặt phòng hoặc tên tài khoản đã gắn. Chỉ phòng Checked-In.
     *
     * @param keyword từ khoá lễ tân nhập (số villa, mã đặt phòng hoặc tên tài khoản)
     * @return danh sách kỳ lưu trú Checked-In khớp từ khoá
     * @throws com.grandhaven.spa.support.BusinessException M3-001 khi từ khoá quá dài; M3-017 khi lỗi database
     */
    List<StaySearchResponse> searchStays(String keyword);

    /**
     * UC15 bước 2 — trang của một kỳ lưu trú: tài khoản đã gắn phòng, số buổi trong gói còn lại, dịch vụ trả phí,
     * các buổi sắp tới (BR-03: không có dữ liệu sức khoẻ).
     *
     * @param roomBookingId mã {@code room_booking} của phòng đang Checked-In
     * @return thông tin kỳ lưu trú cho màn hình lễ tân
     * @throws com.grandhaven.spa.support.BusinessException M3-002
     */
    ReceptionStayPageResponse getStayPage(int roomBookingId);

    /**
     * UC15 + UC12 — tìm khung giờ trống (BR-01: chỉ gợi ý, chưa khoá). Gói C: dùng cho cả buổi trong gói và trả phí
     * (khung giờ không phụ thuộc loại buổi); loại buổi do cờ "còn trong gói" của trang phòng quyết định.
     *
     * @param roomBookingId           mã {@code room_booking} của phòng
     * @param recipientGuestProfileId người nhận buổi dưới dạng khoá RecipientKey: tài khoản (dương) hoặc khách chỉ có
     *                                tên trong bản khai lưu trú (âm); phải đang ở phòng
     * @param spaServiceId            dịch vụ được chọn
     * @param date                    ngày cần tìm
     * @return các khung giờ gợi ý (kèm lý do khi rỗng và ngày gợi ý AF11-1)
     * @throws com.grandhaven.spa.support.BusinessException M3-001, M3-002, M3-006, M3-014
     */
    default SlotSearchResponse findExtraSlots(int roomBookingId, int recipientGuestProfileId, int spaServiceId,
            LocalDate date) {
        return findExtraSlots(roomBookingId, recipientGuestProfileId, spaServiceId, date, 0);
    }

    /**
     * Như {@link #findExtraSlots(int, int, int, LocalDate)}; với liệu trình đôi (Q14) tìm giờ cho CẢ CẶP.
     *
     * @param partnerGuestProfileId người thứ hai của cặp (khoá RecipientKey, khác người nhận, cùng phòng); {@code 0}
     *                              với dịch vụ khác
     * @throws com.grandhaven.spa.support.BusinessException như trên, thêm M3-026 khi liệu trình đôi thiếu người thứ hai
     */
    SlotSearchResponse findExtraSlots(int roomBookingId, int recipientGuestProfileId, int spaServiceId,
            LocalDate date, int partnerGuestProfileId);

    /**
     * UC15 — lễ tân đặt buổi. BR-01: khoá therapist + phòng + hạn mức phòng trong cùng transaction.
     * <ul>
     *   <li>Trả phí: BR-07 ghi phí vào folio của {@code room_booking}; đặt được bất cứ lúc nào trong kỳ lưu trú, trừ dịch
     *       vụ còn đặt được trong gói (Q6, M3-018).</li>
     *   <li>Trong gói (gói C): trừ hạn mức phòng, không có dòng phí; hạn mức vừa hết → M3-005 / M3-006, không tự chuyển
     *       sang tính phí.</li>
     * </ul>
     *
     * @param actorAccountId tài khoản lễ tân thực hiện (lấy từ session)
     * @param request        phòng, người nhận, dịch vụ, giờ bắt đầu, therapist đã chọn và loại buổi
     * @return buổi vừa đặt
     * @throws com.grandhaven.spa.support.BusinessException M3-001, M3-002, M3-005, M3-006, M3-007, M3-010, M3-011,
     *                                                      M3-014, M3-018
     */
    SpaSessionResponse bookExtraSession(int actorAccountId, ExtraSpaBookingRequest request);

    /**
     * UC15 — lễ tân huỷ buổi Scheduled chưa bắt đầu, lý do bắt buộc, không áp 24h (L21). BR-07: buổi trả phí được ghi
     * dòng phí âm vào folio.
     *
     * @param actorAccountId tài khoản lễ tân thực hiện (lấy từ session)
     * @param request        mã buổi và lý do huỷ
     * @return buổi sau khi huỷ
     * @throws com.grandhaven.spa.support.BusinessException M3-001, M3-003, M3-009, M3-011
     */
    SpaSessionResponse cancelSession(int actorAccountId, ReceptionCancelRequest request);

    /**
     * Gói A — lễ tân đóng buổi Completed / No-Show khi therapist chưa đóng: chỉ buổi Scheduled đã qua GIỜ KẾT THÚC;
     * ghi người đóng {@code RECEPTION} + audit. Buổi phải thuộc đúng phòng đang xem.
     *
     * @param actorAccountId tài khoản lễ tân (lấy từ session)
     * @param roomBookingId  phòng đang xem trên màn lễ tân
     * @param request        mã buổi và trạng thái (Completed hoặc No-Show)
     * @return buổi sau khi đóng
     * @throws com.grandhaven.spa.support.BusinessException M3-001, M3-003, M3-009, M3-021 (chưa tới giờ kết thúc)
     */
    SpaSessionResponse closeSession(int actorAccountId, int roomBookingId, SessionStatusRequest request);

    /**
     * Gói A — mọi buổi Scheduled đã qua giờ kết thúc mà chưa ai đóng (toàn spa), giờ kết thúc sớm nhất trước; lỗi đọc
     * không làm hỏng trang (trả danh sách rỗng).
     *
     * @return danh sách buổi quá giờ chưa đóng (nhắc lễ tân đóng — buổi chưa đóng chặn check-out)
     */
    List<OverdueSessionDto> findOverdueSessions();

    /**
     * Gói B — đổi therapist của buổi sắp tới, GIỮ nguyên giờ và phòng (lễ tân / Admin; không áp 24 giờ). Therapist mới
     * phải trong ca và rảnh (kể cả khoảng nghỉ Q12); kiểm lại dưới khoá.
     *
     * @param actorAccountId        lễ tân / Admin (lấy từ session)
     * @param roomBookingId         phòng đang xem
     * @param sessionId             buổi cần đổi người (phải thuộc phòng đang xem, chưa bắt đầu)
     * @param newTherapistAccountId therapist mới
     * @param byAdmin               {@code true} khi Admin thao tác (ghi vào audit)
     * @throws com.grandhaven.spa.support.BusinessException M3-001, M3-002, M3-003, M3-007, M3-009, M3-010
     */
    void reassignTherapist(int actorAccountId, int roomBookingId, int sessionId, int newTherapistAccountId,
            boolean byAdmin);
}
