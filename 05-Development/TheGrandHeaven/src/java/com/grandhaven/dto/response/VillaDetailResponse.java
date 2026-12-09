package com.grandhaven.dto.response;

import java.util.ArrayList;
import java.util.List;

/**
 * Chi tiết villa được chọn trên bảng: trạng thái hiện tại, khách đang ở và lịch sử booking (UC09, bước 2).
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC09 (EF09-1)
 * <p>BR: BR-03, BR-09
 *
 * @author Phan Hải Minh
 */
public class VillaDetailResponse {
    private VillaTileResponse tile;
    private VillaHistoryRowResponse currentStay;
    private List<VillaHistoryRowResponse> history = new ArrayList<>();
    private String notes;

    public VillaTileResponse getTile() { return tile; }
    public void setTile(VillaTileResponse tile) { this.tile = tile; }
    /** Suất lưu trú đang diễn ra; null nếu villa hiện không có khách. */
    public VillaHistoryRowResponse getCurrentStay() { return currentStay; }
    public void setCurrentStay(VillaHistoryRowResponse currentStay) { this.currentStay = currentStay; }
    public List<VillaHistoryRowResponse> getHistory() { return history; }
    public void setHistory(List<VillaHistoryRowResponse> history) { this.history = history; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
