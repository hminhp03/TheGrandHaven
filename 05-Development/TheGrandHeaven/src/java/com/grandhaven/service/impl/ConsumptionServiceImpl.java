// Khai báo package: lớp nằm ở tầng service/impl của Module 6.
package com.grandhaven.service.impl;

// Các import từ constant: nhóm món minibar, loại quần áo, loại dịch vụ giặt, trạng thái phiếu giặt, thời gian xử lý giặt, trạng thái đặt phòng.
import com.grandhaven.constant.AncillaryCategory;
import com.grandhaven.constant.GarmentCategory;
import com.grandhaven.constant.LaundryServiceType;
import com.grandhaven.constant.LaundryStatus;
import com.grandhaven.constant.LaundryTurnaround;
import com.grandhaven.constant.RoomBookingStatus;
// Các import dao (interface): truy cập database cho món minibar, nhật ký, dòng hóa đơn (folio), bảng giá giặt, phiếu giặt, tiêu thụ minibar, lượt lưu trú.
import com.grandhaven.dao.AncillaryItemDao;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.FolioLineItemDao;
import com.grandhaven.dao.HousekeepingSchemaDao;
import com.grandhaven.dao.LaundryPricingDao;
import com.grandhaven.dao.LaundryRequestDao;
import com.grandhaven.dao.MinibarConsumptionDao;
import com.grandhaven.dao.RoomStayDao;
// Các import dao/impl: các lớp hiện thực cụ thể, dùng ở constructor mặc định bên dưới.
import com.grandhaven.dao.impl.AncillaryItemDaoImpl;
import com.grandhaven.dao.impl.AuditLogDaoImpl;
import com.grandhaven.dao.impl.FolioLineItemDaoImpl;
import com.grandhaven.dao.impl.HousekeepingSchemaDaoImpl;
import com.grandhaven.dao.impl.LaundryPricingDaoImpl;
import com.grandhaven.dao.impl.LaundryRequestDaoImpl;
import com.grandhaven.dao.impl.MinibarConsumptionDaoImpl;
import com.grandhaven.dao.impl.RoomStayDaoImpl;
// HousekeepingActor: người đang thao tác (mã tài khoản + vai trò).
import com.grandhaven.dto.HousekeepingActor;
// Các import dto/request: dữ liệu form gửi lên (phiếu giặt, bộ lọc phiếu giặt, phiếu minibar).
import com.grandhaven.dto.request.LaundryRecordRequest;
import com.grandhaven.dto.request.LaundryTicketFilter;
import com.grandhaven.dto.request.MinibarRecordRequest;
// Các import dto/response: dữ liệu trả về cho giao diện (món, dòng quần áo, trang giặt, phiếu giặt, lịch sử và trang minibar, dòng đã ghi, lượt lưu trú).
import com.grandhaven.dto.response.AncillaryItemView;
import com.grandhaven.dto.response.GarmentLine;
import com.grandhaven.dto.response.LaundryPageResponse;
import com.grandhaven.dto.response.LaundryTicketResponse;
import com.grandhaven.dto.response.MinibarHistoryGroupView;
import com.grandhaven.dto.response.MinibarHistoryItemView;
import com.grandhaven.dto.response.MinibarHistoryView;
import com.grandhaven.dto.response.MinibarPageResponse;
import com.grandhaven.dto.response.MinibarRecordResponse;
import com.grandhaven.dto.response.RecordedLineView;
import com.grandhaven.dto.response.VillaStayView;
// BusinessException: lỗi nghiệp vụ có mã M6-xxx, thông báo và mã HTTP.
import com.grandhaven.exception.BusinessException;
// Các import model: các đối tượng ánh xạ bảng database (món, nhật ký, dòng hóa đơn, phiếu giặt, dòng đồ giặt, tiêu thụ minibar, lượt lưu trú).
import com.grandhaven.model.AncillaryItem;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.FolioLineItem;
import com.grandhaven.model.LaundryRequest;
import com.grandhaven.model.LaundryRequestItem;
import com.grandhaven.model.MinibarConsumption;
import com.grandhaven.model.VillaStay;
// ConsumptionService: interface mà lớp này hiện thực. HousekeepingCapabilities/Policy: khả năng database và tham số vận hành.
import com.grandhaven.service.ConsumptionService;
import com.grandhaven.util.HousekeepingCapabilities;
import com.grandhaven.util.HousekeepingPolicy;
// BigDecimal: kiểu số thập phân chính xác, dùng cho tiền (không dùng double để tránh sai số).
import java.math.BigDecimal;
// Các import JDBC, java.time, java.util: kết nối database, lỗi SQL, đồng hồ, ngày giờ, danh sách, bản đồ, tập hợp, UUID.
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * ============================================================================
 * DỊCH VỤ THỰC THI GIAO DỊCH TIÊU THỤ MINIBAR VÀ DỊCH VỤ GIẶT LÀ (SERVICE LAYER)
 * ============================================================================
 * Layer   : Service Implementation
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Kiểm kê đồ uống minibar và tiện ích tiêu hao tại phòng),
 *           UC30 (Tiếp nhận và giao trả dịch vụ giặt ủi đồ cho khách)
 * BR      : BR-02 (Biểu giá niêm yết DB), BR-03 (Phân quyền Housekeeper),
 *           BR-07 (Tự động đồng bộ chi phí tiêu thụ sang Folio của khách tại Module 5),
 *           BR-10 (Chống sửa giá - nhân viên chỉ nhập số lượng tiêu thụ)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Bảo đảm nguyên tắc quản lý tài chính chuẩn quốc tế trong khách sạn:
 *   1. Nguyên tắc "Số lượng thuần" (Quantity-only): Nhân viên không được phép nhập giá tiền;
 *      giá tiền được lấy trực tiếp từ bảng ancillary_item / laundry_pricing trong DB.
 *   2. Nguyên tắc đồng bộ Folio tức thời (Instant Folio Posting): Ngay khi nhân viên bấm lưu,
 *      hệ thống lập tức mở JDBC Transaction để ghi dòng nợ sang Folio (Module 5), loại bỏ
 *      hoàn toàn nguy cơ khách check-out mà chưa thanh toán tiền minibar hoặc giặt là.
 *   3. Tính toán tiền tệ chính xác bằng BigDecimal chống sai số dấu phẩy động.
 *   4. Chống trùng lặp (Idempotency Pattern) với UUID submissionId gửi từ Client.
 * ============================================================================
 */
