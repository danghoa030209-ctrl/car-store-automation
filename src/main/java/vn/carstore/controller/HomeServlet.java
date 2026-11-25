package vn.carstore.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import vn.carstore.dao.VehicleCatalogDao;
import vn.carstore.model.StoreVehicle;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

@WebServlet(urlPatterns = {"", "/home", "/cars"})
public class HomeServlet extends HttpServlet {
    private final VehicleCatalogDao dao = new VehicleCatalogDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String q = value(request, "q");
        String condition = value(request, "condition");
        String brand = value(request, "brand");
        String source = value(request, "source");
        String sort = value(request, "sort");
        String vehicleGroup = value(request, "vehicleGroup");
        String vehicleCategory = value(request, "vehicleCategory");
        if (vehicleCategory.matches("CAR_GAS|CAR_ELECTRIC")) vehicleGroup = "FOUR_WHEEL";
        if (vehicleCategory.matches("MOTORCYCLE|MOTORBIKE|ELECTRIC_MOTORBIKE")) vehicleGroup = "TWO_WHEEL";
        BigDecimal minPrice = decimal(request, "minPrice");
        BigDecimal maxPrice = decimal(request, "maxPrice");
        Integer minYear = integer(request, "minYear");
        Integer maxYear = integer(request, "maxYear");

        try {
            request.setAttribute("keyword", q);
            request.setAttribute("condition", condition);
            request.setAttribute("selectedBrand", brand);
            request.setAttribute("selectedSource", source);
            request.setAttribute("selectedSort", sort.isBlank() ? "newest" : sort);
            request.setAttribute("selectedVehicleGroup", vehicleGroup);
            request.setAttribute("selectedVehicleCategory", vehicleCategory);
            request.setAttribute("minPrice", minPrice);
            request.setAttribute("maxPrice", maxPrice);
            request.setAttribute("minYear", minYear);
            request.setAttribute("maxYear", maxYear);
            List<StoreVehicle> vehicles = dao.search(
                    q, condition, brand, minPrice, maxPrice, minYear, maxYear, source, sort,
                    vehicleGroup, vehicleCategory);
            request.setAttribute("vehicles", vehicles);
            request.setAttribute("fourWheelVehicles", vehicles.stream()
                    .filter(vehicle -> "FOUR_WHEEL".equals(vehicle.getVehicleGroup())).toList());
            request.setAttribute("twoWheelVehicles", vehicles.stream()
                    .filter(vehicle -> "TWO_WHEEL".equals(vehicle.getVehicleGroup())).toList());
            request.setAttribute("vehicleSuggestions", dao.suggestions());
            request.setAttribute("brands", dao.brands());
            request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException("Không thể tải danh sách xe", exception);
        }
    }

    private String value(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    private BigDecimal decimal(HttpServletRequest request, String name) {
        try {
            String value = value(request, name);
            return value.isBlank() ? null : new BigDecimal(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private Integer integer(HttpServletRequest request, String name) {
        try {
            String value = value(request, name);
            return value.isBlank() ? null : Integer.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
