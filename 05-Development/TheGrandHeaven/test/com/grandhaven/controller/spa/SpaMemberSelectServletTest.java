package com.grandhaven.controller.spa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.grandhaven.dto.response.SpaMemberChoice;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Chọn người dùng liệu trình ngay trên trang chọn giờ: tra người được chọn, mặc định là chính khách, lỗi M3-014. */
class SpaMemberSelectServletTest {

    @Test
    @DisplayName("Người dùng liệu trình khách chọn phải nằm trong danh sách của phòng; thiếu hoặc lạ → null (chọn lại)")
    void chosenMemberMustBeInRoom() {
        SpaMemberChoice me = new SpaMemberChoice(1002, "Mai", false, true, false, 0);
        SpaMemberChoice booker = new SpaMemberChoice(1001, "Peter", true, false, false, 1);
        List<SpaMemberChoice> members = List.of(me, booker);
        assertEquals(booker, ScheduleSpaSessionServlet.chosenMember(members, 1001));
        assertEquals(me, ScheduleSpaSessionServlet.chosenMember(members, 1002));
        assertNull(ScheduleSpaSessionServlet.chosenMember(members, null));
        assertNull(ScheduleSpaSessionServlet.chosenMember(members, 1005));
        assertNull(ScheduleSpaSessionServlet.chosenMember(List.of(), 1002));
    }

    @Test
    @DisplayName("Chưa chọn hoặc chọn người lạ → mặc định là chính khách đang đăng nhập; đã chọn hợp lệ thì giữ nguyên")
    void defaultsToSelf() {
        SpaMemberChoice me = new SpaMemberChoice(1002, "Mai", false, true, false, 0);
        SpaMemberChoice booker = new SpaMemberChoice(1001, "Peter", true, false, false, 1);
        SpaMemberChoice guest = new SpaMemberChoice(-501, "Caseoh Mr", false, false, true, 0);
        List<SpaMemberChoice> members = List.of(booker, guest, me);   // thứ tự bất kỳ: mặc định không phải phần tử đầu
        assertEquals(me, ScheduleSpaSessionServlet.resolveRecipient(members, null));
        assertEquals(me, ScheduleSpaSessionServlet.resolveRecipient(members, 1005));
        assertEquals(guest, ScheduleSpaSessionServlet.resolveRecipient(members, -501));
        assertEquals(booker, ScheduleSpaSessionServlet.resolveRecipient(members, 1001));
        assertNull(ScheduleSpaSessionServlet.chosenMember(members, -999));
    }

    @Test
    @DisplayName("M3-014 (người dùng liệu trình không thuộc phòng) có lời nhắn VI/EN và mã HTTP 409")
    void errorCodeKnown() {
        assertEquals(409, SpaMessages.httpStatus("M3-014"));
        assertFalse(SpaMessages.message("M3-014").startsWith("error."));
    }
}