// Lớp hiện thực ConsumptionService: nghiệp vụ ghi nhận minibar/tiện ích và giặt là, kèm đẩy tiền sang hóa đơn (folio).
public class ConsumptionServiceImpl implements ConsumptionService {
    // stayDao: truy cập lượt lưu trú (villa nào đang có khách ở, folio nào).
    private final RoomStayDao stayDao;
    // ancillaryDao: danh mục món minibar/tiện ích kèm đơn giá.
    private final AncillaryItemDao ancillaryDao;
    // minibarDao: bảng ghi nhận tiêu thụ minibar.
    private final MinibarConsumptionDao minibarDao;
    // laundryDao: bảng phiếu giặt.
    private final LaundryRequestDao laundryDao;
    // schemaDao: kiểm tra database có bật tính năng minibar/giặt chưa.
    private final HousekeepingSchemaDao schemaDao;
    // auditDao: ghi nhật ký thao tác.
    private final AuditLogDao auditDao;
    // folioLineItemDao: ghi dòng chi phí vào hóa đơn (folio) của khách.
    private final FolioLineItemDao folioLineItemDao;
    // laundryPricingDao: tra bảng giá giặt.
    private final LaundryPricingDao laundryPricingDao;
    // tx: bộ chạy giao dịch (commit nếu thành công, rollback nếu lỗi).
    private final HousekeepingTx tx;
    // policy: tham số vận hành (múi giờ, số lượng tối đa...).
    private final HousekeepingPolicy policy;
    // clock: đồng hồ, tiêm từ ngoài để dễ kiểm thử.
    private final Clock clock;

    // Constructor mặc định: tự tạo các thành phần thật (dùng khi chạy ứng dụng)...
    public ConsumptionServiceImpl() {
        // ...rồi gọi constructor đầy đủ bên dưới.
        this(new RoomStayDaoImpl(), new AncillaryItemDaoImpl(), new MinibarConsumptionDaoImpl(),
                new LaundryRequestDaoImpl(), new HousekeepingSchemaDaoImpl(),
                new AuditLogDaoImpl(), new FolioLineItemDaoImpl(), new LaundryPricingDaoImpl(),
                new HousekeepingTx(), HousekeepingPolicy.defaults(),
                Clock.systemDefaultZone());
    }

    // Constructor đầy đủ: nhận mọi thành phần từ ngoài vào (tiêm phụ thuộc), giúp kiểm thử dễ vì có thể truyền đối tượng giả.
    public ConsumptionServiceImpl(RoomStayDao stayDao, AncillaryItemDao ancillaryDao,
            MinibarConsumptionDao minibarDao, LaundryRequestDao laundryDao,
            HousekeepingSchemaDao schemaDao, AuditLogDao auditDao,
            FolioLineItemDao folioLineItemDao, LaundryPricingDao laundryPricingDao,
            HousekeepingTx tx, HousekeepingPolicy policy, Clock clock) {
        // Gán từng tham số vào trường tương ứng.
        this.stayDao = stayDao;
        this.ancillaryDao = ancillaryDao;
        this.minibarDao = minibarDao;
        this.laundryDao = laundryDao;
        this.schemaDao = schemaDao;
        this.auditDao = auditDao;
        this.folioLineItemDao = folioLineItemDao;
        this.laundryPricingDao = laundryPricingDao;
        this.tx = tx;
        this.policy = policy;
        this.clock = clock;
    }

    // Hàm ghi đè interface: getOpenActiveStays: lấy danh sách villa đang có khách ở và folio còn mở.
    @Override
    // Trả về danh sách lượt lưu trú để chọn villa khi ghi minibar/giặt.
    public List<VillaStayView> getOpenActiveStays(HousekeepingActor actor) {
        // Phải có quyền ghi.
        requireWriter(actor);
        // Phải bật tính năng minibar/giặt trong database.
        requireAncillarySchema();
        // Bọc try vì có truy vấn database.
        try {
            // Danh sách kết quả hiển thị.
            List<VillaStayView> views = new ArrayList<>();
            // Duyệt từng lượt lưu trú đang mở...
            for (VillaStay stay : stayDao.findOpenActiveStays()) {
                // ...đổi sang dạng hiển thị và thêm vào danh sách.
                views.add(toStayView(stay));
            }
            // Trả về danh sách không cho sửa đổi.
            return Collections.unmodifiableList(views);
        // Lỗi SQL...
        } catch (SQLException exception) {
            // ...đổi thành lỗi nghiệp vụ phù hợp (mapSqlException).
            throw HousekeepingTx.mapSqlException(exception);
        }
    }

    // Hàm ghi đè interface: getRecentMinibarHistory: lịch sử minibar gần đây (tối đa limit dòng).
    @Override
    public List<MinibarHistoryView> getRecentMinibarHistory(HousekeepingActor actor, int limit) {
        // Phải có quyền ghi.
        requireWriter(actor);
        // Phải bật tính năng minibar/giặt.
        requireAncillarySchema();
        // Bọc try vì có truy vấn database.
        try {
            // Truy vấn và trả về các dòng tiêu thụ gần đây.
            return minibarDao.findRecentConsumptions(limit);
        // Lỗi SQL...
        } catch (SQLException exception) {
            // ...đổi thành lỗi nghiệp vụ.
            throw HousekeepingTx.mapSqlException(exception);
        }
    }

    // Hàm tên khác gọi lại getRecentMinibarHistory (giữ tương thích với chỗ gọi cũ).
    public List<MinibarHistoryView> getRecentConsumptions(HousekeepingActor actor, int limit) {
        // Chuyển thẳng sang hàm chính.
        return getRecentMinibarHistory(actor, limit);
    }

