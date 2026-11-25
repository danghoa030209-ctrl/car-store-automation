package vn.carstore.service;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class PasswordResetMailService {
    private final Properties config = new Properties();

    public PasswordResetMailService() {
        try (InputStream input = PasswordResetMailService.class.getClassLoader()
                .getResourceAsStream("mail.properties")) {
            if (input != null) {
                config.load(input);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Không thể đọc mail.properties.", e);
        }
        overrideFromEnvironment("mail.smtp.host", "CAR_STORE_SMTP_HOST");
        overrideFromEnvironment("mail.smtp.port", "CAR_STORE_SMTP_PORT");
        overrideFromEnvironment("mail.smtp.auth", "CAR_STORE_SMTP_AUTH");
        overrideFromEnvironment("mail.smtp.starttls.enable", "CAR_STORE_SMTP_STARTTLS");
        overrideFromEnvironment("mail.smtp.ssl.enable", "CAR_STORE_SMTP_SSL");
        overrideFromEnvironment("mail.username", "CAR_STORE_SMTP_USERNAME");
        overrideFromEnvironment("mail.password", "CAR_STORE_SMTP_PASSWORD");
        overrideFromEnvironment("mail.from", "CAR_STORE_MAIL_FROM");
        overrideFromEnvironment("mail.from.name", "CAR_STORE_MAIL_FROM_NAME");
        overrideFromEnvironment("app.base-url", "CAR_STORE_BASE_URL");
    }

    public boolean configured() {
        if (value("mail.smtp.host").isBlank() || value("mail.from").isBlank()) {
            return false;
        }
        return !Boolean.parseBoolean(valueOrDefault("mail.smtp.auth", "true"))
                || (!value("mail.username").isBlank() && !value("mail.password").isBlank());
    }

    public String configuredBaseUrl() {
        String baseUrl = value("app.base-url");
        while (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl;
    }

    public void sendResetLink(String recipientEmail, String fullName, String resetUrl) throws Exception {
        if (!configured()) {
            throw new IllegalStateException("SMTP chưa được cấu hình.");
        }

        Properties mail = new Properties();
        mail.setProperty("mail.smtp.host", value("mail.smtp.host"));
        mail.setProperty("mail.smtp.port", valueOrDefault("mail.smtp.port", "587"));
        mail.setProperty("mail.smtp.auth", valueOrDefault("mail.smtp.auth", "true"));
        mail.setProperty("mail.smtp.starttls.enable",
                valueOrDefault("mail.smtp.starttls.enable", "true"));
        mail.setProperty("mail.smtp.ssl.enable", valueOrDefault("mail.smtp.ssl.enable", "false"));
        mail.setProperty("mail.smtp.connectiontimeout", "10000");
        mail.setProperty("mail.smtp.timeout", "10000");
        mail.setProperty("mail.smtp.writetimeout", "10000");

        boolean authenticate = Boolean.parseBoolean(mail.getProperty("mail.smtp.auth"));
        Session session = Session.getInstance(mail, authenticate ? new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(value("mail.username"), value("mail.password"));
            }
        } : null);

        String safeName = escapeHtml(fullName == null || fullName.isBlank() ? "bạn" : fullName);
        String safeUrl = escapeHtml(resetUrl);
        String html = """
                <!doctype html><html lang="vi"><body style="font-family:Arial,sans-serif;color:#14191f">
                <div style="max-width:560px;margin:auto;border-top:5px solid #ed1c24;padding:28px;background:#f7f7f4">
                  <p style="color:#ed1c24;font-weight:bold;letter-spacing:2px">CAR STORE · DRIVER ID</p>
                  <h1>Đặt lại mật khẩu</h1>
                  <p>Xin chào %s,</p>
                  <p>Car Store nhận được yêu cầu đặt lại mật khẩu cho tài khoản của bạn.</p>
                  <p><a href="%s" style="display:inline-block;padding:14px 22px;color:white;background:#ed1c24;text-decoration:none;font-weight:bold">ĐẶT MẬT KHẨU MỚI →</a></p>
                  <p>Liên kết có hiệu lực trong <b>30 phút</b> và chỉ dùng được một lần.</p>
                  <p style="color:#707985;font-size:13px">Nếu bạn không yêu cầu, hãy bỏ qua email này. Mật khẩu hiện tại vẫn được giữ nguyên.</p>
                </div></body></html>
                """.formatted(safeName, safeUrl);

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(
                value("mail.from"), valueOrDefault("mail.from.name", "Car Store"),
                StandardCharsets.UTF_8.name()));
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(recipientEmail));
        message.setSubject("Đặt lại mật khẩu Car Store", StandardCharsets.UTF_8.name());
        message.setContent(html, "text/html; charset=UTF-8");
        Transport.send(message);
    }

    private void overrideFromEnvironment(String property, String environmentName) {
        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            config.setProperty(property, environmentValue.trim());
        }
    }

    private String value(String key) {
        return config.getProperty(key, "").trim();
    }

    private String valueOrDefault(String key, String defaultValue) {
        String result = value(key);
        return result.isBlank() ? defaultValue : result;
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
