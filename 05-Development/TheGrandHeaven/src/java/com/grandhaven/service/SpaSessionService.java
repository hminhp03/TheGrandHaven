package com.grandhaven.service;

import com.grandhaven.constant.DayAvailability;
import com.grandhaven.dto.request.GuestSlotRequest;
import com.grandhaven.dto.request.PaidSpaBookingRequest;
import com.grandhaven.dto.request.SpaBookingRequest;
import com.grandhaven.dto.request.SpaRescheduleRequest;
import com.grandhaven.dto.response.SlotSearchResponse;
import com.grandhaven.dto.response.SpaBookingPageResponse;
import com.grandhaven.dto.response.SpaMemberChoice;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.dto.response.SpaStayChoice;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * SpaSessionService — khách tự đặt spa bằng tài khoản của chính mình.
 *
 * <p>{@code guestProfileId} và {@code actorAccountId} luôn lấy từ session ở Controller, không bao giờ từ form.
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (AF11-1, AF11-2, EF11-1, EF11-2, mở rộng "Đặt buổi trả phí"), include UC12
 * <p>BR:      BR-01, BR-02, BR-07
 * <p>Actor:   Guest
 *
 * <p>ADR: ADR-M3-001, ADR-M3-002, ADR-M3-005, ADR-M3-006, ADR-M3-007
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [ScheduleSpaSessionServlet / RescheduleSpaSessionServlet / CancelSpaSessionServlet]
 *     → SpaSessionService.method() → SpaSessionServiceImpl → SpaBookingEngine → SpaSessionDao
 *     → DB (spa_session, folio_line_item, audit_log)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface SpaSessionService {

    /**
     * UC11 bước 1: dịch vụ trong gói, số buổi còn lại CỦA PHÒNG (D3), lịch sắp tới của chính tài khoản.
     * Luôn kèm dịch vụ trả phí + giá; dịch vụ còn đặt được trong gói có {@code includedAvailable = true} (Q6, sửa
     * 2026-10-14).
     *
     * <p>Chỉ dùng khi tài khoản có đúng một phòng Checked-In; có từ hai phòng thì ném M3-019 — dùng
     * {@link #getBookingPage(int, Integer)} với phòng khách đã chọn.
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập (lấy từ session)
     * @return dữ liệu trang đặt spa của khách
     * @throws com.grandhaven.spa.support.BusinessException M3-002 khi tài khoản không có phòng Checked-In (Q7),
     *                                                      M3-019 khi có nhiều phòng mà chưa chọn
     */
    default SpaBookingPageResponse getBookingPage(int guestProfileId) {
        return getBookingPage(guestProfileId, null);
    }

    /**
     * UC11 bước 1 trên đúng phòng khách đã chọn ở màn chọn phòng. Hạn mức, buổi đã dùng và lịch sắp tới đều tính
     * riêng theo phòng đó (ADR-M3-007).
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập (lấy từ session)
     * @param roomBookingId  phòng khách chọn; {@code null} = tự lấy khi tài khoản chỉ có một phòng. Giá trị này luôn
     *                       được kiểm tra: khách phải là người đặt hoặc thành viên của phòng và phòng còn Checked-In
     * @return dữ liệu trang đặt spa của phòng đó
     * @throws com.grandhaven.spa.support.BusinessException M3-002 khi không có phòng Checked-In hợp lệ cho khách,
     *                                                      M3-019 khi có nhiều phòng mà {@code roomBookingId} là null
     */
    SpaBookingPageResponse getBookingPage(int guestProfileId, Integer roomBookingId);

    /**
     * Màn chọn phòng — mọi phòng Checked-In của tài khoản (người đặt hoặc thành viên), mỗi phòng kèm gói, kỳ lưu trú
     * và số buổi trong gói còn lại của riêng phòng đó để khách so sánh.
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập (lấy từ session)
     * @return các phòng Checked-In, nhận phòng sớm trước
     * @throws com.grandhaven.spa.support.BusinessException M3-002 khi tài khoản không có phòng Checked-In (Q7)
     */
    List<SpaStayChoice> listStays(int guestProfileId);

    /**
     * Bước "Ai sẽ dùng liệu trình này?" — mọi người của phòng đã chọn (người đặt phòng + thành viên đã gắn phòng) để
     * khách đặt cho mình hoặc đặt hộ người khác trong phòng. Mỗi người kèm số buổi sắp tới trong phòng và cờ chưa có
     * hồ sơ sức khoẻ thể chất (chỉ để cảnh báo mềm, không kèm nội dung — BR-03). Quỹ buổi trong gói vẫn dùng chung cả
     * phòng.
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập (lấy từ session)
     * @param roomBookingId  phòng khách đã chọn; {@code null} khi tài khoản chỉ có một phòng
     * @return các thành viên của phòng, người đang đăng nhập đứng đầu rồi tới người đặt phòng
     * @throws com.grandhaven.spa.support.BusinessException M3-002 khi phòng không hợp lệ với khách, M3-019 khi có nhiều
     *                                                      phòng mà chưa chọn
     */
    List<SpaMemberChoice> listMembers(int guestProfileId, Integer roomBookingId);

    /**
     * UC11 bước 3–5 + UC12 + AF11-1. Người nhận = {@code request.recipientGuestProfileId()} (một thành viên của
     * phòng) hoặc chính {@code guestProfileId} khi để trống. Khi đổi lịch ({@code excludeSessionId != null}) người
     * nhận là người nhận của buổi đó, bỏ qua kiểm tra quota và loại chính buổi đó (L22).
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập (lấy từ session)
     * @param request        dịch vụ, ngày, chế độ INCLUDED / PAID, therapist ưu tiên, buổi đang đổi lịch (nếu có)
     * @return các khung giờ gợi ý (kèm lý do khi rỗng và ngày gợi ý AF11-1)
     * @throws com.grandhaven.spa.support.BusinessException M3-001, M3-002, M3-003, M3-005, M3-006, M3-008, M3-009,
     *                                                      M3-014 (người dùng liệu trình không thuộc phòng), M3-018,
     *                                                      M3-019
     */
    SlotSearchResponse findSlots(int guestProfileId, GuestSlotRequest request);

    /**
     * UC12, Q13 — mức còn chỗ (còn nhiều / ít / hết) của từng ngày trên dải chọn ngày. Gọi sau {@link #findSlots}
     * thành công với cùng {@code request}; ngày ngoài kỳ lưu trú luôn {@code NONE}.
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập (lấy từ session)
     * @param request        dịch vụ, therapist ưu tiên, buổi đang đổi lịch (trường {@code date} bị bỏ qua)
     * @param dates          các ngày trên dải chọn ngày
     * @return mức của từng ngày theo thứ tự {@code dates}
     * @throws com.grandhaven.spa.support.BusinessException M3-001 khi thiếu dữ liệu, M3-002 khi không có phòng
     *                                                      Checked-In
     */
    Map<LocalDate, DayAvailability> getDayAvailability(int guestProfileId, GuestSlotRequest request,
            List<LocalDate> dates);

    /**
     * UC11 — đặt buổi trong gói. BR-01: khoá therapist + phòng trong cùng transaction; EF11-2 / Q6: kiểm tra
     * hạn mức của phòng dưới khoá. Người nhận là {@code request.recipientGuestProfileId()} (đặt hộ thành viên cùng
     * phòng) hoặc chính khách đang đăng nhập; {@code actorAccountId} luôn là người thao tác.
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập (người đặt buổi)
     * @param actorAccountId tài khoản thực hiện (lấy từ session)
     * @param request        dịch vụ, giờ bắt đầu, therapist đã chọn và ghi chú (tuỳ chọn)
     * @return buổi vừa đặt
     * @throws com.grandhaven.spa.support.BusinessException M3-001, M3-002, M3-005, M3-006, M3-007, M3-010, M3-014
     */
    SpaSessionResponse bookIncludedSession(int guestProfileId, int actorAccountId, SpaBookingRequest request);

    /**
     * UC11 mở rộng "Đặt buổi trả phí" — đặt được bất cứ lúc nào trong kỳ lưu trú, trừ dịch vụ còn đặt được trong gói
     * (Q6, sửa 2026-10-14; ném M3-018). BR-01: khoá therapist + phòng trong cùng transaction; BR-07: ghi dòng phí vào
     * folio của {@code room_booking}. Giá đọc từ DB. Module 3 KHÔNG thu tiền (Q3).
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập (người đặt buổi)
     * @param actorAccountId tài khoản thực hiện (lấy từ session)
     * @param request        dịch vụ, giờ bắt đầu, therapist đã chọn, hình thức thanh toán, ghi chú (tuỳ chọn) và người
     *                       dùng liệu trình (tuỳ chọn)
     * @return buổi vừa đặt
     * @throws com.grandhaven.spa.support.BusinessException M3-001, M3-002, M3-006, M3-007, M3-010, M3-011, M3-014,
     *                                                      M3-018
     */
    SpaSessionResponse bookPaidSession(int guestProfileId, int actorAccountId, PaidSpaBookingRequest request);

    /**
     * AF11-2 — đổi lịch, chỉ khi còn hơn 24 giờ (Q10). Người đổi là bất kỳ ai trong phòng của buổi (đặt hộ cho nhau);
     * người nhận của buổi KHÔNG đổi. BR-01: khoá lại therapist + phòng mới.
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập (thành viên của phòng có buổi)
     * @param actorAccountId tài khoản thực hiện (lấy từ session)
     * @param request        mã buổi, giờ bắt đầu mới và therapist mới
     * @return buổi sau khi đổi lịch
     * @throws com.grandhaven.spa.support.BusinessException M3-001, M3-002, M3-003, M3-006, M3-007, M3-008, M3-009,
     *                                                      M3-010
     */
    SpaSessionResponse rescheduleSession(int guestProfileId, int actorAccountId, SpaRescheduleRequest request);

    /**
     * AF11-2 — khách huỷ buổi khi còn hơn 24 giờ (Q10, L21): buổi của chính mình hoặc buổi đã đặt hộ cho người khác
     * trong cùng phòng. BR-07: buổi trả phí được ghi dòng phí âm.
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập (thành viên của phòng có buổi)
     * @param actorAccountId tài khoản thực hiện (lấy từ session)
     * @param sessionId      mã buổi cần huỷ
     * @return buổi sau khi huỷ
     * @throws com.grandhaven.spa.support.BusinessException M3-001, M3-003, M3-008, M3-009, M3-011
     */
    SpaSessionResponse cancelSession(int guestProfileId, int actorAccountId, int sessionId);

    /**
     * UC11 — lịch sắp tới mà chính tài khoản là người nhận (Q-MY); lịch cả phòng xem ở
     * {@link #getBookingPage(int, Integer)}.
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập
     * @return các buổi sắp tới mà tài khoản là người nhận
     * @throws com.grandhaven.spa.support.BusinessException M3-017 khi lỗi database
     */
    List<SpaSessionResponse> getMySessions(int guestProfileId);

    /**
     * UC11 — lịch spa của cả phòng thuộc một gói (booking) để hiện trong lịch trình: mọi buổi chưa huỷ, kể cả đã xong,
     * mỗi buổi kèm tên người dùng liệu trình và cờ đổi giờ / huỷ. Chỉ phòng Checked-In mà khách là người đặt hoặc
     * thành viên; gói chưa nhận phòng hoặc không thuộc khách → danh sách rỗng (không báo lỗi).
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập
     * @param bookingId      mã booking (gói) cần xem
     * @return các buổi của phòng thuộc gói, theo thứ tự thời gian
     * @throws com.grandhaven.spa.support.BusinessException M3-017 khi lỗi database
     */
    List<SpaSessionResponse> getStaySessions(int guestProfileId, int bookingId);

    /**
     * UC11 — trang xác nhận, chỉ khi khách là người nhận hoặc là thành viên của phòng có buổi (đặt hộ cho nhau).
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập
     * @param sessionId      mã buổi
     * @return buổi của phòng mà khách thuộc về, kèm tên người dùng liệu trình
     * @throws com.grandhaven.spa.support.BusinessException M3-003
     */
    SpaSessionResponse getSessionForOwner(int guestProfileId, int sessionId);

    /**
     * Q14 — liệu trình đôi: buổi còn lại (còn Scheduled) trong cùng cặp với buổi đã cho, để màn hình đổi lịch / lịch
     * trình hiện tên người thứ hai.
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập (người nhận hoặc thành viên phòng)
     * @param sessionId      một buổi của cặp
     * @return buổi của người thứ hai; {@code null} khi buổi không thuộc cặp nào hoặc khách không xem được
     */
    default SpaSessionResponse getCouplePartner(int guestProfileId, int sessionId) {
        return null;
    }

    /**
     * RR-LH-1 — số buổi khách còn tự đặt được cho một người trong một ngày (để hiện ở hộp xác nhận trước khi đặt).
     * Chỉ để hiển thị: Service vẫn kiểm tra lại dưới khoá khi đặt (M3-024).
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập (phải là người đặt hoặc thành viên của phòng)
     * @param roomBookingId  phòng đang đặt
     * @param recipientKey   người dùng liệu trình (RecipientKey)
     * @param date           ngày diễn ra buổi
     * @return số buổi còn đặt được (không âm); {@code -1} khi tắt giới hạn
     * @throws com.grandhaven.spa.support.BusinessException M3-002 khi khách không thuộc phòng
     */
    int guestSessionsLeftOnDate(int guestProfileId, Integer roomBookingId, int recipientKey, java.time.LocalDate date);

    /**
     * RR-LH-1 — số lần khách còn tự huỷ được hôm nay của từng phòng (để hiện ở hộp xác nhận trước khi huỷ).
     * Chỉ để hiển thị: Service vẫn kiểm tra lại dưới khoá khi huỷ (M3-025). Caller chỉ truyền các phòng đã thuộc
     * lịch trình của chính khách; phòng không còn Checked-In bị bỏ qua.
     *
     * @param roomBookingIds các phòng có buổi khách còn huỷ được
     * @return phòng → số lần còn huỷ (không âm); {@code -1} khi tắt giới hạn
     */
    Map<Integer, Integer> guestCancelsLeftToday(java.util.Collection<Integer> roomBookingIds);
}
