package com.grandhaven.service.impl;

import com.grandhaven.dto.response.SpaInclusion;
import com.grandhaven.spa.support.dao.RetreatPackageDao;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PackageCredits — hạn mức buổi spa của một phòng, tính từ gói + số khách + số đêm.
 *
 * <p>Mỗi dòng {@code package_spa_inclusion} có số buổi gốc và phạm vi: {@code PER_STAY} (cố định cả lần đặt),
 * {@code PER_GUEST_STAY} (nhân số khách) hoặc {@code PER_GUEST_NIGHT} (nhân số khách và số đêm). Các dòng cùng
 * {@code choice_group} là phương án thay thế của nhau nên chỉ tính một lần vào tổng; hạn mức của từng dịch vụ
 * trong nhóm vẫn là cả hạn mức nhóm. Gói không có dòng nào (gói do quản trị tạo) dùng lại số cố định
 * {@code retreat_package.included_spa_sessions} như trước.
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC15
 * <p>BR:      Không có
 * <p>Actor:   Guest, Receptionist
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl / SpaBookingEngine → [PackageCredits.load] → CreditCalculator
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
final class PackageCredits {

    private final int total;
    private final List<SpaInclusion> inclusions;

    private PackageCredits(int total, List<SpaInclusion> inclusions) {
        this.total = total;
        this.inclusions = inclusions;
    }

    /**
     * Đọc gói từ database rồi tính hạn mức cho phòng (không giới hạn số khách được hưởng).
     *
     * @param packageDao dao gói nghỉ dưỡng
     * @param packageId  gói của phòng
     * @param guestCount số khách của lần đặt phòng
     * @param nights     số đêm lưu trú
     * @return hạn mức đã tính
     * @throws SQLException khi lỗi truy vấn database
     */
    static PackageCredits load(RetreatPackageDao packageDao, int packageId, int guestCount, int nights)
            throws SQLException {
        return load(packageDao, packageId, guestCount, nights, Integer.MAX_VALUE);
    }

    /**
     * Đọc gói từ database rồi tính hạn mức cho phòng.
     *
     * @param packageDao    dao gói nghỉ dưỡng
     * @param packageId     gói của phòng
     * @param guestCount    số khách của lần đặt phòng
     * @param nights        số đêm lưu trú
     * @param coveredGuests số khách tối đa được hưởng quyền lợi theo khách theo đêm của gói (theo loại villa)
     * @return hạn mức đã tính
     * @throws SQLException khi lỗi truy vấn database
     */
    static PackageCredits load(RetreatPackageDao packageDao, int packageId, int guestCount, int nights,
            int coveredGuests) throws SQLException {
        return compute(packageDao.findIncludedSpaSessions(packageId), packageDao.findSpaInclusions(packageId),
                guestCount, nights, coveredGuests);
    }

    /**
     * Tính hạn mức từ dữ liệu đã đọc (tách riêng để test không cần database).
     *
     * @param fixedIncluded {@code retreat_package.included_spa_sessions}, dùng khi gói không có dòng spa nào
     * @param rows          các dòng {@code package_spa_inclusion} của gói
     * @param guestCount    số khách của lần đặt phòng, tối thiểu 1
     * @param nights        số đêm lưu trú, tối thiểu 1
     * @return hạn mức đã tính
     */
    static PackageCredits compute(int fixedIncluded, List<SpaInclusion> rows, int guestCount, int nights) {
        return compute(fixedIncluded, rows, guestCount, nights, Integer.MAX_VALUE);
    }

