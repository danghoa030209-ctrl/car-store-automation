package vn.carstore.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import vn.carstore.dao.PasswordResetDao;
import vn.carstore.security.PasswordResetTokens;
import vn.carstore.service.PasswordResetMailService;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(ForgotPasswordServlet.class.getName());
    private static final String GENERIC_MESSAGE =
            "Nếu email tồn tại trong hệ thống, Car Store đã gửi liên kết đặt lại mật khẩu.";
    private final PasswordResetDao dao = new PasswordResetDao();
    private final PasswordResetMailService mailService = new PasswordResetMailService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("mailConfigured", mailService.configured());
        request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String email = value(request, "email").toLowerCase();
        request.setAttribute("submittedEmail", email);

        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            request.setAttribute("error", "Bạn hãy nhập một địa chỉ email hợp lệ.");
            doGet(request, response);
            return;
        }
        if (!mailService.configured()) {
            request.setAttribute("error",
                    "Chưa cấu hình SMTP. Hãy tạo mail.properties từ file mail.properties.example.");
            doGet(request, response);
            return;
        }

        Long lastRequest = (Long) request.getSession().getAttribute("passwordResetRequestedAt");
        long now = System.currentTimeMillis();
        if (lastRequest != null && now - lastRequest < 60_000) {
            request.setAttribute("success", GENERIC_MESSAGE);
            doGet(request, response);
            return;
        }
        request.getSession().setAttribute("passwordResetRequestedAt", now);

        String rawToken = PasswordResetTokens.create();
        String tokenHash = PasswordResetTokens.hash(rawToken);
        try {
            var recipient = dao.create(email, tokenHash, LocalDateTime.now().plusMinutes(30));
            if (recipient.isPresent()) {
                String resetUrl = applicationBaseUrl(request) + "/reset-password?token="
                        + URLEncoder.encode(rawToken, StandardCharsets.UTF_8);
                mailService.sendResetLink(
                        recipient.get().email(), recipient.get().fullName(), resetUrl);
            }
            request.setAttribute("success", GENERIC_MESSAGE);
            request.removeAttribute("submittedEmail");
            doGet(request, response);
        } catch (SQLException e) {
            throw new ServletException(
                    "Hãy chạy database/19-add-password-reset-tokens.sql trước.", e);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Không thể gửi email đặt lại mật khẩu.", e);
            request.setAttribute("error",
                    "Chưa gửi được email. Hãy kiểm tra cấu hình SMTP rồi thử lại.");
            doGet(request, response);
        }
    }

    private String applicationBaseUrl(HttpServletRequest request) {
        String configured = mailService.configuredBaseUrl();
        if (!configured.isBlank()) {
            return configured;
        }

        String forwardedProtocol = firstHeaderValue(request.getHeader("X-Forwarded-Proto"));
        String scheme = "https".equalsIgnoreCase(forwardedProtocol)
                ? "https" : (request.isSecure() ? "https" : "http");
        String host = request.getServerName();
        int port = request.getServerPort();
        boolean defaultPort = ("http".equals(scheme) && port == 80)
                || ("https".equals(scheme) && port == 443);
        return scheme + "://" + host + (defaultPort ? "" : ":" + port)
                + request.getContextPath();
    }

    private String firstHeaderValue(String header) {
        return header == null ? "" : header.split(",", 2)[0].trim();
    }

    private String value(HttpServletRequest request, String name) {
        String result = request.getParameter(name);
        return result == null ? "" : result.trim();
    }
}
