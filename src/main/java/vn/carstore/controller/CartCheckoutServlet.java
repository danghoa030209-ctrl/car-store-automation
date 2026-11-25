package vn.carstore.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.carstore.dao.OnlineOrderDao;
import vn.carstore.model.CustomerSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Map;

@WebServlet("/cart/checkout")
public class CartCheckoutServlet extends HttpServlet {
    private final OnlineOrderDao dao = new OnlineOrderDao();
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8"); CustomerSession user=(CustomerSession)req.getSession().getAttribute("customerUser");
        try {
            Map<Integer,Integer> cart = CartServlet.cart(req);
            String type = req.getParameter("purchaseType");
            BigDecimal down = "INSTALLMENT".equals(type) ? new BigDecimal(req.getParameter("downPayment")) : null;
            int months = "INSTALLMENT".equals(type) ? Integer.parseInt(req.getParameter("installmentMonths")) : 0;
            LocalDateTime delivery=LocalDateTime.parse(req.getParameter("deliveryScheduledAt"));
            String code=dao.create(user.customerId(),Map.copyOf(cart),req.getParameter("note"),type,down,months,delivery,req.getParameter("deliveryAddress"));
            cart.clear(); req.getSession().setAttribute("cartCount", 0);
            resp.sendRedirect(req.getContextPath()+"/my-orders?created="+code);
        } catch (IllegalArgumentException|java.time.DateTimeException|SQLException e) { req.getSession().setAttribute("cartError", e.getMessage()==null?"Thông tin trả góp hoặc lịch giao không hợp lệ.":e.getMessage()); resp.sendRedirect(req.getContextPath()+"/cart"); }
    }
}
