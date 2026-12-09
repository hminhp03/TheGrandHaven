package com.grandhaven.service;

import com.grandhaven.constant.RoleName;
import com.grandhaven.dto.request.HealthProfileRequest;
import com.grandhaven.dto.response.HealthProfileResponse;

import java.util.List;

/**
 * Dịch vụ quản lý hồ sơ sức khỏe (UC02).
 *
 * Layer: Service
 * Module: 1
 * UC: UC02
 * BR: BR-03, BR-04
 * @author TheGrandHaven Team
 */
public interface HealthProfileService {
    void saveProfile(HealthProfileRequest request) throws Exception;
    void saveProfile(HealthProfileRequest request, int operatorAccountId) throws Exception;
    void saveBatchProfiles(int guestProfileId, List<HealthProfileRequest> requests, boolean consentGiven, String ipAddress) throws Exception;
    void saveBatchProfiles(int guestProfileId, int operatorAccountId, List<HealthProfileRequest> requests, boolean consentGiven, String ipAddress) throws Exception;
    List<HealthProfileResponse> getProfileForRole(int guestProfileId, RoleName role) throws Exception;
    List<HealthProfileResponse> getProfileForRole(int guestProfileId, RoleName role, int operatorAccountId) throws Exception;
    void deleteProfileItem(int healthProfileId, int guestProfileId) throws Exception;
    boolean hasExplicitConsent(int guestProfileId) throws Exception;
}
