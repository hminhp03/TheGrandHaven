package com.grandhaven.service.impl;

import com.grandhaven.dao.ConsentRecordDao;
import com.grandhaven.dao.impl.ConsentRecordDaoImpl;
import com.grandhaven.model.ConsentRecord;
import com.grandhaven.service.ConsentService;

import java.time.LocalDateTime;

/**
 * Cài đặt {@code ConsentService}.
 *
 * Layer: Service
 * Module: 1
 * UC: UC02
 * BR: BR-04
 * @author TheGrandHaven Team
 */
public class ConsentServiceImpl implements ConsentService {

    private final ConsentRecordDao consentRecordDao = new ConsentRecordDaoImpl();

    @Override
    public void recordConsent(int guestProfileId, String consentType, String ipAddress) throws Exception {
        ConsentRecord record = new ConsentRecord();
        record.setGuestProfileId(guestProfileId);
        record.setConsentType(consentType);
        record.setConsented(true);
        record.setConsentTimestamp(LocalDateTime.now());
        record.setIpAddress(ipAddress);
        
        consentRecordDao.insert(record);
    }

    @Override
    public boolean hasConsented(int guestProfileId, String consentType) throws Exception {
        return consentRecordDao.hasConsented(guestProfileId, consentType);
    }
}
