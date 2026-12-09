package com.grandhaven.service;

/**
 * Ghi nhận sự đồng ý rõ ràng của khách đối với dữ liệu nhạy cảm.
 *
 * Layer: Service
 * Module: 1
 * UC: UC02
 * BR: BR-04
 * @author TheGrandHaven Team
 */
public interface ConsentService {
    /** BR-04: Ghi loại, thời điểm và IP xác nhận trước khi lưu dữ liệu nhạy cảm. */
    void recordConsent(int guestProfileId, String consentType, String ipAddress) throws Exception;
    boolean hasConsented(int guestProfileId, String consentType) throws Exception;
}
