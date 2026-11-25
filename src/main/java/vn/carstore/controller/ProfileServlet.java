package vn.carstore.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.carstore.dao.CustomerAccountDao;
import vn.carstore.model.CustomerSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private final CustomerAccountDao dao = new CustomerAccountDao();

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException { show(req, resp); }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        CustomerSession user = (CustomerSession) req.getSession().getAttribute("customerUser");
        String action = value(req, "action");
        try {
            if ("password".equals(action)) {
                String current = value(req, "currentPassword"), password = value(req, "newPassword"), confirm = value(req, "confirmPassword");
                if (password.length() < 6) throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự.");
                if (!password.equals(confirm)) throw new IllegalArgumentException("Xác nhận mật khẩu không khớp.");
                if (!dao.changePassword(user.accountId(), current, password)) throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
                resp.sendRedirect(req.getContextPath() + "/profile?changed=password"); return;
            }
            String name = value(req, "fullName"), phone = value(req, "phone"), email = value(req, "email").toLowerCase(), address = value(req, "address");
            if (name.isBlank() || !phone.matches("^[0-9+][0-9 .-]{7,18}$") || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
                throw new IllegalArgumentException("Họ tên, số điện thoại hoặc email chưa hợp lệ.");
            req.getSession().setAttribute("customerUser", dao.updateProfile(user.accountId(), name, phone, email, address));
            resp.sendRedirect(req.getContextPath() + "/profile?changed=profile");
        } catch (IllegalArgumentException | SQLException e) {
            req.setAttribute("error", e.getMessage()); show(req, resp);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            CustomerSession user = (CustomerSession) req.getSession().getAttribute("customerUser");
            req.setAttribute("profile", dao.findProfile(user.accountId()));
            req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, resp);
        } catch (SQLException e) { throw new ServletException(e); }
    }

    private String value(HttpServletRequest req, String name) { return req.getParameter(name) == null ? "" : req.getParameter(name).trim(); }
}