    /**
     * Tính hạn mức từ dữ liệu đã đọc. Quyền lợi theo khách theo đêm ({@code PER_GUEST_NIGHT}) chỉ áp cho số khách mà
     * gói bao phủ (mô tả gói: 2 khách, 4 khách ở Presidential Royal Villa); các phạm vi khác nhân với toàn bộ khách.
     *
     * @param fixedIncluded {@code retreat_package.included_spa_sessions}, dùng khi gói không có dòng spa nào
     * @param rows          các dòng {@code package_spa_inclusion} của gói
     * @param guestCount    số khách của lần đặt phòng, tối thiểu 1
     * @param nights        số đêm lưu trú, tối thiểu 1
     * @param coveredGuests số khách tối đa được hưởng quyền lợi theo khách theo đêm, tối thiểu 1
     * @return hạn mức đã tính
     */
    // [GIẢI THÍCH] NÓI GỌN: đổi mô tả gói thành con số: mỗi dòng quyền lợi có phạm vi (theo khách theo đêm / theo khách cả kỳ / cố định),
    // nhân với số khách được hưởng và số đêm; nhóm "chọn 1 trong nhiều" chỉ tính dòng lớn nhất. Kết quả: tổng buổi của phòng
    // và hạn mức riêng của từng dịch vụ.
    static PackageCredits compute(int fixedIncluded, List<SpaInclusion> rows, int guestCount, int nights,
            int coveredGuests) {
        int guests = Math.max(1, guestCount);
        // [GIẢI THÍCH] Số khách được hưởng quyền lợi theo đêm: không vượt số khách gói bao (thường 2, Presidential Royal Villa 4).
        int nightlyGuests = Math.min(guests, Math.max(1, coveredGuests));
        int stayNights = Math.max(1, nights);
        if (rows.isEmpty()) {
            return new PackageCredits(fixedIncluded, List.of());
        }
        List<SpaInclusion> computed = new ArrayList<>();
        Map<String, Integer> groupQuota = new HashMap<>();
        int ungrouped = 0;
        // [GIẢI THÍCH] Duyệt từng dòng quyền lợi spa của gói, tính số buổi của dòng đó (quotaOf).
        // Các dòng cùng choiceGroup là "chọn 1 trong nhiều" -> chỉ cộng dòng lớn nhất của nhóm, không cộng dồn.
        for (SpaInclusion row : rows) {
            int quota = quotaOf(row, guests, nightlyGuests, stayNights);
            computed.add(row.withQuantity(quota));
            if (row.choiceGroup() == null || row.choiceGroup().isBlank()) {
                ungrouped += quota;
            } else {
                groupQuota.merge(row.choiceGroup(), quota, Math::max);
            }
        }
        int sum = ungrouped;
        for (int groupTotal : groupQuota.values()) {
            sum += groupTotal;
        }
        return new PackageCredits(sum, List.copyOf(computed));
    }

    private static int quotaOf(SpaInclusion row, int guests, int nightlyGuests, int nights) {
        // Gói chỉ hứa cho tối đa maxGuests khách (nếu có): số khách dư không được thêm buổi
        int rowCap = row.maxGuests() == null ? Integer.MAX_VALUE : Math.max(1, row.maxGuests());
        // [GIẢI THÍCH] Theo khách theo đêm: số lượng x số khách được hưởng x số đêm. Ví dụ FS-02: 1 x 2 khách x 15 đêm = 30 buổi.
        if (SpaInclusion.PER_GUEST_NIGHT.equals(row.scope())) {
            return row.quantity() * Math.min(nightlyGuests, rowCap) * nights;
        }
        // [GIẢI THÍCH] Theo khách cả kỳ: số lượng x số khách (không nhân số đêm). Còn lại: số lượng cố định cho cả phòng.
        if (SpaInclusion.PER_GUEST_STAY.equals(row.scope())) {
            return row.quantity() * Math.min(guests, rowCap);
        }
        return row.quantity();
    }

    /**
     * Tổng số buổi trong gói của cả phòng.
     *
     * @return tổng hạn mức
     */
    int total() {
        return total;
    }

    /**
     * Các dịch vụ trong gói, {@code quantity} là hạn mức của riêng dịch vụ đó.
     *
     * @return danh sách bất biến
     */
    List<SpaInclusion> inclusions() {
        return inclusions;
    }
}
