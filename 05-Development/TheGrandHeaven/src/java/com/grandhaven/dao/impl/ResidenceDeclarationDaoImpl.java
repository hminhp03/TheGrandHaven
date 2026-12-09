package com.grandhaven.dao.impl;

import com.grandhaven.dao.BookingDao;
import com.grandhaven.dao.ResidenceDeclarationDao;
import com.grandhaven.dto.response.DeclarationRowResponse;
import com.grandhaven.model.ResidenceDeclaration;
import com.grandhaven.util.DbContext;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * ResidenceDeclarationDaoImpl — bảng [residence_declaration].
 *
 * <p>Layer: DAO · Module: 2 · UC: UC08 · BR: BR-03, BR-06, Data BR #5
 * <p>QUAN TRỌNG: id_number_encrypted phải đã mã hoá trước khi gọi insert.
 *
 * @version 1.0
 * @author Phan Hải Minh
 */
public class ResidenceDeclarationDaoImpl implements ResidenceDeclarationDao {

    @Override
    public int insert(Connection conn, ResidenceDeclaration d) throws SQLException {
        // Q-DECL-INS (DEP-M2-3: id_type column; person, document-country and visa columns)
        // room_booking_id là FK gắn người khai báo với chính kỳ ở; các trường giấy tờ nhạy cảm phải mã hóa từ Service.
        String sql = """
            INSERT INTO residence_declaration
                (room_booking_id, guest_name, id_number_encrypted, id_number_hash, id_type, nationality,
                 date_of_birth, gender, nationality_code, issuing_country_code, document_expiry_date,
                 visa_status, visa_number_encrypted, visa_expiry_date,
                 occupation, workplace, phone, ethnicity, residence_type, address_country_code,
                 address_province, address_ward, address_detail, stay_reason, temporary_residence_until)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // Thứ tự bind phải khớp danh sách cột INSERT; PreparedStatement giữ toàn bộ dữ liệu ngoài câu SQL.
            ps.setInt(1, d.getRoomBookingId());
            ps.setString(2, d.getGuestName());
            ps.setString(3, d.getIdNumberEncrypted()); // BR-06: đã mã hoá
            ps.setString(4, d.getIdNumberHash());
            ps.setString(5, d.getIdType());
            ps.setString(6, d.getNationality());
            setDate(ps, 7, d.getDateOfBirth());
            ps.setString(8, d.getGender());
            ps.setString(9, d.getNationalityCode());
            ps.setString(10, d.getIssuingCountryCode());
            setDate(ps, 11, d.getDocumentExpiryDate());
            ps.setString(12, d.getVisaStatus());
            ps.setString(13, d.getVisaNumberEncrypted()); // BR-06: đã mã hoá
            setDate(ps, 14, d.getVisaExpiryDate());
            ps.setString(15, d.getOccupation());
            ps.setString(16, d.getWorkplace());
            ps.setString(17, d.getPhone());
            ps.setString(18, d.getEthnicity());
            ps.setString(19, d.getResidenceType());
            ps.setString(20, d.getAddressCountryCode());
            ps.setString(21, d.getAddressProvince());
            ps.setString(22, d.getAddressWard());
            ps.setString(23, d.getAddressDetail());
            ps.setString(24, d.getStayReason());
            setDate(ps, 25, d.getTemporaryResidenceUntil());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    @Override
    public List<ResidenceDeclaration> findByRoomBooking(int roomBookingId) throws SQLException {
        // Q-DECL-LIST
        // Chỉ lấy khai báo của một suất ở để Service đối chiếu declared_count với booking.guest_count khi check-in.
        String sql = """
            SELECT declaration_id, room_booking_id, guest_name, id_number_encrypted,
                   id_type, nationality, declared_date, reported_to_authority,
                   date_of_birth, gender, nationality_code, issuing_country_code, document_expiry_date,
                   visa_status, visa_number_encrypted, visa_expiry_date,
                   occupation, workplace, phone, ethnicity, residence_type, address_country_code,
                   address_province, address_ward, address_detail, stay_reason, temporary_residence_until
            FROM residence_declaration
            WHERE room_booking_id = ?
            ORDER BY declared_date
            """;
        List<ResidenceDeclaration> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomBookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public int countByRoomBooking(Connection conn, int roomBookingId) throws SQLException {
        // Q-DECL-COUNT
        String sql = "SELECT COUNT(1) FROM residence_declaration WHERE room_booking_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomBookingId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public int deleteBeforeCheckIn(Connection conn, int declarationId,
                                   int roomBookingId) throws SQLException {
        // Q-DECL-DEL: chỉ xóa khi room_booking chưa Checked-In
        // Điều kiện JOIN chặn xóa sau khi kỳ lưu trú đã bắt đầu, dù caller có gửi declaration_id hợp lệ.
        String sql = """
            DELETE rd FROM residence_declaration rd
            JOIN room_booking rb ON rb.room_booking_id = rd.room_booking_id
            WHERE rd.declaration_id = ?
              AND rd.room_booking_id = ?
              AND rb.status <> 'Checked-In'
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, declarationId);
            ps.setInt(2, roomBookingId);
            return ps.executeUpdate();
        }
    }

    @Override
    public boolean existsInRoomBooking(Connection conn, int roomBookingId, String idNumberHash) throws SQLException {
        // Q-DECL-DUP-SAME
        String sql = "SELECT 1 FROM residence_declaration WHERE room_booking_id = ? AND id_number_hash = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomBookingId);
            ps.setString(2, idNumberHash);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public Integer findOverlappingBookingId(Connection conn, String idNumberHash, int excludeRoomBookingId,
                                            LocalDate checkIn, LocalDate checkOut) throws SQLException {
        // Q-DECL-DUP-OTHER: cùng một người không thể được khai báo ở hai suất lưu trú còn hiệu lực bị trùng ngày.
        // Nối declaration -> room_booking -> booking để so hash với khoảng ngày booking; hai biên ngày dùng khoảng [in, out).
        String sql = """
            SELECT TOP 1 b.booking_id
            FROM residence_declaration rd
            JOIN room_booking rb ON rb.room_booking_id = rd.room_booking_id
            JOIN booking b ON b.booking_id = rb.booking_id
            WHERE rd.id_number_hash = ?
              AND rd.room_booking_id <> ?
              AND b.booking_status IN ('Confirmed', 'Checked-In')
              AND b.check_in_date < ? AND b.check_out_date > ?
            ORDER BY b.check_in_date
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idNumberHash);
            ps.setInt(2, excludeRoomBookingId);
            ps.setDate(3, Date.valueOf(checkOut));
            ps.setDate(4, Date.valueOf(checkIn));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    @Override
    public List<ResidenceDeclaration> findWithoutFingerprint(Connection conn) throws SQLException {
        // Q-DECL-NOHASH
        String sql = "SELECT declaration_id, id_number_encrypted FROM residence_declaration WHERE id_number_hash IS NULL";
        List<ResidenceDeclaration> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ResidenceDeclaration d = new ResidenceDeclaration();
                d.setDeclarationId(rs.getInt("declaration_id"));
                d.setIdNumberEncrypted(rs.getString("id_number_encrypted"));
                list.add(d);
            }
        }
        return list;
    }

    @Override
    public int setFingerprint(Connection conn, int declarationId, String idNumberHash) throws SQLException {
        // Q-DECL-SETHASH
        String sql = "UPDATE residence_declaration SET id_number_hash = ? WHERE declaration_id = ? AND id_number_hash IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idNumberHash);
            ps.setInt(2, declarationId);
            try {
                return ps.executeUpdate();
            } catch (SQLException e) {
                if (e.getErrorCode() == 2601 || e.getErrorCode() == 2627) {
                    return 0; // duplicate inside one stay: keep the legacy row un-fingerprinted
                }
                throw e;
            }
        }
    }

    // ===== Tra cứu khai báo đã có — chỉ đọc =====
    // BR-03: chỉ đọc thông tin khai báo và lưu trú; không truy vấn hồ sơ sức khỏe hay chế độ ăn.
    // Mỗi khai báo thuộc một room_booking và một booking nên phép nối không làm nhân bản hàng kết quả.

    private static final String LOOKUP_SELECT = """
        -- Khóa nối: declaration.room_booking_id -> booking_id -> guest_profile/account; villa_category cho loại đã đặt.
        SELECT rd.declaration_id, rd.room_booking_id, rd.guest_name, rd.id_type, rd.id_number_encrypted,
               rd.nationality, rd.declared_date, rd.reported_to_authority,
               rd.date_of_birth, rd.gender, rd.nationality_code, rd.issuing_country_code,
               b.booking_id, b.booking_status, b.check_in_date, b.check_out_date, b.guest_count,
               rb.assigned_villa_number, vc.category_name, a.full_name AS booker_name, a.email AS booker_email
        FROM residence_declaration rd
        JOIN room_booking rb ON rb.room_booking_id = rd.room_booking_id
        JOIN booking b ON b.booking_id = rb.booking_id
        JOIN villa_category vc ON vc.villa_category_id = rb.villa_category_id
        JOIN guest_profile gp ON gp.guest_profile_id = b.guest_profile_id
        LEFT JOIN account a ON a.account_id = gp.account_id
        """;

    private static final String LOOKUP_ORDER = " ORDER BY rd.declared_date DESC, rd.declaration_id DESC ";

    @Override
    public DeclarationRowResponse findRowById(Connection conn, int declarationId) throws SQLException {
        // Q-DECL-ONE
        try (PreparedStatement ps = conn.prepareStatement(LOOKUP_SELECT + "WHERE rd.declaration_id = ?")) {
            ps.setInt(1, declarationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapLookupRow(rs) : null;
            }
        }
    }

    @Override
    public List<DeclarationRowResponse> findRowsSharingDocument(Connection conn, int declarationId, int limit)
            throws SQLException {
        // Q-DECL-SAMEDOC: tự nối theo fingerprint để phát hiện giấy tờ trùng ở các suất lưu trú khác.
        String sql = LOOKUP_SELECT + """
            JOIN residence_declaration me ON me.id_number_hash = rd.id_number_hash
                                         AND me.room_booking_id <> rd.room_booking_id
            WHERE me.declaration_id = ? AND me.id_number_hash IS NOT NULL
            """ + LOOKUP_ORDER + "OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY";
        return queryRows(conn, sql, ps -> {
            ps.setInt(1, declarationId);
            ps.setInt(2, limit);
        });
    }

    @Override
    public List<DeclarationRowResponse> findRowsByHash(Connection conn, String idNumberHash, String idType, int limit)
            throws SQLException {
        // Q-DECL-BYHASH
        String sql = LOOKUP_SELECT + "WHERE rd.id_number_hash = ? " + (idType == null ? "" : "AND rd.id_type = ? ")
                + LOOKUP_ORDER + "OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY";
        return queryRows(conn, sql, ps -> {
            int i = 1;
            ps.setString(i++, idNumberHash);
            if (idType != null) ps.setString(i++, idType);
            ps.setInt(i, limit);
        });
    }

    @Override
    public Set<Integer> findRoomBookingIdsByGuestName(String text) throws SQLException {
        // Q-DECL-BYNAME: escape ký tự LIKE rồi bind tham số; không ghép nội dung tìm kiếm vào câu SQL.
        String sql = "SELECT DISTINCT room_booking_id FROM residence_declaration WHERE guest_name LIKE ? ESCAPE '\\'";
        Set<Integer> ids = new HashSet<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
                    .replace("[", "\\[") + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getInt(1));
            }
        }
        return ids;
    }

    @FunctionalInterface
    private interface Binder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    private static List<DeclarationRowResponse> queryRows(Connection conn, String sql, Binder binder)
            throws SQLException {
        List<DeclarationRowResponse> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapLookupRow(rs));
            }
        }
        return list;
    }

    private static DeclarationRowResponse mapLookupRow(ResultSet rs) throws SQLException {
        DeclarationRowResponse r = new DeclarationRowResponse();
        r.setDeclarationId(rs.getInt("declaration_id"));
        r.setRoomBookingId(rs.getInt("room_booking_id"));
        r.setBookingId(rs.getInt("booking_id"));
        r.setBookingCode(BookingDao.codeFor(rs.getInt("booking_id")));
        r.setBookingStatus(rs.getString("booking_status"));
        r.setGuestName(rs.getString("guest_name"));
        r.setIdType(rs.getString("id_type"));
        r.setIdNumberEncrypted(rs.getString("id_number_encrypted"));
        r.setNationality(rs.getString("nationality"));
        Timestamp declared = rs.getTimestamp("declared_date");
        if (declared != null) r.setDeclaredAt(declared.toLocalDateTime());
        r.setReportedToAuthority(rs.getBoolean("reported_to_authority"));
        r.setBookerName(rs.getString("booker_name"));
        r.setBookerEmail(rs.getString("booker_email"));
        r.setCategoryName(rs.getString("category_name"));
        r.setVillaNumber(rs.getString("assigned_villa_number"));
        r.setCheckIn(rs.getDate("check_in_date").toLocalDate());
        r.setCheckOut(rs.getDate("check_out_date").toLocalDate());
        r.setGuestCount(rs.getInt("guest_count"));
        r.setDateOfBirth(getLocalDate(rs, "date_of_birth"));
        r.setGender(rs.getString("gender"));
        r.setNationalityCode(rs.getString("nationality_code"));
        r.setIssuingCountryCode(rs.getString("issuing_country_code"));
        return r;
    }

    private ResidenceDeclaration mapRow(ResultSet rs) throws SQLException {
        ResidenceDeclaration d = new ResidenceDeclaration();
        d.setDeclarationId(rs.getInt("declaration_id"));
        d.setRoomBookingId(rs.getInt("room_booking_id"));
        d.setGuestName(rs.getString("guest_name"));
        d.setIdNumberEncrypted(rs.getString("id_number_encrypted"));
        d.setIdType(rs.getString("id_type"));
        d.setNationality(rs.getString("nationality"));
        Timestamp dd = rs.getTimestamp("declared_date");
        if (dd != null) d.setDeclaredDate(dd.toLocalDateTime());
        d.setReportedToAuthority(rs.getBoolean("reported_to_authority"));
        d.setDateOfBirth(getLocalDate(rs, "date_of_birth"));
        d.setGender(rs.getString("gender"));
        d.setNationalityCode(rs.getString("nationality_code"));
        d.setIssuingCountryCode(rs.getString("issuing_country_code"));
        d.setDocumentExpiryDate(getLocalDate(rs, "document_expiry_date"));
        d.setVisaStatus(rs.getString("visa_status"));
        d.setVisaNumberEncrypted(rs.getString("visa_number_encrypted"));
        d.setVisaExpiryDate(getLocalDate(rs, "visa_expiry_date"));
        d.setOccupation(rs.getString("occupation"));
        d.setWorkplace(rs.getString("workplace"));
        d.setPhone(rs.getString("phone"));
        d.setEthnicity(rs.getString("ethnicity"));
        d.setResidenceType(rs.getString("residence_type"));
        d.setAddressCountryCode(rs.getString("address_country_code"));
        d.setAddressProvince(rs.getString("address_province"));
        d.setAddressWard(rs.getString("address_ward"));
        d.setAddressDetail(rs.getString("address_detail"));
        d.setStayReason(rs.getString("stay_reason"));
        d.setTemporaryResidenceUntil(getLocalDate(rs, "temporary_residence_until"));
        return d;
    }

    private static void setDate(PreparedStatement ps, int index, LocalDate value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(value));
        }
    }

    private static LocalDate getLocalDate(ResultSet rs, String column) throws SQLException {
        Date value = rs.getDate(column);
        return value == null ? null : value.toLocalDate();
    }
}
