package com.grandhaven.dto.response;

import java.util.ArrayList;
import java.util.List;

/**
 * Kết quả thao tác hàng loạt khi đổi trạng thái nhiều villa, ví dụ bulkMarkClean.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC09 (AF09-1)
 * BR: Không có
 * @author Phan Hải Minh
 */
public class BulkResultResponse {
    private List<Integer> updated = new ArrayList<>();
    private List<Integer> failed = new ArrayList<>();
    /** Lý do cập nhật thất bại cho từng villa, ánh xạ theo villa ID. */
    private java.util.Map<Integer, String> failureReasons = new java.util.LinkedHashMap<>();

    public BulkResultResponse() {}

    public BulkResultResponse(List<Integer> updated, List<Integer> failed) {
        this.updated = updated != null ? updated : new ArrayList<>();
        this.failed = failed != null ? failed : new ArrayList<>();
    }

    public List<Integer> getUpdated() { return updated; }
    public void setUpdated(List<Integer> updated) { this.updated = updated; }

    public List<Integer> getFailed() { return failed; }
    public void setFailed(List<Integer> failed) { this.failed = failed; }

    public java.util.Map<Integer, String> getFailureReasons() { return failureReasons; }
    public void setFailureReasons(java.util.Map<Integer, String> failureReasons) { this.failureReasons = failureReasons; }
}
