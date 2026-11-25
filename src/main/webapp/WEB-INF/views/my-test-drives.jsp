<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Lịch lái thử của tôi</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/store.css?v=20260723r4">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/orders.css?v=20260724p2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/commerce-flow.css?v=20260724c2">
</head>
<body class="schedule-body">
<header class="header">
    <a class="logo" href="${pageContext.request.contextPath}/home"><span>CB</span>Car Store</a>
    <nav>
        <a href="${pageContext.request.contextPath}/home#cars">Mua xe</a>
        <a href="${pageContext.request.contextPath}/my-orders">Đơn của tôi</a>
        <a href="${pageContext.request.contextPath}/profile">Hồ sơ</a>
    </nav>
</header>
<main class="container schedule-page">
    <div class="section-head">
        <div>
            <p class="eyebrow dark">TEST DRIVE CONTROL</p>
            <h2>Lịch lái thử của tôi</h2>
            <p>Theo dõi thời gian và trạng thái xác nhận trực tiếp từ showroom.</p>
        </div>
    </div>
    <c:if test="${not empty param.cancelled}"><div class="store-alert success">Đã hủy lịch lái thử.</div></c:if>
    <c:if test="${not empty param.error}"><div class="store-alert error">${param.error}</div></c:if>
    <div class="order-list">
        <c:forEach items="${appointments}" var="a">
            <article class="customer-order">
                <div>
                    <small>${a.code}</small>
                    <h3>${a.vehicleName}</h3>
                    <p>Thời gian hẹn: <time class="local-date">${a.scheduledAt}</time></p>
                </div>
                <div>
                    <span class="order-status status-${a.status}">${a.status}</span>
                    <c:if test="${not empty a.note}"><small>${a.note}</small></c:if>
                    <c:if test="${a.status=='PENDING'}">
                        <form method="post" action="${pageContext.request.contextPath}/my-test-drives/cancel" onsubmit="return confirm('Bạn chắc chắn muốn hủy lịch này?')">
                            <input type="hidden" name="code" value="${a.code}">
                            <button class="danger-link">Hủy lịch</button>
                        </form>
                    </c:if>
                </div>
            </article>
        </c:forEach>
        <c:if test="${empty appointments}"><div class="empty">Bạn chưa có lịch lái thử.</div></c:if>
    </div>
</main>
<script>
document.querySelectorAll('.local-date').forEach(element => {
    const date = new Date(element.textContent.trim());
    if (!Number.isNaN(date.getTime())) {
        element.textContent = new Intl.DateTimeFormat('vi-VN', {
            hour: '2-digit', minute: '2-digit', day: '2-digit',
            month: '2-digit', year: 'numeric'
        }).format(date);
    }
});
</script>
<script defer src="${pageContext.request.contextPath}/assets/js/racing-motion.js?v=20260808spotlight1"></script>
</body>
</html>
