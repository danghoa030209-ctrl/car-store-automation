package vn.carstore.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import vn.carstore.dao.CarPurchaseRequestDao;
import vn.carstore.model.CustomerSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDateTime;

@WebServlet("/sell-car")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class SellCarServlet extends HttpServlet {
    private final CarPurchaseRequestDao dao = new CarPurchaseRequestDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showPage(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        CustomerSession customer =
                (CustomerSession) request.getSession().getAttribute("customerUser");
        String uploadedImage = null;
        try {
            String action = request.getParameter("action");
            if ("cancel".equals(action)) {
                dao.cancel(customer.customerId(), Integer.parseInt(request.getParameter("id")));
                response.sendRedirect(request.getContextPath() + "/sell-car?cancelled=1");
                return;
            }
            if ("accept-offer".equals(action) || "reject-offer".equals(action)) {
                dao.respondToOffer(
                        customer.customerId(),
                        Integer.parseInt(request.getParameter("id")),
                        "accept-offer".equals(action));
                response.sendRedirect(request.getContextPath() + "/sell-car?responded=1");
                return;
            }
            Part imageFile = request.getPart("imageFile");
            uploadedImage = CarPurchaseImageServlet.saveImage(imageFile);
            String code = dao.create(
                    customer.customerId(),
                    request.getParameter("brandName"),
                    request.getParameter("modelName"),
                    Integer.parseInt(request.getParameter("modelYear")),
                    request.getParameter("licensePlate"),
                    request.getParameter("color"),
                    Integer.parseInt(request.getParameter("mileageKm")),
                    request.getParameter("conditionDescription"),
                    new BigDecimal(request.getParameter("expectedPrice")),
                    uploadedImage,
                    request.getParameter("contactPhone"),
                    request.getParameter("inspectionAddress"),
                    parseDateTime(request.getParameter("preferredInspectionAt")));
            response.sendRedirect(request.getContextPath()
                    + "/sell-car?created=" + URLEncoder.encode(code, StandardCharsets.UTF_8));
        } catch (SQLException | IllegalArgumentException exception) {
            CarPurchaseImageServlet.deleteImage(uploadedImage);
            request.setAttribute("error", exception.getMessage() == null
                    ? "Thông tin xe chưa hợp lệ." : exception.getMessage());
            showPage(request, response);
        } catch (ServletException exception) {
            CarPurchaseImageServlet.deleteImage(uploadedImage);
            request.setAttribute("error",
                    "Không tải được ảnh. Ảnh phải nhỏ hơn 5 MB.");
            showPage(request, response);
        }
    }

    private void showPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        CustomerSession customer =
                (CustomerSession) request.getSession().getAttribute("customerUser");
        try {
            request.setAttribute("requests", dao.findByCustomer(customer.customerId()));
            request.getRequestDispatcher("/WEB-INF/views/sell-car.jsp")
                    .forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException(
                    "Hãy chạy database/18-add-car-purchase-requests.sql trước.",
                    exception);
        }
    }

    private LocalDateTime parseDateTime(String value) {
        return value == null || value.isBlank() ? null : LocalDateTime.parse(value);
    }
}
