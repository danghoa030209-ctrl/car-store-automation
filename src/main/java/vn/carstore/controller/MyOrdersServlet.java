package vn.carstore.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import vn.carstore.config.PaymentConfig;
import vn.carstore.dao.OnlineOrderDao;
import vn.carstore.model.CustomerSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/my-orders")
public class MyOrdersServlet extends HttpServlet {
    private final OnlineOrderDao dao = new OnlineOrderDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            CustomerSession user = (CustomerSession) request.getSession()
                    .getAttribute("customerUser");
            request.setAttribute("orders", dao.findByCustomer(user.customerId()));
            request.setAttribute("qrConfigured", PaymentConfig.qrConfigured());
            request.setAttribute("bankCode", PaymentConfig.bankCode());
            request.setAttribute("bankAccount", PaymentConfig.accountNumber());
            request.setAttribute("bankAccountName", PaymentConfig.accountName());
            request.getRequestDispatcher("/WEB-INF/views/my-orders.jsp")
                    .forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException(
                    "Hãy chạy database/07-add-payments.sql, "
                    + "10-support-online-orders.sql và "
                    + "13-add-installments-facebook-login.sql trước.",
                    exception);
        }
    }
}
