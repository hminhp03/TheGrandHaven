package com.grandhaven.service;

import com.grandhaven.dto.request.ArrivalFilter;
import com.grandhaven.dto.request.CheckInRequest;
import com.grandhaven.dto.request.DeskPaymentRequest;
import com.grandhaven.dto.request.ResidenceDeclarationRequest;
import com.grandhaven.dto.request.WalkInRequest;
import com.grandhaven.dto.response.ArrivalBoardResponse;
import com.grandhaven.dto.response.ArrivalDetailResponse;
import com.grandhaven.dto.response.ArrivalRowResponse;
import com.grandhaven.dto.response.BookingConfirmationResponse;
import com.grandhaven.dto.response.CheckInResultResponse;
import com.grandhaven.dto.response.DeclarationRowResponse;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service Interface cho UC08 — lễ tân đón khách: danh sách đến, khai báo lưu trú, gán villa, check-in.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC08 (AF08-1, AF08-2, EF08-1, EF08-2, no-show)
 * <p>BR: BR-06, BR-11, Data BR #14
 *
 * @author Phan Hải Minh
 */
public interface CheckInService {

    /** UC08 bước 1: danh sách booking đến trong ngày kèm thanh toán, khai báo và mức sẵn sàng của villa. */
    List<ArrivalRowResponse> getArrivals(LocalDate date) throws SQLException;

    /** UC08 bước 1: lọc danh sách khách đến và tổng hợp số lượng theo mức sẵn sàng để lễ tân xử lý. */
    ArrivalBoardResponse getArrivalBoard(LocalDate date, ArrivalFilter filter) throws SQLException;

    /** UC08 no-show: các booking Confirmed đã qua ngày đến nhưng còn chờ lễ tân xác nhận kết quả. */
    List<ArrivalRowResponse> getOverdueArrivals() throws SQLException;

    /**
     * Lễ tân xác nhận khách của booking Confirmed không đến; booking chuyển No-Show và suất villa được giải phóng.
     * Hệ thống không tự đánh dấu. Ngày đến chỉ được xác nhận từ {@code NoShowPolicy.CONFIRMABLE_FROM};
     * ngày đã qua có thể được xử lý sau.
     */
    void markNoShow(int actorAccountId, int bookingId) throws SQLException;

    /** Lịch lễ tân: các kỳ lưu trú giao với khoảng [from, to], kèm trạng thái sẵn sàng của villa. */
    List<ArrivalRowResponse> getStays(LocalDate from, LocalDate to) throws SQLException;

    /** Dashboard: danh sách booking có ngày trả phòng đúng ngày được yêu cầu. */
    List<ArrivalRowResponse> getDepartures(LocalDate date) throws SQLException;

    /** Tra cứu mã booking như GH-000012 hoặc số ID; trả null nếu không tìm thấy booking hợp lệ. */
    Integer findBookingId(String code) throws SQLException;

    /** UC08 bước 2: chi tiết + tờ khai đã che số + villa đủ điều kiện + lý do chưa check-in được. */
    ArrivalDetailResponse getArrivalDetail(int bookingId) throws SQLException;

    /** UC08 bước 3–4: kiểm tra và mã hóa số giấy tờ của từng người trước khi lưu. */
    void addDeclaration(int actorAccountId, ResidenceDeclarationRequest request) throws SQLException;

    /**
     * UC08 tra cứu: giải mã số giấy tờ của booking để lễ tân đối chiếu với bản gốc tại quầy.
     * Lượt truy cập được ghi audit cùng transaction; nếu audit lỗi thì không trả dữ liệu.
     */
    String revealDeclarationNumber(int actorAccountId, int bookingId, int declarationId) throws SQLException;

    /**
     * UC08 tra cứu: tìm khai báo các kỳ lưu trú trước có cùng fingerprint để hỗ trợ khách quay lại.
     * {@code idType} có thể null để tìm mọi loại giấy tờ; dữ liệu cũ chưa có fingerprint không thể dò tìm.
     * Thao tác được audit nhưng không ghi số giấy tờ vào log.
     */
    List<DeclarationRowResponse> findPriorDeclarations(int actorAccountId, int bookingId, String idType,
                                                       String idNumber) throws SQLException;

    /** Xoá tờ khai khi booking chưa check-in. */
    void removeDeclaration(int actorAccountId, int bookingId, int declarationId) throws SQLException;

    /**
     * UC08 bước 5–7: lễ tân chọn villa vật lý cùng loại (request.villaId) rồi gán và check-in trong một transaction.
     * Hệ thống không tự gán villa trước đó.
     */
    CheckInResultResponse checkIn(int actorAccountId, CheckInRequest request) throws SQLException;

    /**
     * EF08-2 / AF08-1: ghi nhận tiền cọc/toàn bộ cho booking Pending hoặc thu số dư khi khách check-in.
     * Thanh toán cọc/toàn bộ tại quầy sẽ xác nhận booking Pending.
     */
    void recordDeskPayment(int actorAccountId, DeskPaymentRequest request) throws SQLException;

    /** AF08-2: thêm khách vào danh sách chờ khi chưa có villa sạch thuộc loại đã đặt. */
    void addToWaitlist(int actorAccountId, int bookingId) throws SQLException;

    /** AF08-2: gỡ booking khỏi danh sách chờ villa. */
    void removeFromWaitlist(int actorAccountId, int bookingId) throws SQLException;

    /** AF08-1: tạo booking tại quầy cho khách đã có tài khoản (check-in hôm nay). */
    List<BookingConfirmationResponse> createWalkIn(int actorAccountId, WalkInRequest request)
            throws SQLException;
}
