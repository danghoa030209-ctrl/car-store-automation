<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Đặt lịch lái thử ${car.brandName} ${car.modelName}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/store.css?v=20260723r4">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/booking.css?v=20260724b2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/commerce-flow.css?v=20260724c2">
</head>
<body class="booking-body">
<header class="header">
    <a class="logo" href="${pageContext.request.contextPath}/home"><span>CB</span>Car Store</a>
    <nav>
        <a href="${pageContext.request.contextPath}/home#cars">Mua xe</a>
        <a href="${pageContext.request.contextPath}/my-test-drives">Lịch của tôi</a>
    </nav>
</header>
<main class="booking">
    <a class="back" href="${pageContext.request.contextPath}/car?id=${car.id}">← Quay lại chi tiết xe</a>
    <div class="booking-grid">
        <section>
            <c:if test="${not empty car.imageUrl}">
                <div class="booking-car-photo"><img src="${car.imageUrl}" alt="${car.brandName} ${car.modelName}"></div>
            </c:if>
            <div class="booking-copy">
                <p class="eyebrow">ĐẶT LỊCH TRỰC TUYẾN</p>
                <h1>Cảm nhận<br>${car.modelName}</h1>
                <p>Chọn khung giờ phù hợp. Đội ngũ showroom sẽ liên hệ xác nhận trước khi bạn đến.</p>
            </div>
            <div class="selected-car">
                <strong>${car.brandName} ${car.modelName}</strong>
                <span>Đời ${car.modelYear} · ${car.color}</span>
            </div>
        </section>
        <form method="post" class="booking-form">
            <input type="hidden" name="vehicleId" value="${car.id}">
            <c:if test="${not empty param.success}">
                <div class="store-alert success">Đặt lịch thành công. Mã yêu cầu: <strong>${param.success}</strong></div>
            </c:if>
            <c:if test="${not empty requestScope.error}"><div class="store-alert error">${requestScope.error}</div></c:if>
            <label>Họ và tên<input name="fullName" autocomplete="name" placeholder="Nguyễn Văn A" required></label>
            <div class="checkout-form-row">
                <label>Số điện thoại<input name="phone" autocomplete="tel" placeholder="09xx xxx xxx" required></label>
                <label>Email<input name="email" type="email" autocomplete="email" placeholder="ban@example.com"></label>
            </div>
            <label>Ngày giờ mong muốn<input id="scheduledAt" name="scheduledAt" type="datetime-local" required></label>
            <label>Ghi chú<textarea name="note" rows="4" placeholder="Khung giờ thay thế hoặc yêu cầu hỗ trợ..."></textarea></label>
            <button class="primary">Gửi yêu cầu lái thử</button>
            <small>Showroom sẽ gọi điện xác nhận. Việc gửi biểu mẫu chưa đồng nghĩa lịch đã được duyệt.</small>
        </form>
    </div>
</main>
<script>
const scheduledAt=document.getElementById('scheduledAt');
const minimum=new Date(Date.now()+2*60*60*1000);
scheduledAt.min=new Date(minimum.getTime()-minimum.getTimezoneOffset()*60000).toISOString().slice(0,16);
</script>
<script defer src="${pageContext.request.contextPath}/assets/js/racing-motion.js?v=20260808spotlight1"></script>
</body>
</html>
