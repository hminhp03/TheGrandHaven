package com.grandhaven.dto.response;

import java.time.LocalTime;

/**
 * Một hoạt động hoặc mốc lưu trú được hiển thị trong lịch trình của khách.
 * 
 * Layer: DTO Response
 * Module: 2, 3, 4
 * UC: UC10 (Step 3)
 * BR: L19
 * @author Phan Hải Minh
 */
public class ItineraryItemDto {
    private LocalTime time;
    private String kind; // "CHECK_IN", "SPA", "MEAL", "CHECK_OUT"
    private String title;
    private String detail;
    private String code;                 // "ARRIVAL" / "CHECK_OUT" for the stay moments, so the page can translate them
    private SpaSessionResponse spaSession; // set for "SPA" items: full session (therapist, room, who, change / cancel rights)

    public ItineraryItemDto() {}

    public ItineraryItemDto(LocalTime time, String kind, String title, String detail) {
        this.time = time;
        this.kind = kind;
        this.title = title;
        this.detail = detail;
    }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }

    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public SpaSessionResponse getSpaSession() { return spaSession; }
    public void setSpaSession(SpaSessionResponse spaSession) { this.spaSession = spaSession; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
}
