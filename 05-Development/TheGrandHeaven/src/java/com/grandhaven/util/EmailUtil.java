/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * Đây là tiện ích dùng chung; M5 gọi sendCheckoutEmail từ CheckoutServiceImpl.notifyGuest sau
 * transaction của các nhánh có gửi mail.
 *
 * [M5 3 - GIẢI THÍCH CODE]
 *
 * Mail là đầu ra bổ trợ ra dịch vụ ngoài, không phải Model tự lưu DB. Chỉ nói điều kiện public
 * URL/cấu hình, nội dung tổng kết và link review; không trình chiếu thông tin xác thực cấu hình.
 *
 * [M5 4 - FILE VÀ HÀM MỞ TIẾP]
 *
 * TÌM HÀM: sendCheckoutEmail; đọc xong quay
 * src/java/com/grandhaven/service/impl/CheckoutServiceImpl.java, tìm notifyGuest để thấy điều kiện
 * gửi và cách xử lý lỗi.
 *
 * --------------------------------------------------------------------------
 */
package com.grandhaven.util;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class để gửi email qua Gmail SMTP.
 * Đảm bảo mọi máy tính đều có thể gửi được mà không cần cài biến môi trường OS.
 *
 * Thứ tự ưu tiên cấu hình:
 * 1. Biến môi trường OS: SMTP_USERNAME, SMTP_PASSWORD, GH_SMTP_USER, GH_SMTP_PASSWORD
 * 2. System Properties: smtp.username, smtp.password
 * 3. File cấu hình: email.properties (classpath hoặc WEB-INF)
 *
 * <p>Layer: Utility
 * <p>Module: 1
 * <p>UC: UC01
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public class EmailUtil {

    private static final Logger LOGGER = Logger.getLogger(EmailUtil.class.getName());

    private static final String DEFAULT_HOST = "smtp.gmail.com";
    private static final int DEFAULT_PORT = 587;
    private static final String DEFAULT_FROM_NAME = "The Grand Haven";
    private static final String RESEND_ENDPOINT = "https://api.resend.com/emails";

    private static final Properties configProps = new Properties();

    static {
        loadConfig();
    }

    private EmailUtil() {}

    private static void loadConfig() {
        // 1. Thử đọc từ classpath
        try (InputStream is = EmailUtil.class.getClassLoader().getResourceAsStream("email.properties")) {
            if (is != null) {
                configProps.load(is);
                LOGGER.info("[EmailUtil] Loaded email.properties from classpath");
            }
        } catch (Exception e) {
            LOGGER.log(Level.FINE, "email.properties not read from this location", e);
        }

        // 2. Thử đọc từ các đường dẫn web phổ biến
        if (configProps.isEmpty()) {
            String[] candidatePaths = {
                "web/WEB-INF/email.properties",
                "../web/WEB-INF/email.properties",
                "build/web/WEB-INF/email.properties",
                "src/java/email.properties"
            };
            for (String path : candidatePaths) {
                File f = new File(path);
                if (f.exists()) {
                    try (FileInputStream fis = new FileInputStream(f)) {
                        configProps.load(fis);
                        LOGGER.info("[EmailUtil] Loaded email.properties from " + f.getAbsolutePath());
                        break;
                    } catch (Exception e) {
                        LOGGER.log(Level.FINE, "email.properties not readable at " + f.getAbsolutePath(), e);
                    }
                }
            }
        }

        loadLocalOverride();
    }

    private static void loadLocalOverride() {
        try (InputStream is = EmailUtil.class.getClassLoader()
                .getResourceAsStream("email.local.properties")) {
            if (is != null) {
                configProps.load(is);
                LOGGER.info("[EmailUtil] Loaded local email delivery override from classpath");
                return;
            }
        } catch (Exception e) {
            LOGGER.log(Level.FINE, "Local email override not read from classpath", e);
        }

        String[] candidatePaths = {
            "web/WEB-INF/email.local.properties",
            "build/web/WEB-INF/email.local.properties",
            "src/java/email.local.properties"
        };
        for (String path : candidatePaths) {
            File file = new File(path);
            if (file.exists()) {
                try (FileInputStream stream = new FileInputStream(file)) {
                    configProps.load(stream);
                    LOGGER.info("[EmailUtil] Loaded local email delivery override");
                    return;
                } catch (Exception e) {
                    LOGGER.log(Level.FINE, "Local email override not readable", e);
                }
            }
        }
    }

    private static String getHost() {
        String val = System.getenv("GH_SMTP_HOST");
        if (val == null || val.isBlank()) val = configProps.getProperty("mail.smtp.host", DEFAULT_HOST);
        return val.trim();
    }

    private static int getPort() {
        String val = System.getenv("GH_SMTP_PORT");
        if (val == null || val.isBlank()) val = configProps.getProperty("mail.smtp.port", String.valueOf(DEFAULT_PORT));
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return DEFAULT_PORT;
        }
    }

    private static String getUsername() {

        String val = System.getenv("SMTP_USERNAME");
        if (val == null || val.isBlank()) val = System.getenv("GH_SMTP_USER");

        if (val == null || val.isBlank()) val = System.getProperty("smtp.username");

        if (val == null || val.isBlank()) val = configProps.getProperty("mail.smtp.username");
        if (val == null || val.isBlank()) val = configProps.getProperty("smtp.username");
        return (val != null && !val.isBlank()) ? val.trim() : null;
    }

    private static String getPassword() {

        String val = System.getenv("SMTP_PASSWORD");
        if (val == null || val.isBlank()) val = System.getenv("GH_SMTP_PASSWORD");

        if (val == null || val.isBlank()) val = System.getProperty("smtp.password");

        if (val == null || val.isBlank()) val = configProps.getProperty("mail.smtp.password");
        if (val == null || val.isBlank()) val = configProps.getProperty("smtp.password");
        return (val != null && !val.isBlank()) ? val.replace(" ", "").replace("\"", "").trim() : null;
    }

    private static String getFromName() {
        String val = configProps.getProperty("mail.from.name", DEFAULT_FROM_NAME);
        return val.trim();
    }

    private static String getDeliveryProvider() {
        return configProps.getProperty("mail.provider", "smtp").trim().toLowerCase();
    }

    private static String getResendApiKey() {
        String value = System.getenv("RESEND_API_KEY");
        if (value == null || value.isBlank()) {
            value = configProps.getProperty("mail.resend.api_key");
        }
        return value == null ? null : value.trim();
    }

    private static String getResendFrom() {
        String value = configProps.getProperty("mail.resend.from");
        return value == null ? null : value.trim();
    }

    private static Session createSession(final String username, final String password,
            String host, int port, boolean implicitTls) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", String.valueOf(!implicitTls));
        props.put("mail.smtp.ssl.enable", String.valueOf(implicitTls));
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        props.put("mail.smtp.ssl.trust", host);
        // Timeout 8 giây để tránh treo lâu khi mạng offline/chặn port
        props.put("mail.smtp.connectiontimeout", "8000");
        props.put("mail.smtp.timeout", "8000");
        props.put("mail.smtp.writetimeout", "8000");

        return Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    public static void sendHtmlEmail(String toEmail, String subject, String htmlBody)
            throws MessagingException, UnsupportedEncodingException {
        if ("resend".equals(getDeliveryProvider())) {
            sendWithResend(toEmail, subject, htmlBody);
            return;
        }
        if (!"smtp".equals(getDeliveryProvider())) {
            throw new MessagingException("Unsupported mail.provider configuration.");
        }

        String username = getUsername();
        String password = getPassword();

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            LOGGER.severe("[EmailUtil] Chưa tìm thấy tài khoản SMTP_USERNAME / SMTP_PASSWORD trong env hoặc email.properties.");
            throw new MessagingException("Chưa cấu hình tài khoản gửi email (SMTP). Vui lòng điền vào email.properties hoặc set biến môi trường.");
        }

        String host = getHost();
        int port = getPort();
        try {
            sendHtmlEmail(username, password, host, port, false, toEmail, subject, htmlBody);
        } catch (MessagingException exception) {
            if (!shouldRetryWithGmailTls(host, port, exception)) {
                throw exception;
            }
            LOGGER.info("[EmailUtil] SMTP port 587 is unavailable; retrying Gmail through TLS port 465.");
            sendHtmlEmail(username, password, host, 465, true, toEmail, subject, htmlBody);
        }
    }

    private static void sendHtmlEmail(String username, String password, String host, int port,
            boolean implicitTls, String toEmail, String subject, String htmlBody)
            throws MessagingException, UnsupportedEncodingException {
        Session session = createSession(username, password, host, port, implicitTls);
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(username, getFromName(), "UTF-8"));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        message.setSubject(subject, "UTF-8");

        MimeBodyPart htmlPart = new MimeBodyPart();
        htmlPart.setContent(htmlBody, "text/html; charset=UTF-8");
        htmlPart.setHeader("Content-Transfer-Encoding", "base64");

        MimeMultipart multipart = new MimeMultipart("alternative");
        multipart.addBodyPart(htmlPart);
        message.setContent(multipart);

        Transport.send(message);
    }

    private static void sendWithResend(String toEmail, String subject, String htmlBody)
            throws MessagingException {
        String apiKey = getResendApiKey();
        String from = getResendFrom();
        if (apiKey == null || apiKey.isBlank() || from == null || from.isBlank()) {
            throw new MessagingException("Resend requires mail.resend.api_key and mail.resend.from in email.local.properties.");
        }

        String body = "{\"from\":\"" + escapeJson(from) + "\",\"to\":[\""
                + escapeJson(toEmail) + "\"],\"subject\":\"" + escapeJson(subject)
                + "\",\"html\":\"" + escapeJson(htmlBody) + "\"}";
        HttpRequest request = HttpRequest.newBuilder(URI.create(RESEND_ENDPOINT))
                .timeout(Duration.ofSeconds(12))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();
        try {
            HttpResponse<Void> response = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(8))
                    .build()
                    .send(request, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new MessagingException("Email delivery API rejected the request (HTTP "
                        + response.statusCode() + ").");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new MessagingException("Email delivery API was interrupted.", exception);
        } catch (Exception exception) {
            if (exception instanceof MessagingException) {
                throw (MessagingException) exception;
            }
            throw new MessagingException("Email delivery API is unavailable.", exception);
        }
    }

    private static String escapeJson(String value) {
        StringBuilder escaped = new StringBuilder(value.length() + 16);
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            switch (character) {
                case '"': escaped.append("\\\""); break;
                case '\\': escaped.append("\\\\"); break;
                case '\b': escaped.append("\\b"); break;
                case '\f': escaped.append("\\f"); break;
                case '\n': escaped.append("\\n"); break;
                case '\r': escaped.append("\\r"); break;
                case '\t': escaped.append("\\t"); break;
                default:
                    if (character < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
            }
        }
        return escaped.toString();
    }

    private static boolean shouldRetryWithGmailTls(String host, int port, MessagingException exception) {
        if (!"smtp.gmail.com".equalsIgnoreCase(host) || port != DEFAULT_PORT) {
            return false;
        }
        String message = exception.getMessage();
        if (message == null) {
            return false;
        }
        String normalized = message.toLowerCase();
        return normalized.contains("could not connect")
                || normalized.contains("connection timed out")
                || normalized.contains("connection refused");
    }

    public static void sendVerificationLinkEmail(String toEmail, String toName, String token, String baseUrl)
            throws MessagingException, UnsupportedEncodingException {
        sendVerificationLinkEmail(toEmail, toName, token, baseUrl, null);
    }

    public static void sendVerificationLinkEmail(String toEmail, String toName, String token,
                                                String baseUrl, String continueTo)
            throws MessagingException, UnsupportedEncodingException {
        String link = baseUrl + "/auth/verify-email?token=" + token;
        if (continueTo != null && !continueTo.isBlank()) {
            link += "&continue=" + URLEncoder.encode(continueTo, StandardCharsets.UTF_8);
        }
        String htmlBody = buildVerificationLinkEmailHtml(toName, link.replace("&", "&amp;"));

        try {
            sendHtmlEmail(toEmail, "Vui lòng xác thực tài khoản - The Grand Haven", htmlBody);
            LOGGER.info("[EmailUtil] Verification link email sent");
        } catch (Exception e) {
            logFallbackLink("verification", link);
            throw e;
        }
    }

    private static String buildVerificationLinkEmailHtml(String name, String link) {
        return "<!DOCTYPE html><html><head>"
             + "<meta charset=\"UTF-8\">"
             + "<meta http-equiv=\"Content-Type\" content=\"text/html; charset=UTF-8\">"
             + "</head>"
             + "<body style=\"font-family:'Times New Roman',Times,serif;background:#F6F3EC;margin:0;padding:0\">"
             + "<div style=\"max-width:560px;margin:40px auto;background:#ffffff;border-radius:4px;overflow:hidden\">"
             + "<div style=\"background:#716C50;padding:32px;text-align:center\">"
             + "<h1 style=\"color:#ffffff;margin:0;font-size:22px;letter-spacing:3px;font-family:'Times New Roman',Times,serif;font-weight:600\">THE GRAND HAVEN</h1>"
             + "<p style=\"color:#D6D0BC;margin:6px 0 0;font-size:13px;letter-spacing:1px\">Private Island Retreat</p>"
             + "</div>"
             + "<div style=\"padding:40px;text-align:center\">"
             + "<p style=\"color:#1B211D;font-size:17px;margin-bottom:8px;font-family:'Times New Roman',Times,serif\">Dear " + escapeHtml(name) + ",</p>"
             + "<p style=\"color:#8C897F;font-size:15px;line-height:1.8;font-family:'Times New Roman',Times,serif\">"
             + "Cảm ơn bạn đã đăng ký tài khoản.<br>"
             + "Vui lòng bấm vào nút bên dưới để xác thực:"
             + "</p>"
             + "<table width=\"100%\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\" role=\"presentation\">"
             + "<tr><td align=\"center\" style=\"padding:24px 0\">"
             + "<a href=\"" + link + "\" target=\"_blank\""
             + " style=\"display:inline-block;background-color:#716C50;color:#ffffff;"
             + "text-decoration:none;padding:16px 40px;border-radius:4px;"
             + "font-family:'Times New Roman',Times,serif;font-size:15px;font-weight:bold;letter-spacing:2px\""
             + " bgcolor=\"#716C50\">"
             + "XÁC THỰC TÀI KHOẢN"
             + "</a>"
             + "</td></tr></table>"
             + "<p style=\"color:#8C897F;font-size:13px;margin-top:8px;line-height:1.8;font-family:'Times New Roman',Times,serif\">"
             + "Link này sẽ hết hạn sau <strong style=\"color:#716C50\">16 phút</strong>.<br>"
             + "Nếu bạn không tạo tài khoản, xin vui lòng bỏ qua email này."
             + "</p>"
             + "</div>"
             + "<div style=\"background:#1B211D;padding:20px;text-align:center;color:#A89E87;font-size:12px;font-family:'Times New Roman',Times,serif\">"
             + "&copy; 2026 The Grand Haven &middot; <a href=\"mailto:stay@thegrandhaven.com\" style=\"color:#A89E87;text-decoration:none\">stay@thegrandhaven.com</a>"
             + "</div>"
             + "</div></body></html>";
    }

    private static void logFallbackLink(String kind, String link) {
        if (Boolean.getBoolean("grandhaven.devLinks")) {
            LOGGER.log(Level.WARNING, "[EmailUtil] DEV ONLY - {0} link (email not sent): {1}", new Object[]{kind, link});
        } else {
            LOGGER.log(Level.WARNING, "[EmailUtil] The {0} email could not be sent", kind);
        }
    }

    public static void sendPasswordResetEmail(String toEmail, String toName, String token, String baseUrl)
            throws MessagingException, UnsupportedEncodingException {
        String link = baseUrl + "/auth/reset-password?token=" + token;
        String htmlBody = buildPasswordResetEmailHtml(toName, link);

        try {
            sendHtmlEmail(toEmail, "Đặt lại mật khẩu - The Grand Haven", htmlBody);
            LOGGER.info("[EmailUtil] Password reset email sent");
        } catch (Exception e) {
            logFallbackLink("password reset", link);
            throw e;
        }
    }

    private static String buildPasswordResetEmailHtml(String name, String link) {
        return "<!DOCTYPE html><html><head>"
             + "<meta charset=\"UTF-8\">"
             + "<meta http-equiv=\"Content-Type\" content=\"text/html; charset=UTF-8\">"
             + "</head>"
             + "<body style=\"font-family:'Times New Roman',Times,serif;background:#F6F3EC;margin:0;padding:0\">"
             + "<div style=\"max-width:560px;margin:40px auto;background:#ffffff;border-radius:4px;overflow:hidden\">"
             + "<div style=\"background:#716C50;padding:32px;text-align:center\">"
             + "<h1 style=\"color:#ffffff;margin:0;font-size:22px;letter-spacing:3px;font-family:'Times New Roman',Times,serif;font-weight:600\">THE GRAND HAVEN</h1>"
             + "<p style=\"color:#D6D0BC;margin:6px 0 0;font-size:13px;letter-spacing:1px\">Private Island Retreat</p>"
             + "</div>"
             + "<div style=\"padding:40px;text-align:center\">"
             + "<p style=\"color:#1B211D;font-size:17px;margin-bottom:8px;font-family:'Times New Roman',Times,serif\">Dear " + escapeHtml(name) + ",</p>"
             + "<p style=\"color:#8C897F;font-size:15px;line-height:1.8;font-family:'Times New Roman',Times,serif\">"
             + "Chúng tôi nhận được yêu cầu đặt lại mật khẩu.<br>"
             + "Bấm vào nút bên dưới để tiếp tục:"
             + "</p>"
             + "<table width=\"100%\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\" role=\"presentation\">"
             + "<tr><td align=\"center\" style=\"padding:24px 0\">"
             + "<a href=\"" + link + "\" target=\"_blank\""
             + " style=\"display:inline-block;background-color:#716C50;color:#ffffff;"
             + "text-decoration:none;padding:16px 40px;border-radius:4px;"
             + "font-family:'Times New Roman',Times,serif;font-size:15px;font-weight:bold;letter-spacing:2px\""
             + " bgcolor=\"#716C50\">"
             + "ĐẶT LẠI MẬT KHẨU"
             + "</a>"
             + "</td></tr></table>"
             + "<p style=\"color:#8C897F;font-size:13px;margin-top:8px;line-height:1.8;font-family:'Times New Roman',Times,serif\">"
             + "Link này sẽ hết hạn sau <strong style=\"color:#716C50\">16 phút</strong>.<br>"
             + "Nếu bạn không yêu cầu, xin bỏ qua email này."
             + "</p>"
             + "</div>"
             + "<div style=\"background:#1B211D;padding:20px;text-align:center;color:#A89E87;font-size:12px;font-family:'Times New Roman',Times,serif\">"
             + "&copy; 2026 The Grand Haven &middot; <a href=\"mailto:stay@thegrandhaven.com\" style=\"color:#A89E87;text-decoration:none\">stay@thegrandhaven.com</a>"
             + "</div>"
             + "</div></body></html>";
    }

    private static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static void sendCheckoutEmail(String toEmail, int bookingId, String baseUrl)
            throws MessagingException, UnsupportedEncodingException {
        String link = baseUrl.replaceAll("/+$", "") + "/guest/reviews/new?bookingId=" + bookingId;
        sendHtmlEmail(toEmail, "Xác nhận trả phòng - The Grand Haven",
                "<p>Kỳ nghỉ của quý khách đã hoàn tất trả phòng.</p><p>Mã đặt phòng: "
                + bookingId + "</p><p><a href=\"" + escapeHtml(link).replace("\"", "&quot;")
                + "\">Đăng nhập và đánh giá kỳ nghỉ</a></p>");
    }
}
