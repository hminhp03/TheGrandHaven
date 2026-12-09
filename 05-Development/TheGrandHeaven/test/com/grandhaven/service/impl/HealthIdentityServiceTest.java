package com.grandhaven.service.impl;
import com.grandhaven.dto.response.MyBookingCardDto;
import com.grandhaven.dto.response.MyBookingsResponse;
import com.grandhaven.service.StayService;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Booking identity regression tests before check-in and ownership boundaries.
 * Layer: Service test. Module: 1. UC: UC02, UC10. BR: BR-03.
 * @author TheGrandHaven Team
 */
class HealthIdentityServiceTest {
    @Test void upcomingConfirmedBookingProvidesIdentityBeforeCheckIn() throws Exception {
        MyBookingsResponse r = new MyBookingsResponse();
        MyBookingCardDto b = card(1, "Confirmed", "2027-01-05");
        b.setBookingCode("BK-TEST"); b.setCategoryName("Ocean Villa"); r.getUpcoming().add(b);
        assertSame(b, service(r).findStay(42, null));
    }
    @Test void nearestUpcomingIsSelectedRegardlessOfListOrder() throws Exception {
        MyBookingsResponse r = new MyBookingsResponse();
        r.getUpcoming().add(card(2, "Confirmed", "2027-02-05"));
        r.getUpcoming().add(card(1, "Confirmed", "2027-01-05"));
        assertEquals(1, service(r).findStay(42, null).getBookingId());
    }
    @Test void activeStayHasPriorityOverUpcoming() throws Exception {
        MyBookingsResponse r = new MyBookingsResponse();
        r.getActive().add(card(2, "Checked-In", "2026-11-03"));
        r.getUpcoming().add(card(1, "Confirmed", "2027-01-05"));
        assertEquals(2, service(r).findStay(42, null).getBookingId());
    }
    @Test void explicitOtherPersonsOrCancelledBookingCannotLeakIdentity() throws Exception {
        MyBookingsResponse r = new MyBookingsResponse();
        r.getUpcoming().add(card(1, "Confirmed", "2027-01-05"));
        r.getCancelled().add(card(2, "Cancelled", "2027-01-05"));
        assertNull(service(r).findStay(42, 999));
        assertNull(service(r).findStay(42, 2));
        assertEquals(1, service(r).findStay(42, 1).getBookingId());
    }
    private HealthIdentityServiceImpl service(MyBookingsResponse result) {
        StayService stays = (StayService) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{StayService.class}, (p,m,a) -> { assertEquals(42, a[0]); return result; });
        return new HealthIdentityServiceImpl(stays);
    }
    private MyBookingCardDto card(int id, String status, String date) {
        MyBookingCardDto b = new MyBookingCardDto(); b.setBookingId(id); b.setStatus(status);
        b.setCheckIn(LocalDate.parse(date)); return b;
    }
}
