package com.grandhaven.constant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * ============================================================================
 * DANH MỤC TIÊU CHUẨN VỆ SINH BẮT BUỘC (DOMAIN CHECKLIST ENUM)
 * ============================================================================
 * Layer   : Constant / Domain Enum
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC27 (Dọn phòng theo Checklist tiêu chuẩn AHLA)
 * BR      : BR-11 (Nghiệm thu buồng phòng theo tiêu chuẩn AHLA quốc tế)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Định nghĩa danh mục các bước dọn phòng bắt buộc theo từng loại hình công việc (Checkout, Stayover, Touch-up).
 * - Ngăn chặn hành vi bỏ sót các bước nghiệp vụ quan trọng như khử khuẩn, thay ga trải giường, bổ sung tiện ích.
 * ============================================================================
 */
public enum CleaningChecklist {
    BED_LINEN("Thay ga, vỏ gối, chăn", "Change bed linens, pillowcases & duvet",
            CleaningTaskType.DEPARTURE_CLEAN, CleaningTaskType.STAYOVER_SERVICE, CleaningTaskType.POST_MAINTENANCE_CLEAN),
    BATHROOM_SANITIZED("Vệ sinh, khử khuẩn phòng tắm", "Sanitize & disinfect bathroom",
            CleaningTaskType.DEPARTURE_CLEAN, CleaningTaskType.STAYOVER_SERVICE, CleaningTaskType.POST_MAINTENANCE_CLEAN),
    FLOOR_DUST("Hút bụi, lau sàn, lau bề mặt", "Vacuum, mop floors & wipe surfaces",
            CleaningTaskType.values()),
    AMENITIES_RESTOCKED("Bổ sung đồ dùng phòng tắm, khăn", "Restock bathroom amenities & towels",
            CleaningTaskType.values()),
    MINIBAR_CHECKED("Kiểm tra minibar", "Inspect & audit minibar",
            CleaningTaskType.DEPARTURE_CLEAN, CleaningTaskType.STAYOVER_SERVICE),
    EQUIPMENT_CHECKED("Kiểm tra điện, nước, điều hoà", "Check lighting, water & AC",
            CleaningTaskType.DEPARTURE_CLEAN, CleaningTaskType.POST_MAINTENANCE_CLEAN, CleaningTaskType.SPA_ROOM_RESET),
    WASTE_REMOVED("Đổ rác, thay túi", "Empty trash bins & replace liners",
            CleaningTaskType.values()),
    TREATMENT_BED_SANITIZED("Khử khuẩn giường trị liệu, thay khăn trải", "Sanitize treatment bed & replace linens",
            CleaningTaskType.SPA_ROOM_RESET);

    private final String label;
    private final String labelEn;
    private final Set<CleaningTaskType> taskTypes;

    CleaningChecklist(String label, String labelEn, CleaningTaskType... taskTypes) {
        this.label = label;
        this.labelEn = labelEn;
        EnumSet<CleaningTaskType> types = EnumSet.noneOf(CleaningTaskType.class);
        Collections.addAll(types, taskTypes);
        this.taskTypes = Collections.unmodifiableSet(types);
    }

    public String getCode() {
        return name();
    }

    public String getLabel() {
        return label;
    }

    public String getLabelEn() {
        return labelEn;
    }

    public String getLabel(boolean isVi) {
        return isVi ? label : labelEn;
    }

    public static List<CleaningChecklist> itemsFor(CleaningTaskType type) {
        List<CleaningChecklist> result = new ArrayList<>();
        for (CleaningChecklist item : values()) {
            if (item.taskTypes.contains(type)) {
                result.add(item);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public static Set<String> missing(CleaningTaskType type, Set<String> checked) {
        Set<String> result = new LinkedHashSet<>();
        for (CleaningChecklist item : itemsFor(type)) {
            if (checked == null || !checked.contains(item.name())) {
                result.add(item.name());
            }
        }
        return Collections.unmodifiableSet(result);
    }

    public static boolean containsCode(String code) {
        if (code == null) {
            return false;
        }
        try {
            valueOf(code);
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
