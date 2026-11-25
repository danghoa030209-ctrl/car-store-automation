package vn.carstore.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.carstore.dao.VehicleCatalogDao;
import vn.carstore.model.CartLine;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    private final VehicleCatalogDao vehicles = new VehicleCatalogDao();

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<CartLine> lines = new ArrayList<>(); BigDecimal total = BigDecimal.ZERO;
            for (var item : cart(req).entrySet()) {
                var vehicle = vehicles.findById(item.getKey());
                if (vehicle.isPresent()) { CartLine line = new CartLine(vehicle.get(), Math.min(item.getValue(), vehicle.get().getQuantity())); lines.add(line); total = total.add(line.getLineTotal()); }
            }
            req.setAttribute("lines", lines); req.setAttribute("cartTotal", total);
            req.getRequestDispatcher("/WEB-INF/views/cart.jsp").forward(req, resp);
        } catch (SQLException e) { throw new ServletException(e); }
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = value(req, "action"); int vehicleId;
        try { vehicleId = Integer.parseInt(value(req, "vehicleId")); } catch (NumberFormatException e) { resp.sendError(400); return; }
        Map<Integer,Integer> cart = cart(req);
        if ("remove".equals(action)) cart.remove(vehicleId);
        else {
            int quantity;
            try { quantity = Math.max(1, Integer.parseInt(value(req, "quantity"))); } catch (NumberFormatException e) { quantity = 1; }
            if ("update".equals(action)) cart.put(vehicleId, quantity); else cart.merge(vehicleId, quantity, Integer::sum);
        }
        req.getSession().setAttribute("cartCount", cart.values().stream().mapToInt(Integer::intValue).sum());
        resp.sendRedirect(req.getContextPath() + ("add".equals(action) ? "/cart?added=1" : "/cart"));
    }

    @SuppressWarnings("unchecked")
    static Map<Integer,Integer> cart(HttpServletRequest req) {
        HttpSession session = req.getSession(); Object existing = session.getAttribute("cart");
        if (existing instanceof Map<?,?>) return (Map<Integer,Integer>) existing;
        Map<Integer,Integer> cart = new LinkedHashMap<>(); session.setAttribute("cart", cart); return cart;
    }

    private String value(HttpServletRequest req, String name) { return req.getParameter(name) == null ? "" : req.getParameter(name).trim(); }
}