    // Hàm ghi đè interface: getMinibarPage: dựng dữ liệu cho trang ghi minibar của một villa.
    @Override
    public MinibarPageResponse getMinibarPage(HousekeepingActor actor, int villaId) {
        // Phải có quyền ghi.
        requireWriter(actor);
        // Mã villa phải hợp lệ (> 0).
        requireVillaId(villaId);
        // Phải bật tính năng minibar/giặt.
        requireAncillarySchema();
        // Tìm lượt lưu trú đang hoạt động của villa (không có khách thì báo lỗi).
        VillaStay stay = findActiveStay(villaId);
        // Folio phải đang mở (chưa đóng).
        requireOpenFolio(stay);
        // Bọc try vì có truy vấn database.
        try {
            // Danh sách món minibar.
            List<AncillaryItemView> minibarItems = new ArrayList<>();
            // Danh sách món tiện ích (amenity).
            List<AncillaryItemView> amenityItems = new ArrayList<>();
            // Duyệt từng món đang bán...
            for (AncillaryItem item : ancillaryDao.findActive()) {
                // ...đổi sang dạng hiển thị.
                AncillaryItemView view = toItemView(item);
                // Nếu món thuộc nhóm MINIBAR...
                if (AncillaryCategory.fromDbValue(item.getItemCategory()) == AncillaryCategory.MINIBAR) {
                    // ...thêm vào danh sách minibar.
                    minibarItems.add(view);
                // Ngược lại...
                } else {
                    // ...thêm vào danh sách tiện ích.
                    amenityItems.add(view);
                }
            }
            // Lịch sử dạng từng dòng.
            List<MinibarHistoryView> history = new ArrayList<>();
            // Bản đồ gom các dòng cùng một lần ghi (cùng submissionId): mã lần ghi -> các dòng.
            Map<UUID, List<MinibarConsumption>> groups = new LinkedHashMap<>();
            // Duyệt từng dòng tiêu thụ đã ghi của lượt lưu trú này...
            for (MinibarConsumption consumption
                    : minibarDao.findByRoomBookingId(stay.getRoomBookingId())) {
                // ...thêm một dòng lịch sử: tên món, nhóm, số lượng, giờ ghi, trạng thái tính tiền, số villa, mã lần ghi.
                history.add(new MinibarHistoryView(consumption.getItemName(),
                        consumption.getItemCategory().toDbValue(), consumption.getQuantity(),
                        consumption.getRecordedAt(), consumption.getBillingStatus(),
                        stay.getVillaNumber(), consumption.getSubmissionId()));
                // Lấy mã lần ghi của dòng.
                UUID subId = consumption.getSubmissionId();
                // Nếu có mã lần ghi...
                if (subId != null) {
                    // ...đưa dòng vào nhóm của lần ghi đó (tạo nhóm mới nếu chưa có).
                    groups.computeIfAbsent(subId, k -> new ArrayList<>()).add(consumption);
                }
            }

            // Lịch sử đã gom nhóm theo từng lần ghi.
            List<MinibarHistoryGroupView> groupedHistory = new ArrayList<>();
            // Duyệt từng nhóm (một lần ghi)...
            for (Map.Entry<UUID, List<MinibarConsumption>> entry : groups.entrySet()) {
                // Mã lần ghi của nhóm.
                UUID subId = entry.getKey();
                // Các dòng trong nhóm.
                List<MinibarConsumption> rows = entry.getValue();
                // Nhóm rỗng...
                if (rows.isEmpty()) {
                    // ...bỏ qua.
                    continue;
                }
                // Mã hiển thị dạng MB- cộng 8 ký tự đầu của UUID viết hoa.
                String recordCode = "MB-" + subId.toString().substring(0, 8).toUpperCase();
                // Thời điểm ghi lấy theo dòng đầu của nhóm.
                LocalDateTime recAt = rows.get(0).getRecordedAt();
                // Trạng thái tính tiền lấy theo dòng đầu của nhóm.
                String billStatus = rows.get(0).getBillingStatus();
                // Tổng số lượng của nhóm, bắt đầu từ 0.
                int totalQty = 0;
                // Cờ: nhóm có món minibar không.
                boolean hasMinibar = false;
                // Cờ: nhóm có món tiện ích không.
                boolean hasAmenity = false;
                // Danh sách món trong nhóm.
                List<MinibarHistoryItemView> items = new ArrayList<>();
                // Duyệt từng dòng trong nhóm:
                for (MinibarConsumption r : rows) {
                    // cộng dồn số lượng,
                    totalQty += r.getQuantity();
                    // nếu là món minibar...
                    if (r.getItemCategory() == AncillaryCategory.MINIBAR) {
                        // ...bật cờ minibar,
                        hasMinibar = true;
                    // ngược lại...
                    } else {
                        // ...bật cờ tiện ích.
                        hasAmenity = true;
                    }
                    // Thêm món vào danh sách hiển thị của nhóm.
                    items.add(new MinibarHistoryItemView(r.getItemCode(), r.getItemName(),
                            r.getItemCategory().toDbValue(), r.getQuantity()));
                }
                // Tên loại hiển thị: có cả hai thì "Minibar & Tiện ích", chỉ minibar thì "Minibar", ngược lại "Tiện ích".
                String catSummary = (hasMinibar && hasAmenity) ? "Minibar & Tiện ích"
                        : hasMinibar ? "Minibar" : "Tiện ích";
                // Thêm nhóm vào lịch sử gom nhóm.
                groupedHistory.add(new MinibarHistoryGroupView(recordCode, subId, recAt,
                        stay.getVillaNumber(), billStatus, catSummary, totalQty, items));
            }

            // Trả về dữ liệu của trang minibar: lượt lưu trú, danh sách món minibar, tiện ích, lịch sử, lịch sử gom nhóm,
            return new MinibarPageResponse(toStayView(stay),
                    Collections.unmodifiableList(minibarItems),
                    Collections.unmodifiableList(amenityItems),
                    Collections.unmodifiableList(history),
                    Collections.unmodifiableList(groupedHistory),
                    // mã lần ghi mới (UUID ngẫu nhiên, chống gửi trùng khi bấm lưu hai lần),
                    UUID.randomUUID(),
                    // và số lượng tối đa mỗi dòng.
                    policy.maxQuantityPerLine());
        // Lỗi SQL...
        } catch (SQLException exception) {
            // ...đổi thành lỗi nghiệp vụ.
            throw HousekeepingTx.mapSqlException(exception);
        }
    }

