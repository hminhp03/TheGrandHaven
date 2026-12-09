package com.grandhaven.service;

import com.grandhaven.constant.KitchenRole;
import com.grandhaven.constant.MealOrderStatus;
import com.grandhaven.dto.request.DaySelectionRequest;
import com.grandhaven.dto.request.KitchenOrderRef;
import com.grandhaven.dto.response.ActiveStay;
import com.grandhaven.dto.response.DayPlanResponse;
import com.grandhaven.dto.response.KitchenOrderCard;
import com.grandhaven.dto.response.PrepDashboardResponse;
import java.time.LocalDate;
import java.util.List;

/**
 * MealOrderService — Chọn món theo bữa (UC16), dashboard bếp (UC17 + UC20), đổi trạng thái (UC18).
 *
 * <p>Layer:   Service (interface)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC17, UC18, UC20
 * <p>BR:      BR-03, BR-04, BR-05
 * <p>Actor:   Guest, Chef
 *
 * <p>{@code guestProfileId} / {@code actorAccountId} luôn do Controller lấy từ session,
 * KHÔNG từ form. Lỗi nghiệp vụ ném {@code BusinessException} với mã {@code M4-xxx}.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 * @version 1.3
 */
public interface MealOrderService {

    /**
     * Tra hồ sơ khách của tài khoản đang đăng nhập.
     * @throws com.grandhaven.exception.BusinessException M4-004 nếu tài khoản không có hồ sơ khách
     */
    int resolveGuestProfileId(int accountId);

    /**
     * UC16 + EF16-1 + AF16-1: dữ liệu 1 ngày — thực đơn đã lọc theo hồ sơ CHÍNH tài khoản cho từng
     * bữa trong gói, lựa chọn hiện tại, giờ chốt, và các món gọi thêm của ngày.
     *
     * @param date ngày muốn xem; {@code null} hoặc ngoài kỳ lưu trú → ngày gần nhất trong kỳ
     * @throws com.grandhaven.exception.BusinessException M4-003 khi không có phòng Checked-In
     */
    default DayPlanResponse getDayPlan(int guestProfileId, LocalDate date) {
        return getDayPlan(guestProfileId, null, date, null);
    }

    /**
     * Như {@link #getDayPlan(int, LocalDate)}, nhưng thanh chọn ngày hiện tuần (Thứ Hai → Chủ Nhật, lịch Dương)
     * chứa {@code weekOf}: khách lật từng tuần một, kể cả tuần ngoài kỳ lưu trú. Ngày đang chọn không đổi.
     *
     * @param weekOf một ngày bất kỳ trong tuần muốn xem; {@code null} → tuần của ngày đang chọn
     * @throws com.grandhaven.exception.BusinessException M4-003 khi không có phòng Checked-In
     */
    default DayPlanResponse getDayPlan(int guestProfileId, LocalDate date, LocalDate weekOf) {
        return getDayPlan(guestProfileId, null, date, weekOf);
    }

    /**
     * UC16 — Các phòng Checked-In của tài khoản (người đặt hoặc thành viên), cho màn Chọn phòng.
     * Một tài khoản có thể ở nhiều villa cùng lúc, mỗi villa một gói riêng.
     *
     * @param guestProfileId khách đang đăng nhập
     * @return danh sách phòng, mới nhận trước; rỗng nếu không có phòng Checked-In
     * @throws com.grandhaven.exception.BusinessException M4-013 nếu lỗi database
     */
    List<ActiveStay> listStays(int guestProfileId);

    /**
     * Như {@link #getDayPlan(int, LocalDate, LocalDate)} cho đúng phòng {@code roomBookingId}.
     *
     * @param guestProfileId khách đang đăng nhập
     * @param roomBookingId  phòng khách đã chọn; {@code null} khi khách chỉ có một phòng
     * @param date           ngày muốn xem; {@code null} hoặc ngoài kỳ lưu trú → ngày gần nhất trong kỳ
     * @param weekOf         một ngày trong tuần muốn xem; {@code null} → tuần của ngày đang chọn
     * @return dữ liệu cho màn Chọn món / Xác nhận / Gọi thêm
     * @throws com.grandhaven.exception.BusinessException M4-003 nếu phòng không thuộc khách hoặc không còn
     *         Checked-In (BR-03); M4-015 nếu khách ở nhiều villa mà chưa chọn phòng
     */
    DayPlanResponse getDayPlan(int guestProfileId, Integer roomBookingId, LocalDate date, LocalDate weekOf);

