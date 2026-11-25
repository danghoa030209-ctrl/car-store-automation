package vn.carstore.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import vn.carstore.dao.PasswordResetDao;
import vn.carstore.security.PasswordResetTokens;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/reset-password")
public class ResetPasswordServlet extends HttpServlet {
    private final PasswordResetDao dao = new PasswordResetDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String token = value(request, "token");
        request.setAttribute("token", token);
        try {
            request.setAttribute("validToken", PasswordResetTokens.hasValidFormat(token)
                    && dao.isValid(PasswordResetTokens.hash(token)));
            request.getRequestDispatcher("/WEB-INF/views/auth/reset-password.jsp")
                    .forward(request, response);
        } catch (SQLException e) {
            throw new ServletException(
                    "Hãy chạy database/19-add-password-reset-tokens.sql trước.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String token = value(request, "token");
        String password = value(request, "password");
        String confirmation = value(request, "confirmPassword");
        request.setAttribute("token", token);

        if (!PasswordResetTokens.hasValidFormat(token)) {
            request.setAttribute("validToken", false);
            show(request, response);
            return;
        }
        if (password.length() < 8) {
            request.setAttribute("validToken", true);
            request.setAttribute("error", "Mật khẩu mới phải có ít nhất 8 ký tự.");
            show(request, response);
            return;
        }
        if (!password.equals(confirmation)) {
            request.setAttribute("validToken", true);
            request.setAttribute("error", "Hai mật khẩu chưa trùng nhau.");
            show(request, response);
            return;
        }

        try {
            if (!dao.resetPassword(PasswordResetTokens.hash(token), password)) {
                request.setAttribute("validToken", false);
                show(request, response);
                return;
            }
            response.sendRedirect(request.getContextPath() + "/login?reset=success");
        } catch (SQLException e) {
            throw new ServletException(
                    "Hãy chạy database/19-add-password-reset-tokens.sql trước.", e);
        }
    }

    private void show(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/auth/reset-password.jsp")
                .forward(request, response);
    }

    private String value(HttpServletRequest request, String name) {
        String result = request.getParameter(name);
        return result == null ? "" : result.trim();
    }
}
