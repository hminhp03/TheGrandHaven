package com.grandhaven.dao;

import com.grandhaven.model.GuestProfile;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * DAO Interface cho bảng guest_profile.
 *
 * <p>Layer: DAO
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public interface GuestProfileDao {

    GuestProfile findByAccountId(int accountId) throws SQLException;

    GuestProfile findById(int guestProfileId) throws SQLException;

    int insert(GuestProfile profile) throws SQLException;

    boolean hasActiveBookings(int guestProfileId) throws SQLException;

    int findIdByAccountId(Connection conn, int accountId) throws SQLException;

    int insert(Connection conn, int accountId) throws SQLException;

    Integer findIdByAccountId(int accountId) throws SQLException;
}
