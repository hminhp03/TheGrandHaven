package com.grandhaven.service.impl;

import com.grandhaven.constant.FrontDeskStatus;
import com.grandhaven.constant.HousekeepingStatus;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.BookingDao;
import com.grandhaven.dao.VillaDao;
import com.grandhaven.dao.impl.AuditLogDaoImpl;
import com.grandhaven.dao.impl.BookingDaoImpl;
import com.grandhaven.dao.impl.VillaDaoImpl;
import com.grandhaven.dto.request.VillaStatusChangeRequest;
import com.grandhaven.dto.response.BulkResultResponse;
import com.grandhaven.dto.response.VillaBoardResponse;
import com.grandhaven.dto.response.VillaDetailResponse;
import com.grandhaven.dto.response.VillaHistoryRowResponse;
import com.grandhaven.dto.response.VillaTileResponse;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.Villa;
import com.grandhaven.service.VillaLifecycleService;
import com.grandhaven.service.VillaStatusService;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.VillaStatusPolicy;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Triển khai VillaStatusService (UC09) theo bảng chuyển tiếp ADR-M2-006.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC09 (AF09-1, EF09-1)
 * <p>BR: BR-09, BR-11
 *
 * @author Phan Hải Minh
 */
public class VillaStatusServiceImpl implements VillaStatusService {

    private static final Logger LOGGER = Logger.getLogger(VillaStatusServiceImpl.class.getName());

    private final VillaDao villaDao = new VillaDaoImpl();
    private final VillaLifecycleService lifecycleService = new VillaLifecycleServiceImpl();
    private final BookingDao bookingDao = new BookingDaoImpl();
    private final AuditLogDao auditLogDao = new AuditLogDaoImpl();

    @Override
    public VillaBoardResponse getBoard(com.grandhaven.dto.request.VillaFilter filter) throws SQLException {
        lifecycleService.runIfDue(); // Cập nhật các cờ đến/đi trước khi dựng bảng trạng thái trong ngày.
        HousekeepingJobRuntime.ensureNightAuditRanToday();
        VillaBoardResponse board = villaDao.findBoard(filter);
        LocalDate today = LocalDate.now();
        try (Connection conn = DbContext.getConnection()) {
            for (VillaTileResponse tile : board.getTiles()) {
                describe(conn, tile);
            }
        }
        return board;
    }

    /** Bổ sung trạng thái có thể chuyển, lý do cần chú ý và khả năng giao villa cho từng ô trên bảng. */
    private void describe(Connection conn, VillaTileResponse tile) throws SQLException {
        HousekeepingStatus hk = HousekeepingStatus.fromDbValue(tile.getHousekeepingStatus());
        FrontDeskStatus fd = FrontDeskStatus.fromDbValue(tile.getFrontDeskStatus());
        // Lễ tân có thể chuyển qua lại trạng thái dọn phòng Clean/Dirty theo UC09.
        tile.getAllowedTargets().add("HOUSEKEEPING:" + (hk == HousekeepingStatus.CLEAN ? "Dirty" : "Clean"));
        boolean maintenance = fd == FrontDeskStatus.OUT_OF_ORDER || fd == FrontDeskStatus.OUT_OF_SERVICE;
        for (FrontDeskStatus target : frontDeskTargets(conn, tile.getVillaId(), fd, tile.getOccupantName() != null)) {
            tile.getAllowedTargets().add("FRONT_DESK:" + target.toDbValue());
        }
        // Chỉ villa Vacant + Clean và không có khách mới đủ điều kiện giao cho khách (BR-11).
        boolean eligible = VillaStatusPolicy.canCheckIn(fd, hk) && tile.getOccupantName() == null;
        tile.setAssignableToday(eligible);
        if (eligible) {
            tile.setEligibility("Assignable");
        } else if (maintenance) {
            tile.setEligibility("Same-day block");
        } else {
            tile.setEligibility("Not assignable");
        }
        if (tile.getIssue() == null || tile.getIssue().isBlank()) {
            if (maintenance) {
                tile.setIssue("Removed from inventory");
            } else if (fd == FrontDeskStatus.DEPARTURE) {
                tile.setIssue("Priority clean");
            } else if (fd == FrontDeskStatus.OCCUPIED) {
                tile.setIssue("Stayover");
            } else if (hk == HousekeepingStatus.DIRTY) {
                tile.setIssue("Cleaning required");
            } else {
                tile.setIssue(null);
            }
        }
    }

