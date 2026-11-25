package vn.carstore.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import vn.carstore.dao.CustomerInvoiceDao;
import vn.carstore.model.CustomerSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/my-orders/invoice")
public class CustomerInvoiceServlet extends HttpServlet {
    private final CustomerInvoiceDao dao = new CustomerInvoiceDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        CustomerSession customer = (CustomerSession) request.getSession()
                .getAttribute("customerUser");
        String orderCode = request.getParameter("orderCode");
        if (orderCode == null || orderCode.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            var invoice = dao.find(customer.customerId(), orderCode.trim());
            if (invoice.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (invoice.get().paidAmount().signum() <= 0) {
                response.sendError(HttpServletResponse.SC_CONFLICT,
                        "Hóa đơn chỉ được tạo sau khi showroom xác nhận thanh toán.");
                return;
            }
            request.setAttribute("invoice", invoice.get());
            request.getRequestDispatcher("/WEB-INF/views/invoice.jsp")
                    .forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException("Không thể tải hóa đơn.", exception);
        }
    }
}
