package com.grandhaven.dao;

import com.grandhaven.model.HealthProfile;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * DAO của hồ sơ sức khỏe nhập hộ cho khách đi cùng — những khách chỉ có tên trong bản khai lưu trú
 * ({@code residence_declaration}) nên không có {@code guest_profile_id}. Hồ sơ nằm cùng bảng {@code health_profile}
 * nhưng gắn bằng cột {@code declaration_id}; luồng hồ sơ của khách có tài khoản ({@link HealthProfileDao}) không đổi.
 *
 * <p>Layer: DAO
 * <p>Module: 1
 * <p>UC: UC02, UC05
 * <p>BR: BR-03, BR-04
 *
 * @author TheGrandHaven Team
 */
public interface CompanionHealthDao {

    record DataSummary(int rows, int guests) {
    }

    record DataHolder(int bookingId, int declarationId, String guestName, int rows) {
    }

    List<HealthProfile> findByDeclaration(int declarationId) throws SQLException;

    Map<Integer, Integer> countByDeclarations(Collection<Integer> declarationIds) throws SQLException;

    int deleteByDeclaration(Connection conn, int declarationId) throws SQLException;

    int deleteByDeclarationAndCategory(Connection conn, int declarationId, String dataCategory) throws SQLException;

    int deleteItem(Connection conn, int declarationId, int healthProfileId) throws SQLException;

    void insert(Connection conn, HealthProfile profile) throws SQLException;

    /** Ghi bằng chứng đồng ý / rút đồng ý do người đặt xác nhận hộ khách đi cùng (BR-04). */
    void insertConsent(Connection conn, int declarationId, int givenByAccountId, String consentType,
            boolean consented, LocalDateTime at, String ipAddress) throws SQLException;

    int updatePhysicalConsent(Connection conn, int declarationId, boolean consented, LocalDateTime at) throws SQLException;

    List<Integer> findDeclarationIdsByBooking(Connection conn, int bookingId) throws SQLException;

    int deleteByDeclarations(Connection conn, Collection<Integer> declarationIds) throws SQLException;

    Map<Integer, Integer> bookingIdsByRoom(Collection<Integer> roomBookingIds) throws SQLException;

    List<DataHolder> findDataHolders(Collection<Integer> bookingIds) throws SQLException;

    Map<Integer, DataSummary> summarizeByBooking(Collection<Integer> bookingIds) throws SQLException;
}