    @Override
    public VillaDetailResponse getVillaDetail(int villaId) throws SQLException {
        HousekeepingJobRuntime.ensureNightAuditRanToday();
        VillaTileResponse tile = villaDao.findTile(villaId);
        if (tile == null) {
            return null;
        }
        try (Connection conn = DbContext.getConnection()) {
            describe(conn, tile);
        }
        VillaDetailResponse detail = new VillaDetailResponse();
        detail.setTile(tile);
        Villa villa = villaDao.findById(villaId);
        detail.setNotes(villa == null ? null : villa.getNotes());
        List<VillaHistoryRowResponse> history = villaDao.findHistory(villaId, 8);
        for (VillaHistoryRowResponse row : history) {
            if ("Checked-In".equals(row.getStatus())) {
                detail.setCurrentStay(row);
            }
        }
        detail.setHistory(history);
        return detail;
    }

    /** Tính các trạng thái front desk lễ tân được phép chọn dựa trên tình trạng villa thực tế. */
    private Set<FrontDeskStatus> frontDeskTargets(Connection conn, int villaId, FrontDeskStatus from,
                                                  boolean guestInside) throws SQLException {
        boolean maintenance = from == FrontDeskStatus.OUT_OF_ORDER || from == FrontDeskStatus.OUT_OF_SERVICE;
        boolean open = maintenance && villaDao.hasOpenMaintenance(conn, villaId);
        boolean checkOutDue = false;
        if (guestInside) {
            LocalDate checkOut = villaDao.findCheckedInCheckOut(conn, villaId);
            checkOutDue = checkOut != null && !checkOut.isAfter(LocalDate.now());
        }
        return VillaStatusPolicy.receptionistTargets(from, guestInside, open, checkOutDue);
    }