    /**
     * UC16 + AF16-1: lưu lựa chọn các bữa còn mở của 1 ngày trong MỘT transaction.
     * Bữa có 0 suất → huỷ đơn hiện có. Giá đọc từ DB (ADR-M4-004); lọc lại món (chống giả mạo).
     *
     * @throws com.grandhaven.exception.BusinessException M4-001, M4-002, M4-003, M4-005, M4-007,
     *         M4-008, M4-010, M4-013
     */
    default void saveDaySelections(int guestProfileId, int actorAccountId, DaySelectionRequest request) {
        saveDaySelections(guestProfileId, null, actorAccountId, request);
    }

    /**
     * Như {@link #saveDaySelections(int, int, DaySelectionRequest)} cho đúng phòng {@code roomBookingId}.
     *
     * @param guestProfileId khách đang đăng nhập
     * @param roomBookingId  phòng khách đã chọn; {@code null} khi khách chỉ có một phòng
     * @param actorAccountId tài khoản ghi vào audit_log
     * @param request        các bữa và món đã chọn
     * @throws com.grandhaven.exception.BusinessException như trên, thêm M4-015 (chưa chọn phòng) và
     *         M4-016 (bữa đã chọn cho villa khác)
     */
    void saveDaySelections(int guestProfileId, Integer roomBookingId, int actorAccountId, DaySelectionRequest request);

    /**
     * Huỷ 1 đơn trước giờ chốt (Ordered → Cancelled).
     * @throws com.grandhaven.exception.BusinessException M4-002, M4-007, M4-009
     */
    void cancelSelection(int guestProfileId, int actorAccountId, int mealOrderId);

    /**
     * UC17 + UC20: dashboard bếp — gom theo bữa và theo món, cảnh báo dị ứng theo đơn,
     * chỉ số villa (ADR-M4-008). Ghi audit READ (KitchenHealthDataAccessed).
     */
    PrepDashboardResponse getPrepDashboard(LocalDate date, int actorAccountId);

    /** Như trên; {@code includeHealth = false} (F&amp;B Staff) thì không đọc health_profile, không có cờ dị ứng. */
    PrepDashboardResponse getPrepDashboard(LocalDate date, int actorAccountId, boolean includeHealth);

    /** UC17/UC18: chi tiết 1 đơn cho bếp. @throws com.grandhaven.exception.BusinessException M4-009 */
    KitchenOrderCard getKitchenOrderDetail(KitchenOrderRef ref, int actorAccountId);

    /** Như trên; {@code includeHealth = false} (F&amp;B Staff) thì không đọc health_profile. */
    KitchenOrderCard getKitchenOrderDetail(KitchenOrderRef ref, int actorAccountId, boolean includeHealth);

    /**
     * UC18: bếp chuyển trạng thái theo {@link MealOrderStatus#canTransitionTo}, compare-and-set,
     * ghi audit UPDATE kèm thời điểm đổi (UC18 bước 3).
     *
     * @throws com.grandhaven.exception.BusinessException M4-007, M4-009
     */
    void updateStatus(KitchenOrderRef ref, MealOrderStatus next, int actorAccountId, KitchenRole role);

    /**
     * Như {@link #updateStatus(KitchenOrderRef, MealOrderStatus, int, KitchenRole)} kèm lý do (v1.6: khách trả lại
     * món, Delivered → Returned). Lý do chỉ ghi vào audit_log, tối đa 200 ký tự.
     */
    void updateStatus(KitchenOrderRef ref, MealOrderStatus next, int actorAccountId, KitchenRole role, String reason);
}