    // Hàm ghi đè interface.
    @Override
    // BR-07, BR-10: Tự động tính tiền minibar theo đơn giá resort và lập tức sinh dòng Folio_Line_Item
    // recordMinibar: ghi nhận minibar: kiểm tra, tính tiền theo giá trong database, đẩy sang folio và lưu, tất cả trong một giao dịch.
    public MinibarRecordResponse recordMinibar(
            HousekeepingActor actor, MinibarRecordRequest request) {
        // Kiểm tra phân quyền ghi dữ liệu của nhân viên buồng phòng
        // Phải có quyền ghi.
        requireWriter(actor);
        // Kiểm tra tính hợp lệ của danh sách các dòng kiểm kê (số lượng > 0, mã hàng tồn tại)
        // Kiểm tra form: có mã lần ghi và mã villa hợp lệ.
        validateMinibarRequest(request);
        // Kiểm tra tương thích schema cơ sở dữ liệu
        // Phải bật tính năng minibar/giặt.
        requireAncillarySchema();
        // Thời điểm hiện tại theo múi giờ resort.
        LocalDateTime now = LocalDateTime.now(clock.withZone(policy.zone()));

        // Mở Database Transaction để bảo đảm tính toàn vẹn tài chính ACID:
        // Lưu bảng minibar_consumption và Tạo dòng giao dịch trong Folio khách phải CÙNG THÀNH CÔNG hoặc CÙNG ROLLBACK
        // Chạy toàn bộ phần dưới trong MỘT giao dịch: lỗi thì hủy hết, không để có phiếu mà thiếu dòng hóa đơn hoặc ngược lại.
        return tx.inTransaction(connection -> {
            // ----------------------------------------------------------------
            // BƯỚC 1: KIỂM TRA CHỐNG TRÙNG LẶP (Idempotency Pattern)
            // Nếu do giật lag mạng mà Client gửi 2 lần cùng một submissionId (UUID),
            // hệ thống chỉ trả về kết quả cũ, KHÔNG trừ tiền hay đẩy 2 lần vào Folio của khách!
            // ----------------------------------------------------------------
            // Tìm các dòng đã lưu trước đó với cùng mã lần ghi (phát hiện gửi trùng).
            List<MinibarConsumption> previous =
                    minibarDao.findBySubmission(connection, request.getSubmissionId());
            // Nếu đã có thì đây là gửi lại cùng một form...
            if (!previous.isEmpty()) {
                // ...tìm lượt lưu trú của lần ghi trước...
                VillaStay previousStay = stayDao.findByRoomBookingId(
                        connection, previous.get(0).getRoomBookingId());
                // ...mã lần ghi này phải thuộc đúng villa đang thao tác, nếu không là dữ liệu lạ...
                if (previousStay == null || previousStay.getVillaId() != request.getVillaId()) {
                    // ...báo dữ liệu không hợp lệ (submissionId).
                    throw invalid("submissionId");
                }
                // Dùng lượt lưu trú của lần ghi trước.
                VillaStay stay = previousStay;
                // Trả lại kết quả cũ (đánh dấu replayed = true), không ghi thêm và không tính tiền lần hai.
                return toMinibarResponse(request.getSubmissionId(), stay, previous, true);
            }

            // ----------------------------------------------------------------
            // BƯỚC 2: TRUY VẤN BẢNG GIÁ NIÊM YẾT TỪ DATABASE (BR-02)
            // Lấy danh sách itemCodes từ request và truy vấn trực tiếp bảng ancillary_item trong DB.
            // Tuyệt đối không nhận giá từ trình duyệt nhằm chống gian lận Parameter Tampering.
            // ----------------------------------------------------------------
            // Lấy tập mã món có trong form.
            Set<String> codes = ConsumptionLineValidator.itemCodes(request.getLines());
            // Truy vấn các món này trong database (lấy cả đơn giá) theo mã.
            Map<String, AncillaryItem> catalog = ancillaryDao.findByCodes(connection, codes);
            // Kiểm tra form và gộp các dòng trùng món, ra danh sách dòng sạch (không có giá, vì giá lấy ở database).
            List<MinibarConsumption> rows =
                    ConsumptionLineValidator.normalizeMinibar(request.getLines(), catalog, policy);
            
            // Tìm lượt lưu trú đang hoạt động của phòng (Khách đang Checked-in)
            // Tìm lượt lưu trú đang hoạt động của villa.
            VillaStay stay = findActiveStay(request.getVillaId());
            // Khóa dòng đặt phòng, kiểm tra khách đang Checked-In và folio còn mở.
            ensureStayWritable(connection, stay.getRoomBookingId());

            // ----------------------------------------------------------------
            // BƯỚC 3: TÍNH THÀNH TIỀN CHÍNH XÁC VỚI BIGDECIMAL
            // Sử dụng BigDecimal thay vì double/float để tránh sai số dấu phẩy động trong nghiệp vụ kế toán
            // ----------------------------------------------------------------
            // Tổng tiền, bắt đầu từ 0.
            BigDecimal totalAmount = BigDecimal.ZERO;
            // Duyệt từng dòng minibar:
            for (MinibarConsumption row : rows) {
                // gán mã đặt phòng,
                row.setRoomBookingId(stay.getRoomBookingId());
                // gán thời điểm ghi,
                row.setRecordedAt(now);
                // gán người ghi,
                row.setRecordedByAccountId(actor.getAccountId());
                // gán mã lần ghi.
                row.setSubmissionId(request.getSubmissionId());

                // Lấy món tương ứng trong danh mục để biết đơn giá.
                AncillaryItem item = catalog.get(row.getItemCode());
                // Đơn giá lấy từ database; không có giá thì dùng 0.
                BigDecimal unitPrice = (item != null && item.getUnitPrice() != null)
                        ? item.getUnitPrice() : BigDecimal.ZERO;
                // Lưu đơn giá lúc ghi vào dòng (ảnh chụp giá, sau này đổi giá không ảnh hưởng hóa đơn cũ).
                row.setUnitPrice(unitPrice);
                // Thành tiền của dòng = đơn giá nhân số lượng.
                BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(row.getQuantity()));
                // Cộng vào tổng tiền.
                totalAmount = totalAmount.add(subtotal);
            }

            // ----------------------------------------------------------------
            // BƯỚC 4: TÍCH HỢP LIÊN PHÂN HỆ VÀO HÓA ĐƠN KHÁCH HÀNG (FOLIO AUTO-POSTING BR-07)
            // Tự động tạo một dòng giao dịch chi phí (FolioLineItem) gắn vào FolioId của phòng
            // Lễ tân khi in hóa đơn thanh toán Check-out sẽ thấy ngay mục chi phí Minibar này!
            // ----------------------------------------------------------------
            // Mã dòng hóa đơn, ban đầu chưa có.
            Integer lineItemId = null;
            // Chỉ ghi vào hóa đơn khi lượt lưu trú có folio (mã folio > 0).
            if (stay.getFolioId() > 0) {
                // Tạo dòng hóa đơn mới.
                FolioLineItem lineItem = new FolioLineItem();
                // Gắn vào folio của khách.
                lineItem.setFolioId(stay.getFolioId());
                // Loại chi phí: Minibar Consumption (phía Module 5 dựa vào nguồn M6 để cộng minibar).
                lineItem.setChargeType("Minibar Consumption");
                // Mô tả: minibar tiêu thụ ở villa nào và tổng số món.
                lineItem.setDescription("Minibar tiêu thụ Villa " + stay.getVillaNumber()
                        + " (" + totalMinibarUnits(rows) + " món)");
                // Số tiền.
                lineItem.setAmount(totalAmount);
                // Ngày phát sinh chi phí.
                lineItem.setChargeDate(now);
                // Nguồn phát sinh: Module 6.
                lineItem.setSourceModule("M6"); // Đánh dấu nguồn gốc phát sinh chi phí từ Module 6 (Buồng phòng)
                // Chèn dòng vào hóa đơn trong cùng giao dịch và lấy mã dòng.
                lineItemId = folioLineItemDao.insert(connection, lineItem);
                // Cập nhật tăng tổng dư nợ của Folio (updateFolioTotals)
                // Cập nhật tổng nợ của folio: cộng phần minibar (phần giặt để null).
                folioLineItemDao.updateFolioTotals(connection, stay.getFolioId(), totalAmount, null);
            }

            // Với mỗi dòng minibar...
            for (MinibarConsumption row : rows) {
                // ...đánh dấu đã tính tiền (Billed)...
                row.setBillingStatus("Billed");
                // ...và gắn mã dòng hóa đơn.
                row.setFolioLineItemId(lineItemId);
            }

            // Lưu các dòng minibar vào database.
            minibarDao.insertQuantities(connection, rows);
            // Ghi nhật ký: sự kiện M6_MINIBAR_RECORDED kèm số dòng, tổng món, tổng tiền.
            audit(connection, actor.getAccountId(), "CREATE",
                    "room_booking:" + stay.getRoomBookingId(),
                    "{\"event\":\"M6_MINIBAR_RECORDED\",\"quantityLines\":" + rows.size()
                            + ",\"units\":" + totalMinibarUnits(rows)
                            + ",\"totalAmount\":" + totalAmount + "}", now);
            // Trả kết quả cho giao diện (không phải gửi lại).
            return toMinibarResponse(request.getSubmissionId(), stay, rows, false);
        });
    }

    // Hàm ghi đè interface.
    @Override
    // getMinibarRecord: xem lại một lần ghi minibar theo mã lần ghi.
    public MinibarRecordResponse getMinibarRecord(
            HousekeepingActor actor, UUID submissionId) {
        // Phải có quyền ghi.
        requireWriter(actor);
        // Không có mã lần ghi...
        if (submissionId == null) {
            // ...báo dữ liệu không hợp lệ.
            throw invalid("submissionId");
        }
        // Phải bật tính năng minibar/giặt.
        requireAncillarySchema();
        // Bọc try vì có truy vấn database.
        try {
            // Đọc các dòng của lần ghi này.
            List<MinibarConsumption> rows = minibarDao.findBySubmission(submissionId);
            // Không có dòng nào...
            if (rows.isEmpty()) {
                // ...báo không tìm thấy (M6-002, HTTP 404).
                throw new BusinessException("M6-002", "Không tìm thấy bản ghi minibar", 404);
            }
            // Tìm lượt lưu trú từ mã đặt phòng của dòng đầu.
            VillaStay stay = stayDao.findByRoomBookingId(rows.get(0).getRoomBookingId());
            // Không có lượt lưu trú...
            if (stay == null) {
                // ...báo không tìm thấy.
                throw new BusinessException("M6-002", "Không tìm thấy kỳ lưu trú", 404);
            }
            // Dựng phản hồi (không phải gửi lại).
            return toMinibarResponse(submissionId, stay, rows, false);
        // Lỗi SQL...
        } catch (SQLException exception) {
            // ...đổi thành lỗi nghiệp vụ.
            throw HousekeepingTx.mapSqlException(exception);
        }
    }

    // Hàm ghi đè interface.
    @Override
    // getLaundryPage: dựng dữ liệu cho trang ghi phiếu giặt của một villa.
    public LaundryPageResponse getLaundryPage(HousekeepingActor actor, int villaId) {
        // Phải có quyền ghi.
        requireWriter(actor);
        // Mã villa hợp lệ.
        requireVillaId(villaId);
        // Phải bật tính năng minibar/giặt.
        requireAncillarySchema();
        // Tìm lượt lưu trú đang hoạt động.
        VillaStay stay = findActiveStay(villaId);
        // Folio phải đang mở.
        requireOpenFolio(stay);
        // Trả về: lượt lưu trú, các loại quần áo, các loại dịch vụ giặt, các mức thời gian xử lý (lấy từ enum),
        return new LaundryPageResponse(toStayView(stay), enumList(GarmentCategory.values()),
                enumList(LaundryServiceType.values()), enumList(LaundryTurnaround.values()),
                // và mã lần ghi mới (UUID) để chống gửi trùng.
                UUID.randomUUID());
    }

    // Hàm ghi đè interface.
    @Override
    // BR-07, BR-10: Tự động tính phí giặt ủi theo biểu giá resort và lập tức sinh dòng Folio_Line_Item
    // recordLaundry: ghi phiếu giặt: tính tiền theo bảng giá, đẩy sang folio và lưu, trong một giao dịch.
    public LaundryTicketResponse recordLaundry(
            HousekeepingActor actor, LaundryRecordRequest request) {
        // Phải có quyền ghi.
        requireWriter(actor);
        // Kiểm tra form: có mã lần ghi và mã villa hợp lệ.
        validateLaundryRequest(request);
        // Phải bật tính năng minibar/giặt.
        requireAncillarySchema();
        // Thời điểm hiện tại theo múi giờ resort.
        LocalDateTime now = LocalDateTime.now(clock.withZone(policy.zone()));
        // Chạy phần ghi trong một giao dịch.
        return tx.inTransaction(connection -> {
            // Tìm phiếu giặt đã tạo trước đó với cùng mã lần ghi (phát hiện gửi trùng).
            LaundryRequest existing = laundryDao.findBySubmission(connection, request.getSubmissionId());
            // Nếu đã có thì đây là gửi lại...
            if (existing != null) {
                // ...tìm lượt lưu trú của phiếu cũ...
                VillaStay previousStay = stayDao.findByRoomBookingId(
                        connection, existing.getRoomBookingId());
                // ...phải thuộc đúng villa đang thao tác...
                if (previousStay == null || previousStay.getVillaId() != request.getVillaId()) {
                    // ...nếu không thì báo dữ liệu không hợp lệ.
                    throw invalid("submissionId");
                }
                // Đọc lại phiếu cũ để trả về.
                LaundryTicketResponse replay =
                        laundryDao.findTicketById(connection, existing.getLaundryId());
                // Không đọc lại được (hiếm gặp)...
                if (replay == null) {
                    // ...báo lỗi hệ thống.
                    throw HousekeepingTx.internalError(
                            new IllegalStateException("Laundry replay row disappeared"));
                }
                // Đánh dấu là kết quả gửi lại.
                replay.setReplayed(true);
                // Trả về phiếu cũ, không tạo phiếu mới, không tính tiền lần hai.
                return replay;
            }
            // Phải chọn loại dịch vụ và thời gian xử lý...
            if (request.getServiceType() == null || request.getTurnaround() == null) {
                // ...thiếu thì báo dữ liệu không hợp lệ.
                throw invalid("serviceType");
            }
            // Kiểm tra và gộp các dòng quần áo trong form.
            List<LaundryRequestItem> items =
                    ConsumptionLineValidator.normalizeLaundry(request.getLines(), policy);
            // Tính tổng số món.
            int itemCount = ConsumptionLineValidator.itemCount(items);
            // Tìm lượt lưu trú đang hoạt động của villa.
            VillaStay stay = findActiveStay(request.getVillaId());
            // Khóa dòng đặt phòng, kiểm tra khách đang Checked-In và folio còn mở.
            ensureStayWritable(connection, stay.getRoomBookingId());

            // ----------------------------------------------------------------
            // BƯỚC 2: TRUY VẤN BIỂU GIÁ NIÊM YẾT TỪ DATABASE (BR-02, BR-10)
            // Lấy đơn giá gốc theo loại dịch vụ & thời gian xử lý; nhân với hệ số giá từng loại trang phục
            // ----------------------------------------------------------------
            // Lấy đơn giá gốc theo loại dịch vụ và thời gian xử lý từ bảng giá trong database.
            BigDecimal baseTariff = laundryPricingDao.getUnitPrice(connection,
                    request.getServiceType().toDbValue(), request.getTurnaround().toDbValue());
            // Tổng tiền giặt, bắt đầu từ 0.
            BigDecimal totalCharge = BigDecimal.ZERO;
            // Duyệt từng loại quần áo:
            for (LaundryRequestItem item : items) {
                // giá một món = đơn giá gốc nhân hệ số giá của loại quần áo,
                BigDecimal itemPrice = baseTariff.multiply(item.getGarmentCategory().getPriceMultiplier());
                // cộng vào tổng: giá một món nhân số lượng.
                totalCharge = totalCharge.add(itemPrice.multiply(BigDecimal.valueOf(item.getQuantity())));
            }

            // ----------------------------------------------------------------
            // BƯỚC 3: ĐẨY DÒNG GIAO DỊCH TỨC THÌ SANG MODULE 5 (FOLIO BILLING) (BR-07)
            // Gọi trực tiếp folioLineItemDao trong cùng Connection để không bị mất mát giao dịch
            // ----------------------------------------------------------------
            // Mã dòng hóa đơn, ban đầu chưa có.
            Integer lineItemId = null;
            // Chỉ ghi vào hóa đơn khi lượt lưu trú có folio.
            if (stay.getFolioId() > 0) {
                // Tạo dòng hóa đơn mới.
                FolioLineItem lineItem = new FolioLineItem();
                // Gắn vào folio của khách.
                lineItem.setFolioId(stay.getFolioId());
                // Loại chi phí: Laundry Service (chứa chữ Laundry để Module 5 nhận ra là tiền giặt).
                lineItem.setChargeType("Laundry Service");
                // Mô tả: loại dịch vụ, thời gian xử lý, số món và villa.
                lineItem.setDescription("Dịch vụ giặt ủi (" + request.getServiceType().toDbValue()
                        + " - " + request.getTurnaround().toDbValue() + ") " + itemCount + " món - Villa " + stay.getVillaNumber());
                // Số tiền.
                lineItem.setAmount(totalCharge);
                // Ngày phát sinh.
                lineItem.setChargeDate(now);
                // Nguồn phát sinh: Module 6.
                lineItem.setSourceModule("M6");
                // Chèn dòng vào hóa đơn trong cùng giao dịch và lấy mã dòng.
                lineItemId = folioLineItemDao.insert(connection, lineItem);
                // Cập nhật tổng dư nợ trong bảng guest_folio
                // Cập nhật tổng nợ folio: cộng phần giặt (phần minibar để null).
                folioLineItemDao.updateFolioTotals(connection, stay.getFolioId(), null, totalCharge);
            }

            // Tạo phiếu giặt mới và gán các thuộc tính:
            LaundryRequest laundryRequest = new LaundryRequest();
            // mã đặt phòng,
            laundryRequest.setRoomBookingId(stay.getRoomBookingId());
            // số món,
            laundryRequest.setItemCount(itemCount);
            // tổng tiền,
            laundryRequest.setTotalCharge(totalCharge);
            // loại dịch vụ,
            laundryRequest.setServiceType(request.getServiceType());
            // thời gian xử lý,
            laundryRequest.setTurnaround(request.getTurnaround());
            // thời điểm yêu cầu,
            laundryRequest.setRequestedAt(now);
            // người ghi,
            laundryRequest.setRecordedByAccountId(actor.getAccountId());
            // mã lần ghi (chống gửi trùng),
            laundryRequest.setSubmissionId(request.getSubmissionId());
            // trạng thái tính tiền: Billed,
            laundryRequest.setBillingStatus("Billed");
            // mã dòng hóa đơn.
            laundryRequest.setFolioLineItemId(lineItemId);

            // Lưu phiếu và các dòng đồ giặt, lấy mã phiếu.
            int laundryId = laundryDao.insertQuantities(connection, laundryRequest, items);
            // Ghi nhật ký: sự kiện M6_LAUNDRY_RECORDED kèm số dòng, số món và tổng tiền.
            audit(connection, actor.getAccountId(), "CREATE",
                    "laundry_request:" + laundryId,
                    "{\"event\":\"M6_LAUNDRY_RECORDED\",\"quantityLines\":" + items.size()
                            + ",\"units\":" + itemCount
                            + ",\"totalCharge\":" + totalCharge + "}", now);
            // Đọc lại phiếu vừa lưu để trả về.
            LaundryTicketResponse response = laundryDao.findTicketById(connection, laundryId);
            // Không đọc được...
            if (response == null) {
                // ...báo lỗi hệ thống.
                throw HousekeepingTx.internalError(
                        new IllegalStateException("Inserted laundry ticket could not be read"));
            }
            // Trả về phiếu giặt.
            return response;
        });
    }

    // Hàm ghi đè interface.
    @Override
    // getLaundryTickets: lấy danh sách phiếu giặt theo bộ lọc (villa, trạng thái).
    public List<LaundryTicketResponse> getLaundryTickets(
            HousekeepingActor actor, LaundryTicketFilter filter) {
        // Phải có quyền ghi.
        requireWriter(actor);
        // Phải bật tính năng minibar/giặt.
        requireAncillarySchema();
        // Bọc try vì có truy vấn database.
        try {
            // Truy vấn với bộ lọc; không có bộ lọc thì truyền null (lấy tất cả).
            return laundryDao.findTickets(filter == null ? null : filter.getVillaId(),
                    filter == null ? null : filter.getStatus());
        // Lỗi SQL...
        } catch (SQLException exception) {
            // ...đổi thành lỗi nghiệp vụ.
            throw HousekeepingTx.mapSqlException(exception);
        }
    }

    // Hàm ghi đè interface.
    @Override
    // getLaundryTicket: lấy một phiếu giặt theo mã.
    public LaundryTicketResponse getLaundryTicket(HousekeepingActor actor, int laundryId) {
        // Phải có quyền ghi.
        requireWriter(actor);
        // Mã phiếu phải dương.
        requirePositiveId(laundryId, "laundryId");
        // Phải bật tính năng minibar/giặt.
        requireAncillarySchema();
        // Bọc try vì có truy vấn database.
        try {
            // Đọc phiếu theo mã.
            LaundryTicketResponse ticket = laundryDao.findTicketById(laundryId);
            // Không có...
            if (ticket == null) {
                // ...báo không tìm thấy phiếu giặt (M6-002, HTTP 404).
                throw new BusinessException("M6-002", "Không tìm thấy phiếu giặt", 404);
            }
            // Trả về phiếu.
            return ticket;
        // Lỗi SQL...
        } catch (SQLException exception) {
            // ...đổi thành lỗi nghiệp vụ.
            throw HousekeepingTx.mapSqlException(exception);
        }
    }

    // Hàm ghi đè interface.
    @Override
    // BR-02: Bàn giao đồ giặt và xác nhận trạng thái hoàn tất
    // deliverLaundry: bàn giao đồ giặt cho khách, chuyển phiếu từ Processing sang Delivered.
    public LaundryTicketResponse deliverLaundry(HousekeepingActor actor, int laundryId) {
        // Phải có quyền ghi.
        requireWriter(actor);
        // Mã phiếu phải dương.
        requirePositiveId(laundryId, "laundryId");
        // Phải bật tính năng minibar/giặt.
        requireAncillarySchema();
        // Thời điểm hiện tại theo múi giờ resort.
        LocalDateTime now = LocalDateTime.now(clock.withZone(policy.zone()));
        // Chạy trong một giao dịch.
        return tx.inTransaction(connection -> {
            // markDelivered: cập nhật so sánh-và-đặt: chỉ thành công nếu phiếu vẫn đang Processing; trả về 1 nếu thành công.
            int updated = laundryDao.markDelivered(connection, laundryId, actor.getAccountId(), now);
            // Không cập nhật được thì xem lý do:
            if (updated != 1) {
                // phiếu không tồn tại...
                if (laundryDao.findTicketById(connection, laundryId) == null) {
                    // ...báo không tìm thấy;
                    throw new BusinessException("M6-002", "Không tìm thấy phiếu giặt", 404);
                }
                // ngược lại là đã có người xử lý trước: M6-013, HTTP 409.
                throw new BusinessException("M6-013",
                        "Phiếu giặt đã được xử lý bởi nhân viên khác", 409);
            }
            // Ghi nhật ký: sự kiện M6_LAUNDRY_DELIVERED.
            audit(connection, actor.getAccountId(), "UPDATE",
                    "laundry_request:" + laundryId,
                    "{\"event\":\"M6_LAUNDRY_DELIVERED\",\"status\":\"Delivered\"}", now);
            // Đọc lại phiếu sau cập nhật để trả về.
            LaundryTicketResponse delivered = laundryDao.findTicketById(connection, laundryId);
            // Không đọc được...
            if (delivered == null) {
                // ...báo lỗi hệ thống.
                throw HousekeepingTx.internalError(
                        new IllegalStateException("Updated laundry row disappeared"));
            }
            // Trả về phiếu đã giao.
            return delivered;
        });
    }

    // ensureStayWritable: bảo đảm lượt lưu trú còn ghi được (khóa dòng, khách đang Checked-In, folio còn mở).
    private void ensureStayWritable(Connection connection, int roomBookingId) {
        // Bọc try vì có truy vấn database.
        try {
            // Khóa dòng đặt phòng; trả về false nếu không tìm thấy...
            if (!stayDao.lockRoomBooking(connection, roomBookingId)) {
                // ...báo không tìm thấy đặt phòng đang kích hoạt.
                throw new BusinessException("M6-002", "Không tìm thấy đặt phòng đang kích hoạt", 404);
            }
            // Đọc lại lượt lưu trú kèm khóa.
            VillaStay current = stayDao.findStayForUpdate(connection, roomBookingId);
            // Không có hoặc khách chưa ở trạng thái Checked-In...
            if (current == null || current.getStatus() != RoomBookingStatus.CHECKED_IN) {
                // ...báo M6-010 (chỉ ghi được cho khách đang lưu trú), HTTP 409.
                throw new BusinessException("M6-010",
                        "Chỉ có thể ghi tiêu dùng cho kỳ lưu trú đang Checked-In", 409);
            }
            // Folio không có hoặc không ở trạng thái Open...
            if (current.getFolioStatus() == null || !"Open".equalsIgnoreCase(current.getFolioStatus())) {
                // ...báo M6-011 (folio không mở), HTTP 409.
                throw new BusinessException("M6-011",
                        "Folio của phòng này không ở trạng thái mở", 409);
            }
        // Lỗi SQL...
        } catch (SQLException exception) {
            // ...đổi thành lỗi nghiệp vụ.
            throw HousekeepingTx.mapSqlException(exception);
        }
    }

    // requireOpenFolio: bắt buộc folio của lượt lưu trú đang ở trạng thái Open.
    private void requireOpenFolio(VillaStay stay) {
        // Folio không có hoặc không Open...
        if (stay.getFolioStatus() == null || !"Open".equalsIgnoreCase(stay.getFolioStatus())) {
            // ...báo M6-011, HTTP 409.
            throw new BusinessException("M6-011",
                    "Folio của phòng này không ở trạng thái mở", 409);
        }
    }

    // findActiveStay: tìm lượt lưu trú đang hoạt động của villa (khách đang ở).
    private VillaStay findActiveStay(int villaId) {
        // Bọc try vì có truy vấn database.
        try {
            // Truy vấn theo mã villa.
            VillaStay stay = stayDao.findActiveStayByVilla(villaId);
            // Không có khách đang ở...
            if (stay == null) {
                // ...báo không tìm thấy (M6-002, HTTP 404).
                throw new BusinessException("M6-002",
                        "Không tìm thấy kỳ lưu trú đang kích hoạt cho villa này", 404);
            }
            // Trả về lượt lưu trú.
            return stay;
        // Lỗi SQL...
        } catch (SQLException exception) {
            // ...đổi thành lỗi nghiệp vụ.
            throw HousekeepingTx.mapSqlException(exception);
        }
    }

    // requireAncillarySchema: bắt buộc database đã bật tính năng minibar/giặt (bảng đã được tạo).
    private void requireAncillarySchema() {
        // Bọc try vì có truy vấn database.
        try {
            // Dò khả năng của database.
            HousekeepingCapabilities capabilities = schemaDao.probe();
            // Nếu chưa bật...
            if (!capabilities.isAncillaryEnabled()) {
                // ...báo M6-014, HTTP 503 (dịch vụ chưa sẵn sàng).
                throw new BusinessException("M6-014",
                        "Tính năng quản lý minibar và giặt ủi chưa được kích hoạt", 503);
            }
        // Lỗi SQL...
        } catch (SQLException exception) {
            // ...đổi thành lỗi nghiệp vụ.
            throw HousekeepingTx.mapSqlException(exception);
        }
    }

    // audit: ghi một dòng nhật ký vào database trong cùng giao dịch.
    private void audit(Connection connection, int actorId, String action, String entity,
            String details, LocalDateTime at) throws SQLException {
        // Tạo bản ghi nhật ký.
        AuditLog entry = new AuditLog();
        // Ai thực hiện.
        entry.setAccountId(actorId);
        // Hành động (CREATE/UPDATE).
        entry.setAction(action);
        // Đối tượng bị tác động.
        entry.setEntityAffected(entity);
        // Chi tiết dạng JSON.
        entry.setDetails(details);
        // Thời điểm.
        entry.setTimestamp(at);
        // Chèn vào bảng nhật ký bằng kết nối của giao dịch.
        auditDao.insert(connection, entry);
    }

    // toMinibarResponse: dựng phản hồi hiển thị một lần ghi minibar.
    private MinibarRecordResponse toMinibarResponse(UUID submissionId, VillaStay stay,
            List<MinibarConsumption> rows, boolean replayed) {
        // Danh sách dòng đã ghi.
        List<RecordedLineView> lines = new ArrayList<>();
        // Tổng số món.
        int totalUnits = 0;
        // Tổng tiền.
        BigDecimal totalAmount = BigDecimal.ZERO;
        // Thời điểm ghi (lấy sớm nhất).
        LocalDateTime recordedAt = null;
        // Mã dòng hóa đơn.
        Integer folioLineItemId = null;
        // Trạng thái tính tiền mặc định Billed.
        String billingStatus = "Billed";

        // Duyệt từng dòng minibar:
        for (MinibarConsumption row : rows) {
            // đơn giá (0 nếu thiếu),
            BigDecimal unitPrice = row.getUnitPrice() != null ? row.getUnitPrice() : BigDecimal.ZERO;
            // thành tiền = đơn giá nhân số lượng,
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(row.getQuantity()));
            // thêm dòng hiển thị: tên món, nhóm, số lượng, đơn giá, thành tiền,
            lines.add(new RecordedLineView(row.getItemName(), row.getItemCategory().toDbValue(),
                    row.getQuantity(), unitPrice, subtotal));
            // cộng số món,
            totalUnits += row.getQuantity();
            // cộng tiền,
            totalAmount = totalAmount.add(subtotal);
            // nếu dòng có mã dòng hóa đơn...
            if (row.getFolioLineItemId() != null) {
                // ...ghi nhớ;
                folioLineItemId = row.getFolioLineItemId();
            }
            // nếu dòng có trạng thái tính tiền...
            if (row.getBillingStatus() != null) {
                // ...dùng nó;
                billingStatus = row.getBillingStatus();
            }
            // giữ thời điểm sớm nhất trong các dòng.
            if (recordedAt == null || (row.getRecordedAt() != null
                    && row.getRecordedAt().isBefore(recordedAt))) {
                recordedAt = row.getRecordedAt();
            }
        }
        // Trả về phản hồi: mã lần ghi, số villa, mã villa, các dòng (không cho sửa), tổng món, tổng tiền, trạng thái tính tiền, mã dòng hóa đơn, thời điểm ghi, cờ gửi lại.
        return new MinibarRecordResponse(submissionId, stay.getVillaNumber(), stay.getVillaId(),
                Collections.unmodifiableList(lines), totalUnits, totalAmount, billingStatus,
                folioLineItemId, recordedAt, replayed);
    }

    // toItemView: đổi một món trong database sang dạng hiển thị (mã, tên, nhóm, đơn vị, số lượng chuẩn, đơn giá).
    private AncillaryItemView toItemView(AncillaryItem item) {
        return new AncillaryItemView(item.getItemCode(), item.getItemName(),
                item.getItemCategory(), item.getUnitLabel(), item.getDefaultParQty(), item.getUnitPrice());
    }

    // toStayView: đổi lượt lưu trú sang dạng hiển thị (mã đặt phòng, villa, ngày nhận/trả phòng, trạng thái lễ tân và vệ sinh).
    private VillaStayView toStayView(VillaStay stay) {
        return new VillaStayView(stay.getRoomBookingId(), stay.getVillaId(),
                stay.getVillaNumber(), stay.getCheckInDate(), stay.getCheckOutDate(),
                stay.getFrontDeskStatus(), stay.getHousekeepingStatus());
    }

    // totalMinibarUnits: tính tổng số lượng món của các dòng minibar.
    private int totalMinibarUnits(List<MinibarConsumption> rows) {
        // Tổng bắt đầu từ 0.
        int total = 0;
        // Duyệt từng dòng...
        for (MinibarConsumption row : rows) {
            // ...cộng số lượng.
            total += row.getQuantity();
        }
        // Trả về tổng số món.
        return total;
    }

    // enumList: đổi mảng giá trị enum thành danh sách không cho sửa đổi (để hiển thị).
    private <T> List<T> enumList(T[] values) {
        // Danh sách kết quả.
        List<T> result = new ArrayList<>();
        // Thêm mọi giá trị của mảng vào danh sách.
        Collections.addAll(result, values);
        // Trả về danh sách không cho sửa đổi.
        return Collections.unmodifiableList(result);
    }

    // validateMinibarRequest: kiểm tra form minibar.
    private void validateMinibarRequest(MinibarRecordRequest request) {
        // Thiếu form hoặc thiếu mã lần ghi...
        if (request == null || request.getSubmissionId() == null) {
            // ...báo dữ liệu không hợp lệ (submissionId).
            throw invalid("submissionId");
        }
        // Mã villa phải hợp lệ.
        requireVillaId(request.getVillaId());
    }

    // validateLaundryRequest: kiểm tra form giặt.
    private void validateLaundryRequest(LaundryRecordRequest request) {
        // Thiếu form hoặc thiếu mã lần ghi...
        if (request == null || request.getSubmissionId() == null) {
            // ...báo dữ liệu không hợp lệ (submissionId).
            throw invalid("submissionId");
        }
        // Mã villa phải hợp lệ.
        requireVillaId(request.getVillaId());
    }

    // requireWriter: bắt buộc người dùng có quyền ghi (Housekeeper hoặc quản lý).
    private void requireWriter(HousekeepingActor actor) {
        // Không có quyền ghi...
        if (actor == null || !actor.canWrite()) {
            // ...báo M6-003, HTTP 403.
            throw new BusinessException("M6-003", "Bạn không có quyền thực hiện thao tác này", 403);
        }
    }

    // requireVillaId: bắt buộc mã villa hợp lệ.
    private void requireVillaId(int villaId) {
        // Dùng hàm kiểm tra mã dương.
        requirePositiveId(villaId, "villaId");
    }

    // requirePositiveId: bắt buộc mã phải lớn hơn 0.
    private void requirePositiveId(int id, String field) {
        // Mã không dương...
        if (id <= 0) {
            // ...báo dữ liệu không hợp lệ ở trường tương ứng.
            throw invalid(field);
        }
    }

    // invalid: tạo lỗi dữ liệu không hợp lệ (M6-001, HTTP 400) cho một trường.
    private BusinessException invalid(String field) {
        // Thông báo kèm tên trường sai.
        return new BusinessException("M6-001", "Dữ liệu không hợp lệ: " + field, 400);
    }
}
