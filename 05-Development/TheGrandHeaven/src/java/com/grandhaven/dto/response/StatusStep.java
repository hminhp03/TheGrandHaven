package com.grandhaven.dto.response;

/**
 * StatusStep — Một bước trong quy trình chế biến (Figma 38, "Preparation workflow").
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC18
 * <p>BR:      Không có
 * <p>Actor:   Chef
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class StatusStep {

    private final String label;
    private final boolean isDone;
    private final boolean isCurrent;

    public StatusStep(String label, boolean done, boolean current) {
        this.label = label;
        this.isDone = done;
        this.isCurrent = current;
    }

    public String getLabel() { return label; }
    public boolean isDone() { return isDone; }
    public boolean isCurrent() { return isCurrent; }
}
