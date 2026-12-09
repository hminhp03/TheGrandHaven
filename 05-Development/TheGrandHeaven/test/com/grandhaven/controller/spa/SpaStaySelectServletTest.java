package com.grandhaven.controller.spa;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Màn chọn phòng: đích sau khi chọn chỉ nhận giá trị cố định (không open redirect) và có mã lỗi M3-019. */
class SpaStaySelectServletTest {

    @Test
    @DisplayName("Đích sau khi chọn phòng: danh sách cố định, mã dịch vụ là số; giá trị lạ về trang đặt lịch")
    void targetPathIsWhitelisted() {
        assertEquals("/spa/schedule", SpaStaySelectServlet.targetPath(null, null));
        assertEquals("/spa/schedule", SpaStaySelectServlet.targetPath("schedule", null));
        assertEquals("/spa-services", SpaStaySelectServlet.targetPath("services", null));
        assertEquals("/spa-services/detail?id=7", SpaStaySelectServlet.targetPath("detail", 7));
        assertEquals("/spa/schedule/start?spaServiceId=7", SpaStaySelectServlet.targetPath("start", 7));
        // thiếu mã dịch vụ / mã sai → về trang đặt lịch
        assertEquals("/spa/schedule", SpaStaySelectServlet.targetPath("detail", null));
        assertEquals("/spa/schedule", SpaStaySelectServlet.targetPath("start", -3));
        // URL ngoài / đường dẫn tuỳ ý không bao giờ được dùng làm đích
        assertEquals("/spa/schedule", SpaStaySelectServlet.targetPath("https://evil.example/", 1));
        assertEquals("/spa/schedule", SpaStaySelectServlet.targetPath("//evil.example", 1));
        assertEquals("/spa/schedule", SpaStaySelectServlet.targetPath("../../admin", 1));
    }

    @Test
    @DisplayName("Ký tự nối tham số stay: ? khi đường dẫn chưa có query, & khi đã có")
    void separator() {
        assertEquals("?", SpaStaySelectServlet.separator("/spa/schedule"));
        assertEquals("&", SpaStaySelectServlet.separator("/spa-services/detail?id=7"));
    }

    @Test
    @DisplayName("M3-019 có lời nhắn VI/EN riêng và mã HTTP 409")
    void errorCodeKnown() {
        assertEquals(409, SpaMessages.httpStatus("M3-019"));
        org.junit.jupiter.api.Assertions.assertEquals(false, SpaMessages.message("M3-019").startsWith("error."));
    }
}