    @Override
    // Đọc hiểu: Đổi trạng thái có đối chiếu giá trị cũ để phát hiện cập nhật đồng thời.
    public void changeStatus(int actorAccountId, VillaStatusChangeRequest request) throws SQLException {
        Villa villa = villaDao.findById(request.getVillaId());
        if (villa == null) {
            throw new BusinessException("M2-010", "Villa not found.", 404);
        }
        String axis = request.getAxis() == null ? "" : request.getAxis();
        int changed;
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if ("HOUSEKEEPING".equals(axis)) {
                    HousekeepingStatus from = HousekeepingStatus.fromDbValue(villa.getHousekeepingStatus());
                    HousekeepingStatus to = parseHousekeeping(request.getToDbValue());
                    if (!VillaStatusPolicy.canReceptionistChangeHousekeeping(from, to)) {
                        throw new BusinessException("M2-017", "Villa is already " + to.toDbValue() + ".", 409);
                    }
                    changed = villaDao.compareAndSetHousekeeping(conn, villa.getVillaId(),
                            from.toDbValue(), to.toDbValue());
                } else if ("FRONT_DESK".equals(axis)) {
                    changed = setFrontDesk(conn, villa, request.getToDbValue());
                } else {
                    throw new BusinessException("M2-001", "Unknown status axis.", 400);
                }
                if (changed == 0) {
                    throw new BusinessException("M2-017",
                            "The villa status changed in the meantime. Please refresh.", 409);
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
        audit(actorAccountId, "villa#" + villa.getVillaNumber(),
                axis + " -> " + request.getToDbValue());
    }

    @Override
    public BulkResultResponse bulkMarkClean(int actorAccountId, List<Integer> villaIds) throws SQLException {
        BulkResultResponse result = new BulkResultResponse();
        try (Connection conn = DbContext.getConnection()) {
            for (int villaId : villaIds) {
                int changed = villaDao.compareAndSetHousekeeping(conn, villaId,
                        HousekeepingStatus.DIRTY.toDbValue(), HousekeepingStatus.CLEAN.toDbValue());
                (changed > 0 ? result.getUpdated() : result.getFailed()).add(villaId);
            }
        }
        if (!result.getUpdated().isEmpty()) {
            audit(actorAccountId, "villa#bulk", "Marked clean: " + result.getUpdated());
        }
        return result;
    }

    @Override
    // Đọc hiểu: Đưa từng villa đủ điều kiện về Vacant và Clean, lưu riêng kết quả thành công và thất bại.
    public BulkResultResponse bulkMakeAvailable(int actorAccountId, List<Integer> villaIds) throws SQLException {
        // AF09-1: xử lý từng villa riêng để một villa lỗi không ngăn cập nhật các villa còn lại.
        BulkResultResponse result = new BulkResultResponse();
        for (int villaId : villaIds) {
            Villa villa = villaDao.findById(villaId);
            if (villa == null) {
                result.getFailed().add(villaId);
                result.getFailureReasons().put(villaId, "Villa not found.");
                continue;
            }
            try (Connection conn = DbContext.getConnection()) {
                conn.setAutoCommit(false);
                try {
                    FrontDeskStatus fd = FrontDeskStatus.fromDbValue(villa.getFrontDeskStatus());
                    if (fd != FrontDeskStatus.VACANT
                            && setFrontDesk(conn, villa, FrontDeskStatus.VACANT.toDbValue()) == 0) {
                        throw new BusinessException("M2-017", "The villa changed in the meantime.", 409);
                    }
                    if (HousekeepingStatus.fromDbValue(villa.getHousekeepingStatus()) == HousekeepingStatus.DIRTY
                            && villaDao.compareAndSetHousekeeping(conn, villaId,
                                    HousekeepingStatus.DIRTY.toDbValue(), HousekeepingStatus.CLEAN.toDbValue()) == 0) {
                        throw new BusinessException("M2-017", "The villa changed in the meantime.", 409);
                    }
                    conn.commit();
                    result.getUpdated().add(villaId);
                } catch (BusinessException e) {
                    conn.rollback();
                    result.getFailed().add(villaId);
                    result.getFailureReasons().put(villaId, villa.getVillaNumber() + ": " + e.getMessage());
                } catch (SQLException | RuntimeException e) {
                    conn.rollback();
                    throw e;
                }
            }
        }
        if (!result.getUpdated().isEmpty()) {
            audit(actorAccountId, "villa#bulk", "Made available: " + result.getUpdated());
        }
        return result;
    }

    /** UC09 bước 3: xác thực chuyển trạng thái theo hiện trạng villa rồi mới thực hiện cập nhật có điều kiện. */
    private int setFrontDesk(Connection conn, Villa villa, String toDbValue) throws SQLException {
        FrontDeskStatus to;
        try {
            to = FrontDeskStatus.fromDbValue(toDbValue);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("M2-001", "Unknown front-desk status.", 400);
        }
        if (to == null) {
            throw new BusinessException("M2-001", "Unknown front-desk status.", 400);
        }
        FrontDeskStatus from = FrontDeskStatus.fromDbValue(villa.getFrontDeskStatus());
        String guest = villaDao.findCheckedInGuestName(conn, villa.getVillaId());
        boolean guestInside = guest != null;
        if (from == to) {
            throw new BusinessException("M2-017", "Villa " + villa.getVillaNumber() + " is already "
                    + to.toDbValue() + ".", 409);
        }
        Set<FrontDeskStatus> allowed = frontDeskTargets(conn, villa.getVillaId(), from, guestInside);
        if (!allowed.contains(to)) {
            if (guestInside) {
                // EF09-1: chỉ luồng check-out của Module 5 mới giải phóng villa đang có khách.
                if (to == FrontDeskStatus.DEPARTURE) {
                    throw new BusinessException("M2-017", "The check-out date of guest " + guest
                            + " has not arrived yet.", 409);
                }
                throw new BusinessException("M2-017", "Guest " + guest
                        + " is still checked in to this villa.", 409);
            }
            if (villaDao.hasOpenMaintenance(conn, villa.getVillaId())) {
                // BR-09: villa bị khóa bảo trì cho tới khi báo cáo bảo trì được xử lý xong.
                throw new BusinessException("M2-017",
                        "Villa " + villa.getVillaNumber() + " still has an unresolved maintenance report.", 409);
            }
            throw new BusinessException("M2-017", "Villa " + villa.getVillaNumber() + " cannot be set to "
                    + to.toDbValue() + " from " + from.toDbValue() + ". Occupied and Expected Arrival come from "
                    + "check-in only.", 409);
        }
        return villaDao.compareAndSetFrontDesk(conn, villa.getVillaId(), from.toDbValue(), to.toDbValue());
    }

    private static HousekeepingStatus parseHousekeeping(String value) {
        try {
            return HousekeepingStatus.fromDbValue(value);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("M2-001", "Unknown housekeeping status.", 400);
        }
    }

    private void audit(int actorAccountId, String entity, String details) {
        try {
            AuditLog log = new AuditLog();
            log.setAccountId(actorAccountId);
            log.setAction("UPDATE");
            log.setEntityAffected(entity);
            log.setTimestamp(LocalDateTime.now());
            log.setDetails(details);
            auditLogDao.insert(log);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "UC09: could not write audit log", e);
        }
    }
}
