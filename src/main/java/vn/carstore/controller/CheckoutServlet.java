package vn.carstore.controller;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import vn.carstore.dao.*;
import vn.carstore.model.CustomerSession;

import java.io.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Map;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
    private final VehicleCatalogDao vehicles=new VehicleCatalogDao(); private final OnlineOrderDao orders=new OnlineOrderDao();
    protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{show(req,resp);}
    protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        req.setCharacterEncoding("UTF-8");
        try{
            int vehicleId=Integer.parseInt(req.getParameter("vehicleId")),quantity=Integer.parseInt(req.getParameter("quantity"));
            if(quantity<1)throw new IllegalArgumentException(); CustomerSession user=(CustomerSession)req.getSession().getAttribute("customerUser");
            String type=value(req,"purchaseType"); BigDecimal down="INSTALLMENT".equals(type)?new BigDecimal(value(req,"downPayment")):null;
            int months="INSTALLMENT".equals(type)?Integer.parseInt(value(req,"installmentMonths")):0;
            LocalDateTime delivery=LocalDateTime.parse(value(req,"deliveryScheduledAt"));
            String code=orders.create(user.customerId(),Map.of(vehicleId,quantity),value(req,"note"),type,down,months,delivery,value(req,"deliveryAddress"));
            resp.sendRedirect(req.getContextPath()+"/my-orders?created="+code);
        }catch(IllegalArgumentException|java.time.DateTimeException|SQLException e){req.setAttribute("error",e instanceof SQLException?e.getMessage():"Thông tin đặt xe, trả góp hoặc lịch giao chưa hợp lệ.");show(req,resp);}
    }
    private void show(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{try{var car=vehicles.findById(Integer.parseInt(req.getParameter("vehicleId")));if(car.isEmpty()){resp.sendError(404);return;}req.setAttribute("car",car.get());req.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(req,resp);}catch(SQLException|NumberFormatException e){throw new ServletException(e);}}
    private String value(HttpServletRequest req,String name){return req.getParameter(name)==null?"":req.getParameter(name).trim();}
}
