package com.grandhaven.service.impl;

import com.grandhaven.dao.AccountDao;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.CompanionHealthDao;
import com.grandhaven.dto.response.MyBookingsResponse;
import com.grandhaven.service.SpaSessionService;
import com.grandhaven.service.StayService;
import com.grandhaven.spa.support.BusinessException;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * No-booking companion picker regression tests.
 * Layer: Service test. Module: 1. UC: UC02. BR: BR-03.
 * @author TheGrandHaven Team
 */
class CompanionHealthEmptyStayTest {
    @Test void noCheckedInStayIsAnEmptyViewWithoutDatabaseWrites() throws Exception {
        var view = service(new BusinessException("M3-002")).view(7, 70, null, null);
        assertTrue(view.getStays().isEmpty());
        assertTrue(view.getRooms().isEmpty());
        assertNull(view.getStay());
    }
    @Test void unrelatedBusinessErrorsAreNotSilentlySwallowed() {
        BusinessException failure = new BusinessException("M3-999");
        assertSame(failure, assertThrows(BusinessException.class, () -> service(failure).view(7, 70, null, null)));
    }
    private CompanionHealthServiceImpl service(BusinessException failure) {
        StayService stays = (StayService) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{StayService.class}, (p,m,a) -> new MyBookingsResponse());
        SpaSessionService spa = (SpaSessionService) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{SpaSessionService.class}, (p,m,a) -> { throw failure; });
        return new CompanionHealthServiceImpl(stays, spa, unused(CompanionHealthDao.class),
                unused(AccountDao.class), unused(AuditLogDao.class), () -> { throw new AssertionError("No DB write expected"); });
    }
    private <T> T unused(Class<T> type) {
        return type.cast(Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{type},
                (p,m,a) -> {
                    if (m.getName().equals("summarizeByBooking")) {
                        assertTrue(((java.util.Collection<?>) a[0]).isEmpty());
                        return java.util.Map.of();
                    }
                    throw new AssertionError("Unexpected DAO call: " + m.getName());
                }));
    }
}
