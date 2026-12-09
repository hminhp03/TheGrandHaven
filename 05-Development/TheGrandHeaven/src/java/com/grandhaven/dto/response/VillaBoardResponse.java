package com.grandhaven.dto.response;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dữ liệu hiển thị dạng lưới cho toàn bộ villa vật lý, nhóm theo trạng thái lễ tân.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC09 (Steps 1-2)
 * BR: ADR-M2-006
 * @author Phan Hải Minh
 */
public class VillaBoardResponse {
    private List<VillaTileResponse> tiles = new ArrayList<>();
    private Map<String, Integer> countsByFrontDesk = new HashMap<>();

    public VillaBoardResponse() {}

    public VillaBoardResponse(List<VillaTileResponse> tiles, Map<String, Integer> countsByFrontDesk) {
        this.tiles = tiles != null ? tiles : new ArrayList<>();
        this.countsByFrontDesk = countsByFrontDesk != null ? countsByFrontDesk : new HashMap<>();
    }

    public List<VillaTileResponse> getTiles() { return tiles; }
    public void setTiles(List<VillaTileResponse> tiles) { this.tiles = tiles; }

    public Map<String, Integer> getCountsByFrontDesk() { return countsByFrontDesk; }
    public void setCountsByFrontDesk(Map<String, Integer> countsByFrontDesk) { this.countsByFrontDesk = countsByFrontDesk; }
}
