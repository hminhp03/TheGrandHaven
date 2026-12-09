package com.grandhaven.util;

import com.grandhaven.constant.IdDocumentType;
import com.grandhaven.exception.BusinessException;

/**
 * Kiểm tra định dạng và che số giấy tờ tùy thân (CCCD/hộ chiếu) trong luồng khai báo lưu trú.
 * 
 * Layer: Util
 * Module: 2
 * UC: UC08
 * BR: BR-06, Decree 356/2025
 * @author Phan Hải Minh
 */
public class IdDocumentValidator {

    /** Kiểm tra số giấy tờ phù hợp loại giấy tờ; dữ liệu không đạt yêu cầu bị từ chối theo UC08. */
    public static void validate(IdDocumentType type, String number) {
        if (type == null || number == null || number.trim().isEmpty()) {
            throw new BusinessException("M2-001", "ID document type and number cannot be empty", 400);
        }
        String clean = number.trim();
        if (type == IdDocumentType.CCCD) {
            if (!clean.matches("^\\d{12}$")) {
                throw new BusinessException("M2-001", "CCCD must consist of exactly 12 numeric digits", 400);
            }
        } else if (type == IdDocumentType.PASSPORT) {
            if (!clean.matches("^[A-Z0-9]{7,12}$")) {
                throw new BusinessException("M2-001", "Passport number must be 7-12 alphanumeric characters", 400);
            }
        } else if (type == IdDocumentType.BIRTH_CERTIFICATE) {
            // Mẫu giấy khai sinh có thể khác theo cơ quan cấp; chỉ chấp nhận chữ, số, "/" và "-".
            if (!clean.matches("^[A-Z0-9/\\-]{3,20}$")) {
                throw new BusinessException("M2-001",
                        "Birth certificate number must be 3-20 letters, digits, \"/\" or \"-\"", 400);
            }
        }
    }

    /** Che phần giữa của số giấy tờ để lễ tân đối chiếu mà không lộ toàn bộ thông tin cá nhân. */
    public static String mask(String number) {
        if (number == null || number.length() <= 4) {
            return "****";
        }
        int len = number.length();
        int visiblePrefix = Math.min(3, len / 3);
        int visibleSuffix = Math.min(3, len / 3);
        String prefix = number.substring(0, visiblePrefix);
        String suffix = number.substring(len - visibleSuffix);
        String stars = "*".repeat(len - visiblePrefix - visibleSuffix);
        return prefix + stars + suffix;
    }
}
