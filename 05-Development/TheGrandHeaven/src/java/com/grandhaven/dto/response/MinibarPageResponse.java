package com.grandhaven.dto.response;

import java.util.List;
import java.util.UUID;

/**
 * ============================================================================
 * DTO DỮ LIỆU TRANG GHI NHẬN TIÊU DÙNG MINIBAR (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC29 (Ghi nhận đồ Minibar)
 * BR      : BR-07, Data BR #14
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Cung cấp danh sách các phòng đang lưu trú và danh mục vật phẩm kèm giá chuẩn bị cho việc nhập liệu.
 * ============================================================================
 */
public final class MinibarPageResponse {
    private final VillaStayView stay;
    private final List<AncillaryItemView> minibarItems;
    private final List<AncillaryItemView> amenityItems;
    private final List<MinibarHistoryView> history;
    private final List<MinibarHistoryGroupView> groupedHistory;
    private final UUID submissionId;
    private final int maxQuantityPerLine;

    public MinibarPageResponse(VillaStayView stay, List<AncillaryItemView> minibarItems,
            List<AncillaryItemView> amenityItems, List<MinibarHistoryView> history,
            UUID submissionId, int maxQuantityPerLine) {
        this(stay, minibarItems, amenityItems, history, java.util.Collections.emptyList(), submissionId, maxQuantityPerLine);
    }

    public MinibarPageResponse(VillaStayView stay, List<AncillaryItemView> minibarItems,
            List<AncillaryItemView> amenityItems, List<MinibarHistoryView> history,
            List<MinibarHistoryGroupView> groupedHistory,
            UUID submissionId, int maxQuantityPerLine) {
        this.stay = stay;
        this.minibarItems = minibarItems;
        this.amenityItems = amenityItems;
        this.history = history;
        this.groupedHistory = groupedHistory == null ? java.util.Collections.emptyList() : java.util.Collections.unmodifiableList(groupedHistory);
        this.submissionId = submissionId;
        this.maxQuantityPerLine = maxQuantityPerLine;
    }

    public VillaStayView getStay() { return stay; }
    public List<AncillaryItemView> getMinibarItems() { return minibarItems; }
    public List<AncillaryItemView> getAmenityItems() { return amenityItems; }
    public List<MinibarHistoryView> getHistory() { return history; }
    public List<MinibarHistoryGroupView> getGroupedHistory() { return groupedHistory; }
    public UUID getSubmissionId() { return submissionId; }
    public int getMaxQuantityPerLine() { return maxQuantityPerLine; }
}
