package com.grandhaven.dto.response;

import java.util.ArrayList;
import java.util.List;

/**
 * Danh sách booking thuộc khách đang đăng nhập, được nhóm theo trạng thái đang ở, sắp tới và đã qua.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC10 (Step 1)
 * BR: ADR-M2-005
 * @author Phan Hải Minh
 */
public class MyBookingsResponse {
    private List<MyBookingCardDto> active = new ArrayList<>();
    private List<MyBookingCardDto> upcoming = new ArrayList<>();
    private List<MyBookingCardDto> past = new ArrayList<>();
    private List<MyBookingCardDto> pending = new ArrayList<>();
    private List<MyBookingCardDto> cancelled = new ArrayList<>();

    public MyBookingsResponse() {}

    public MyBookingsResponse(List<MyBookingCardDto> active, List<MyBookingCardDto> upcoming, List<MyBookingCardDto> past) {
        this.active = active != null ? active : new ArrayList<>();
        this.upcoming = upcoming != null ? upcoming : new ArrayList<>();
        this.past = past != null ? past : new ArrayList<>();
    }

    public List<MyBookingCardDto> getActive() { return active; }
    public void setActive(List<MyBookingCardDto> active) { this.active = active; }

    public List<MyBookingCardDto> getUpcoming() { return upcoming; }
    public void setUpcoming(List<MyBookingCardDto> upcoming) { this.upcoming = upcoming; }

    public List<MyBookingCardDto> getPast() { return past; }
    public void setPast(List<MyBookingCardDto> past) { this.past = past; }

    /** Các booking đang chờ khách hoàn tất thanh toán. */
    public List<MyBookingCardDto> getPending() { return pending; }
    public void setPending(List<MyBookingCardDto> pending) { this.pending = pending; }
    public List<MyBookingCardDto> getCancelled() { return cancelled; }
    public void setCancelled(List<MyBookingCardDto> cancelled) { this.cancelled = cancelled; }

    /** Toàn bộ booking theo thứ tự hiển thị: đang lưu trú, chờ thanh toán, sắp tới, đã qua, đã hủy. */
    public List<MyBookingCardDto> getAll() {
        List<MyBookingCardDto> all = new ArrayList<>(active);
        all.addAll(pending);
        all.addAll(upcoming);
        all.addAll(past);
        all.addAll(cancelled);
        return all;
    }
}
