package com.grandhaven.service;

import com.grandhaven.dto.request.SepayTransferRequest;
import com.grandhaven.dto.response.BookingVnpayResult;

/**
 * Hợp đồng nhận thông báo chuyển khoản SePay và tra trạng thái thanh toán booking của khách sở hữu.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: BR-03
 *
 * @author TheGrandHaven Team
 */
public interface SepayPaymentService {
    /** Tiếp nhận và đối chiếu giao dịch chuyển khoản đến với booking đang chờ thanh toán. */
    void receive(SepayTransferRequest transfer);

    /** Trả trạng thái giao dịch nếu reference thuộc booking của tài khoản được yêu cầu. */
    BookingVnpayResult status(int accountId, String reference);
}
