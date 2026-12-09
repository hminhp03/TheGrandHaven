package com.grandhaven.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

/**
 * Định dạng các trường được phép xuất thành PDF Unicode có phân trang.
 *
 * Layer: View utility. Module: 1. UC: UC01, UC05. BR: BR-03.
 * @author TheGrandHaven Team
 */
public final class AccountDataPdf {
    private static final Color INK = new Color(31, 58, 94);
    private static final Color MUTED = new Color(108, 119, 136);
    private static final Color GOLD = new Color(181, 140, 75);
    private static final Color LINE = new Color(210, 218, 230);
    private static final float LEFT = 48, RIGHT = 547, BOTTOM = 55;
    private static final Color SHADE = new Color(242, 244, 248);
    private static final Color BODY = new Color(33, 38, 45);
    private final boolean vi;
    private final PDDocument document;
    private final PDType0Font regular;
    private final PDType0Font bold;
    private PDPageContentStream canvas;
    private float y;
    private String fieldContext;

    private AccountDataPdf(PDDocument document, boolean vi) throws IOException {
        this.document = document;
        this.vi = vi;
        regular = font(document, "NotoSans-Regular.ttf");
        bold = font(document, "NotoSans-Bold.ttf");
    }

    public static byte[] render(String json, String language) throws IOException {
        // BR-03: Chỉ định dạng các trường được dịch vụ quyền riêng tư cho phép xuất.
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            AccountDataPdf report = new AccountDataPdf(document, "vi".equalsIgnoreCase(language));
            try {
                report.write(JsonParser.parseString(json).getAsJsonObject());
            } finally {
                if (report.canvas != null) { report.canvas.close(); report.canvas = null; }
            }
            report.footers();
            document.getDocumentInformation().setTitle(report.t("Bản sao dữ liệu tài khoản", "Account data report"));
            document.getDocumentInformation().setAuthor("The Grand Haven");
            document.save(output);
            return output.toByteArray();
        }
    }

    private static PDType0Font font(PDDocument document, String name) throws IOException {
        try (InputStream stream = AccountDataPdf.class.getResourceAsStream("/fonts/" + name)) {
            if (stream == null) { throw new IOException("Bundled PDF font missing"); }
            return PDType0Font.load(document, stream, true);
        }
    }

    private void write(JsonObject root) throws IOException {
        page();
        text(t("Bản sao dữ liệu tài khoản", "Account data report"), LEFT, y, 20, true, INK); y -= 20;
        paragraph(t("Bản xuất cá nhân từ The Grand Haven", "Your personal export from The Grand Haven"), 10, MUTED);
        y -= 10;
        String scope = t("Thông tin tài khoản, hồ sơ cơ bản, đặt phòng, thanh toán và lịch sử đồng ý. Không bao gồm mật khẩu, token, giấy tờ định danh hoặc dữ liệu sức khỏe.",
                "Account details, basic profile, bookings, payments and consent history. Passwords, tokens, identity documents and health records are excluded.");
        List<String> scopeLines = wrap(scope, RIGHT - LEFT - 159, 8);
        float boxHeight = Math.max(52, 27 + scopeLines.size() * 11);
        rectangle(LEFT, y - boxHeight, RIGHT - LEFT, boxHeight, SHADE);
        rectangle(LEFT, y - boxHeight, 2, boxHeight, GOLD);
        text(t("Thời điểm xuất (UTC)", "Exported at (UTC)"), LEFT + 10, y - 14, 7.5f, false, MUTED);
        text(date(value(root, "exportedAtUtc")), LEFT + 10, y - 33, 8, true, BODY);
        text(t("Phạm vi", "Scope"), LEFT + 147, y - 14, 7.5f, false, MUTED);
        float sy = y - 32;
        for (String line : scopeLines) { text(line, LEFT + 147, sy, 8, false, BODY); sy -= 11; }
        y -= boxHeight + 19;
        section("01", t("Thông tin tài khoản", "Account details"), -1);
        JsonObject account = root.has("account") && root.get("account").isJsonObject()
                ? root.getAsJsonObject("account") : new JsonObject();
        fieldContext = t("Thông tin tài khoản", "Account details");
        fields(complete(account, List.of("account_id", "full_name", "email", "phone", "account_type", "is_verified", "is_active", "created_at", "updated_at")));
        collection(root, "guestProfile", "02", t("Hồ sơ cơ bản", "Basic profile"));
        collection(root, "bookings", "03", t("Lịch sử đặt phòng", "Booking history"));
        collection(root, "bookingPayments", "04", t("Thanh toán đặt phòng", "Booking payments"));
        collection(root, "folios", "05", t("Tài khoản chi phí lưu trú", "Stay folios"));
        collection(root, "payments", "06", t("Thanh toán dịch vụ và quyết toán", "Service payments and settlements"));
        collection(root, "consents", "07", t("Lịch sử đồng ý", "Consent history"));
        ensure(45); y -= 10;
        paragraph(t("Tài liệu dành riêng cho chủ tài khoản. Vui lòng lưu trữ ở nơi an toàn.",
                "This document is for the account holder. Please store it securely."), 8, MUTED);
    }

    private static JsonObject complete(JsonObject source, List<String> keys) {
        JsonObject result = new JsonObject();
        for (String key : keys) result.add(key, source.has(key) ? source.get(key) : com.google.gson.JsonNull.INSTANCE);
        return result;
    }

    private void collection(JsonObject root, String key, String number, String heading) throws IOException {
        JsonArray rows = root.has(key) && root.get(key).isJsonArray() ? root.getAsJsonArray(key) : new JsonArray();
        section(number, heading, rows.size());
        if (rows.isEmpty()) {
            rectangle(LEFT, y - 27, RIGHT - LEFT, 31, SHADE);
            text(t("Chưa có dữ liệu.", "No records available."), LEFT + 9, y - 14, 9, false, MUTED);
            y -= 42; return;
        }
        if (key.equals("bookingPayments")) {
            table(rows, new String[]{"booking_payment_id","booking_id","payment_option","payment_method","amount","payment_status","paid_at"}, new float[]{32,55,85,68,78,66,115});
        } else if (key.equals("payments")) {
            table(rows, new String[]{"payment_id","folio_id","payment_type","payment_method","amount","payment_status","paid_at"}, new float[]{32,55,85,68,78,66,115});
        } else if (key.equals("consents")) {
            table(rows, new String[]{"consent_type","is_consented","consent_timestamp"}, new float[]{292,85,122});
        } else {
            int index = 0;
            for (JsonElement element : rows) {
                ensure(75);
                if (rows.size() > 1) {
                    text(t("Bản ghi ", "Record ") + (++index) + " / " + rows.size(), LEFT, y, 8, true, GOLD); y -= 17;
                }
                List<String> keys = key.equals("guestProfile")
                        ? List.of("guest_profile_id","date_of_birth","gender","nationality","loyalty_points")
                        : key.equals("bookings")
                        ? List.of("booking_id","package_id","package_name","villa_categories","assigned_villas","check_in_date","check_out_date","booking_status","total_cost","tax_amount","service_charge_amount","guest_count","created_at")
                        : List.of("folio_id","room_booking_id","balance_due","folio_status","generated_at");
                fieldContext = heading;
                fields(complete(element.getAsJsonObject(), keys)); y -= 6;
            }
        }
    }

    private void section(String number, String heading, int count) throws IOException {
        ensure(100); y -= 11;
        text(number, LEFT, y, 10, true, GOLD);
        text(heading, LEFT + 29, y, 11, true, INK);
        if (count >= 0) {
            String value = count + t(" bản ghi", " records");
            text(value, RIGHT - bold.getStringWidth(value) / 1000 * 8, y, 8, true, MUTED);
        }
        canvas.setStrokingColor(INK); canvas.setLineWidth(1);
        canvas.moveTo(LEFT, y - 8); canvas.lineTo(RIGHT, y - 8); canvas.stroke();
        y -= 24;
    }

    private void fields(JsonObject object) throws IOException {
        List<Map.Entry<String, JsonElement>> entries = object.entrySet().stream()
                .filter(entry -> label(entry.getKey()) != null).toList();
        float column = (RIGHT - LEFT) / 2;
        for (int i = 0; i < entries.size(); i += 2) {
            var a = entries.get(i);
            var b = i + 1 < entries.size() ? entries.get(i + 1) : null;
            List<String> av = wrap(format(a.getKey(), a.getValue()), column - 24, 8.6f);
            List<String> bv = b == null ? List.of() : wrap(format(b.getKey(), b.getValue()), column - 24, 8.6f);
            int count = Math.max(av.size(), bv.size()), offset = 0;
            while (offset < count) {
                if (y - 48 < BOTTOM) {
                    page();
                    text(fieldContext + t(" (tiếp)", " (continued)"), LEFT, y, 10, true, INK);
                    y -= 23;
                }
                int visible = Math.min(count - offset, Math.max(1, (int)((y - BOTTOM - 24) / 12)));
                float height = 23 + visible * 12;
                rectangle(LEFT, y - height, RIGHT - LEFT, height, i % 4 == 0 ? Color.WHITE : SHADE);
                outline(LEFT, y - height, RIGHT - LEFT, height);
                text(label(a.getKey()), LEFT + 8, y - 13, 7.5f, false, MUTED);
                if (b != null) text(label(b.getKey()), LEFT + column + 8, y - 13, 7.5f, false, MUTED);
                for (int n = 0; n < visible; n++) {
                    if (offset + n < av.size()) text(av.get(offset + n), LEFT + 8, y - 25 - n * 12, 8.6f, true, BODY);
                    if (offset + n < bv.size()) text(bv.get(offset + n), LEFT + column + 8, y - 25 - n * 12, 8.6f, true, BODY);
                }
                y -= height; offset += visible;
                if (offset < count) {
                    page();
                    text(fieldContext + t(" (tiếp)", " (continued)"), LEFT, y, 10, true, INK);
                    y -= 23;
                }
            }
        }
        y -= 10;
    }

    private void table(JsonArray rows, String[] keys, float[] weights) throws IOException {
        float total = 0; for (float width : weights) total += width;
        float[] widths = weights.clone();
        for (int i=0;i<widths.length;i++) widths[i] *= (RIGHT-LEFT)/total;
        tableHeader(keys, widths);
        int index = 0;
        for (JsonElement element : rows) {
            JsonObject row = element.getAsJsonObject();
            List<List<String>> cells = new ArrayList<>(); int lines = 1;
            for (int i=0;i<keys.length;i++) {
                List<String> cell = wrap(format(keys[i], row.get(keys[i])), widths[i]-12, 7.2f);
                cells.add(cell); lines=Math.max(lines,cell.size());
            }
            int offset=0;
            while (offset<lines) {
                if (y - 28 < BOTTOM) { page(); tableHeader(keys,widths); }
                int visible=Math.min(lines-offset,Math.max(1,(int)((y-BOTTOM-12)/11)));
                float height=12+visible*11;
                rectangle(LEFT,y-height,RIGHT-LEFT,height,index%2==0?Color.WHITE:SHADE);
                outline(LEFT,y-height,RIGHT-LEFT,height);
                float x=LEFT;
                for(int col=0;col<keys.length;col++) {
                    for(int line=0;line<visible;line++) if(offset+line<cells.get(col).size()) {
                        text(cells.get(col).get(offset+line),x+6,y-14-line*11,7.2f,false,BODY);
                    }
                    x+=widths[col];
                }
                y-=height;offset+=visible;
                if(offset<lines) { page();tableHeader(keys,widths); }
            }
            index++;
        }
        y-=17;
    }

    private void tableHeader(String[] keys, float[] widths) throws IOException {
        int count=1; List<List<String>> labels=new ArrayList<>();
        for(int i=0;i<keys.length;i++) {
            String heading = keys[i].equals("booking_payment_id") || keys[i].equals("payment_id") ? t("Mã TT","Pay ID") : keys[i].equals("folio_id") ? t("Mã TK chi phí", "Folio ID")
                    : keys[i].equals("payment_method") ? t("Phương thức", "Method")
                    : keys[i].equals("payment_status") ? t("Trạng thái", "Status") : label(keys[i]);
            List<String> lines=wrap(heading,widths[i]-10,7.1f);labels.add(lines);count=Math.max(count,lines.size());
        }
        float height=14+count*10;
        ensure(height+30); rectangle(LEFT,y-height,RIGHT-LEFT,height,INK);
        float x=LEFT;
        for(int i=0;i<keys.length;i++) {
            for(int line=0;line<labels.get(i).size();line++) text(labels.get(i).get(line),x+6,y-13-line*10,7.1f,true,Color.WHITE);
            x+=widths[i];
        }
        y-=height;
    }

    private void rectangle(float x,float bottom,float width,float height,Color color) throws IOException {
        canvas.setNonStrokingColor(color);canvas.addRect(x,bottom,width,height);canvas.fill();
    }
    private void outline(float x,float bottom,float width,float height) throws IOException {
        canvas.setStrokingColor(LINE);canvas.setLineWidth(.4f);canvas.addRect(x,bottom,width,height);canvas.stroke();
    }

    private String label(String key) {
        return switch (key) {
            case "is_active" -> t("Tài khoản hoạt động", "Account active");
            case "guest_profile_id" -> t("Mã hồ sơ khách", "Guest profile ID");
            case "package_name" -> t("Tên gói nghỉ dưỡng", "Package name");
            case "villa_categories" -> t("Hạng biệt thự đã đặt", "Booked villa categories");
            case "assigned_villas" -> t("Biệt thự được gán", "Assigned villas");
            case "account_id" -> t("Mã tài khoản", "Account ID");
            case "full_name" -> t("Họ và tên", "Full name");
            case "email" -> "Email";
            case "phone" -> t("Số điện thoại", "Phone number");
            case "account_type" -> t("Loại tài khoản", "Account type");
            case "is_verified" -> t("Email đã xác minh", "Email verified");
            case "created_at" -> t("Thời điểm tạo", "Created at");
            case "updated_at" -> t("Cập nhật gần nhất", "Last updated");
            case "date_of_birth" -> t("Ngày sinh", "Date of birth");
            case "gender" -> t("Giới tính", "Gender");
            case "nationality" -> t("Quốc tịch", "Nationality");
            case "loyalty_points" -> t("Điểm tích lũy", "Loyalty points");
            case "booking_id" -> t("Mã đặt phòng", "Booking ID");
            case "package_id" -> t("Mã gói nghỉ dưỡng", "Package ID");
            case "check_in_date" -> t("Ngày đến", "Arrival date");
            case "check_out_date" -> t("Ngày đi", "Departure date");
            case "booking_status" -> t("Trạng thái đặt phòng", "Booking status");
            case "total_cost" -> t("Tổng chi phí", "Total cost");
            case "tax_amount" -> t("Tiền thuế", "Tax amount");
            case "service_charge_amount" -> t("Phí dịch vụ", "Service charge");
            case "guest_count" -> t("Số khách", "Guest count");
            case "booking_payment_id", "payment_id" -> t("Mã thanh toán", "Payment ID");
            case "payment_option" -> t("Hình thức trả tiền phòng", "Booking payment option");
            case "payment_method" -> t("Phương thức thanh toán", "Payment method");
            case "amount" -> t("Số tiền", "Amount");
            case "payment_status" -> t("Trạng thái thanh toán", "Payment status");
            case "paid_at" -> t("Thời điểm thanh toán", "Paid at");
            case "folio_id" -> t("Mã tài khoản chi phí", "Folio ID");
            case "room_booking_id" -> t("Mã suất lưu trú", "Room booking ID");
            case "balance_due" -> t("Số dư cần quyết toán", "Balance due");
            case "folio_status" -> t("Trạng thái quyết toán", "Folio status");
            case "generated_at" -> t("Thời điểm lập", "Generated at");
            case "payment_type" -> t("Loại thanh toán", "Payment type");
            case "consent_type" -> t("Loại đồng ý", "Consent type");
            case "is_consented" -> t("Đã đồng ý", "Consent given");
            case "consent_timestamp" -> t("Thời điểm ghi nhận", "Recorded at");
            default -> null;
        };
    }

    private String format(String key, JsonElement element) {
        if (element == null || element.isJsonNull()) { return "-"; }
        if (element.getAsJsonPrimitive().isBoolean()) { return element.getAsBoolean() ? t("Có", "Yes") : t("Không", "No"); }
        String value = element.getAsString();
        if (key.endsWith("_at") || key.endsWith("_date") || key.equals("date_of_birth") || key.equals("consent_timestamp")) { return date(value); }
        if (List.of("amount", "total_cost", "tax_amount", "service_charge_amount", "balance_due").contains(key)) {
            NumberFormat money = NumberFormat.getNumberInstance(vi ? Locale.forLanguageTag("vi-VN") : Locale.US);
            money.setMinimumFractionDigits(0); money.setMaximumFractionDigits(0);
            return money.format(MoneyUtil.round(new BigDecimal(value))) + " VNĐ";
        }
        if (!vi) { return value; }
        return switch (value) {
            case "Guest" -> "Khách hàng"; case "Staff" -> "Nhân viên";
            case "Male" -> "Nam"; case "Female" -> "Nữ"; case "Other" -> "Khác";
            case "Vietnam", "Vietnamese" -> "Việt Nam";
            case "Pending" -> "Đang chờ xử lý"; case "Confirmed" -> "Đã xác nhận";
            case "Checked-In" -> "Đã nhận phòng"; case "Checked-Out" -> "Đã trả phòng";
            case "Cancelled" -> "Đã hủy"; case "No-Show" -> "Không đến";
            case "Completed" -> "Hoàn tất"; case "Failed" -> "Không thành công";
            case "Pending Reconciliation" -> "Chờ đối soát";
            case "Paid" -> "Đã thanh toán"; case "Open" -> "Đang mở"; case "Finalized" -> "Đã chốt";
            case "Deposit" -> "Đặt cọc"; case "Full" -> "Thanh toán toàn bộ"; case "Balance" -> "Thanh toán số dư";
            case "Cash" -> "Tiền mặt"; case "Credit Card" -> "Thẻ tín dụng"; case "Bank Transfer" -> "Chuyển khoản";
            case "Booking Payment" -> "Thanh toán tiền phòng"; case "Final Settlement" -> "Quyết toán cuối kỳ";
            case "Point of Use" -> "Thanh toán tại chỗ"; case "Refund" -> "Hoàn tiền";
            case "HEALTH_AND_DIETARY_PROFILE" -> "Xử lý hồ sơ sức khỏe và chế độ ăn";
            case "HEALTH_DATA_DELETION" -> "Xóa dữ liệu sức khỏe";
            default -> value;
        };
    }

    private String date(String value) {
        if (value.isBlank()) { return "-"; }
        try {
            return value.contains("T") ? LocalDateTime.parse(value).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                    : LocalDate.parse(value).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (java.time.format.DateTimeParseException e) { return value; }
    }

    private static String value(JsonObject object, String key) {
        return object.has(key) && !object.get(key).isJsonNull() ? object.get(key).getAsString() : "";
    }
    private String t(String vietnamese, String english) { return vi ? vietnamese : english; }

    private void page() throws IOException {
        if (canvas != null) { canvas.close(); }
        PDPage page = new PDPage(PDRectangle.A4); document.addPage(page);
        canvas = new PDPageContentStream(document, page);
        y = 767;
    }
    private void ensure(float height) throws IOException { if (y - height < BOTTOM) { page(); } }
    private void paragraph(String content, float size, Color color) throws IOException {
        for (String line : wrap(content, RIGHT - LEFT, size)) { ensure(size + 7); text(line, LEFT, y, size, false, color); y -= size + 5; }
    }
    private List<String> wrap(String content, float width, float size) throws IOException {
        String clean = java.text.Normalizer.normalize(content.replaceAll("[\\p{Cntrl}]", " "), java.text.Normalizer.Form.NFC);
        StringBuilder supported = new StringBuilder();
        for (int cp : clean.codePoints().toArray()) {
            String character = new String(Character.toChars(cp));
            try { regular.encode(character); } catch (IllegalArgumentException ex) { character = "?"; }
            supported.append(character);
        }
        List<String> lines = new ArrayList<>();
        String current = "";
        for (String word : supported.toString().trim().split("\\s+")) {
            String candidate = current.isEmpty() ? word : current + " " + word;
            if (regular.getStringWidth(candidate) / 1000 * size <= width) { current = candidate; continue; }
            if (!current.isEmpty()) { lines.add(current); current = ""; }
            for (int cp : word.codePoints().toArray()) {
                String character = new String(Character.toChars(cp));
                if (!current.isEmpty() && regular.getStringWidth(current + character) / 1000 * size > width) {
                    lines.add(current); current = "";
                }
                current += character;
            }
        }
        if (!current.isEmpty() || lines.isEmpty()) lines.add(current);
        return lines;
    }
    private void text(String content, float x, float baseline, float size, boolean strong, Color color) throws IOException {
        canvas.beginText(); canvas.setFont(strong ? bold : regular, size); canvas.setNonStrokingColor(color);
        canvas.newLineAtOffset(x, baseline); canvas.showText(content); canvas.endText();
    }
    private void footers() throws IOException {
        int total = document.getNumberOfPages();
        for (int i = 0; i < total; i++) {
            canvas = new PDPageContentStream(document, document.getPage(i), PDPageContentStream.AppendMode.APPEND, true, true);
            rectangle(0,800,PDRectangle.A4.getWidth(),42,INK);
            rectangle(0,798,PDRectangle.A4.getWidth(),2,GOLD);
            text("THE GRAND HAVEN", LEFT, 816, 10.5f, true, Color.WHITE);
            String title=t("BẢN SAO DỮ LIỆU TÀI KHOẢN","ACCOUNT DATA REPORT");
            text(title,RIGHT-regular.getStringWidth(title)/1000*7.2f,817,7.2f,false,Color.WHITE);
            canvas.setStrokingColor(LINE);canvas.setLineWidth(.5f);
            canvas.moveTo(LEFT,40);canvas.lineTo(RIGHT,40);canvas.stroke();
            text(t("DỮ LIỆU CÁ NHÂN · BẢO MẬT - Dành cho chủ tài khoản", "PERSONAL DATA · CONFIDENTIAL - For the account holder"), LEFT, 28, 7, false, MUTED);
            String page=t("Trang ","Page ")+(i+1)+" / "+total;
            text(page,RIGHT-regular.getStringWidth(page)/1000*7,28,7,false,MUTED);
            canvas.close(); canvas = null;
        }
    }
}
