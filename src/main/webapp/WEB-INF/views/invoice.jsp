<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Hóa đơn ${invoice.orderCode()}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/invoice.css?v=20260809print2">
</head>
<body>
<div class="invoice-toolbar">
    <a href="${pageContext.request.contextPath}/my-orders">← Quay lại đơn hàng</a>
    <button type="button" onclick="window.print()">In hóa đơn / Lưu PDF</button>
</div>
<main class="invoice-sheet">
    <header class="invoice-head">
        <div class="invoice-brand"><span>CB</span><div><strong>CAR BUSINESS</strong><small>RACING SHOWROOM</small></div></div>
        <div class="invoice-title"><small>SALES INVOICE</small><h1>HÓA ĐƠN BÁN HÀNG</h1><p>Mã: <strong>${invoice.orderCode()}</strong></p></div>
    </header>

    <section class="invoice-meta">
        <div><small>Khách hàng</small><strong>${invoice.customerName()}</strong><span>${invoice.phone()}</span><span>${invoice.email()}</span><span>${invoice.address()}</span></div>
        <div><small>Ngày lập đơn</small><strong>${invoice.createdAt()}</strong><small>Trạng thái đơn</small><strong>${invoice.orderStatus()}</strong><small>Thanh toán</small><strong>${invoice.paymentStatus()}</strong></div>
    </section>

    <table class="invoice-items">
        <thead><tr><th>STT</th><th>Xe</th><th>Số lượng</th><th>Đơn giá</th><th>Thành tiền</th></tr></thead>
        <tbody>
        <c:forEach items="${invoice.items()}" var="item" varStatus="loop">
            <tr><td>${loop.index+1}</td><td><strong>${item.vehicleName()}</strong></td><td>${item.quantity()}</td><td><fmt:formatNumber value="${item.unitPrice()}" pattern="#,##0"/> ₫</td><td><fmt:formatNumber value="${item.lineTotal()}" pattern="#,##0"/> ₫</td></tr>
        </c:forEach>
        </tbody>
    </table>

    <section class="invoice-summary">
        <div class="payment-history">
            <h2>Giao dịch đã xác nhận</h2>
            <c:forEach items="${invoice.payments()}" var="payment">
                <article><div><strong>${payment.paymentCode()}</strong><small>${payment.paidAt()}</small></div><span>${payment.method()}</span><b><fmt:formatNumber value="${payment.amount()}" pattern="#,##0"/> ₫</b></article>
            </c:forEach>
            <c:if test="${empty invoice.payments()}"><p>Chưa có giao dịch nào được showroom xác nhận.</p></c:if>
        </div>
        <div class="invoice-totals">
            <p><span>Tổng giá trị</span><strong><fmt:formatNumber value="${invoice.totalAmount()}" pattern="#,##0"/> ₫</strong></p>
            <p><span>Đã thanh toán</span><strong><fmt:formatNumber value="${invoice.paidAmount()}" pattern="#,##0"/> ₫</strong></p>
            <p class="remaining"><span>Còn lại</span><strong><fmt:formatNumber value="${invoice.remainingAmount()}" pattern="#,##0"/> ₫</strong></p>
        </div>
    </section>

    <footer class="invoice-footer">
        <div><span></span><strong>Khách hàng</strong><small>Ký và ghi rõ họ tên</small></div>
        <p>Hóa đơn được tạo từ hệ thống Car Business. Chỉ các giao dịch đã được showroom xác nhận mới được tính vào số tiền đã thanh toán.</p>
        <div><span></span><strong>Showroom</strong><small>Ký và đóng dấu</small></div>
    </footer>
</main>
</body>
</html>
