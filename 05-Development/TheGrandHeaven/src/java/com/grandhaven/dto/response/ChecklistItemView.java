package com.grandhaven.dto.response;

/**
 * Required cleaning checklist row with saved state.
 * Layer: DTO
 * Module: 6
 * UC: UC27
 * BR: BR-11
 * @author Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 */
public final class ChecklistItemView {
    private final String code;
    private final String label;
    private final String labelEn;
    private final boolean checked;

    public ChecklistItemView(String code, String label) {
        this(code, label, label, false);
    }

    public ChecklistItemView(String code, String label, boolean checked) {
        this(code, label, label, checked);
    }

    public ChecklistItemView(String code, String label, String labelEn, boolean checked) {
        this.code = code;
        this.label = label;
        this.labelEn = (labelEn != null && !labelEn.isBlank()) ? labelEn : label;
        this.checked = checked;
    }

    public String getCode() { return code; }
    public String getLabel() { return label; }
    public String getLabelEn() { return labelEn != null ? labelEn : label; }
    public boolean isChecked() { return checked; }
    public boolean getChecked() { return checked; }
}
