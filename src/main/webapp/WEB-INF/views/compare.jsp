<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>So sánh xe | Car Store</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/store.css?v=20260727catalog5">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/discovery.css?v=20260723d">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/compare-premium.css?v=20260808compare2">
</head>
<body class="compare-page">
<header class="header">
    <a class="logo" href="${pageContext.request.contextPath}/home"><span>CB</span>Car Store</a>
    <nav>
        <a href="${pageContext.request.contextPath}/home#cars">Chọn thêm xe</a>
        <c:if test="${not empty sessionScope.customerUser}"><a href="${pageContext.request.contextPath}/favorites">Yêu thích</a></c:if>
    </nav>
</header>

<main class="container compare-container">
    <section class="compare-hero">
        <div>
            <p class="eyebrow">GRID ANALYSIS / 01</p>
            <h1>Đặt các chiến mã<br><em>lên cùng vạch xuất phát.</em></h1>
            <p>Ảnh xe, giá bán và thông số quan trọng được đặt cạnh nhau để bạn chọn nhanh hơn.</p>
        </div>
        <div class="compare-counter"><strong>${vehicles.size()}</strong><span>/ 3 xe đang so sánh</span></div>
    </section>

    <c:if test="${not empty sessionScope.compareError}">
        <div class="compare-error">${sessionScope.compareError}</div>
        <c:remove var="compareError" scope="session"/>
    </c:if>

    <c:choose>
        <c:when test="${empty vehicles}">
            <section class="compare-empty">
                <span>⇄</span><h2>Chưa có xe trên vạch so sánh</h2>
                <p>Chọn từ hai đến ba xe trong showroom để xem điểm khác biệt.</p>
                <a href="${pageContext.request.contextPath}/home#cars">Khám phá kho xe →</a>
            </section>
        </c:when>
        <c:otherwise>
            <div class="compare-wrap premium-compare-wrap">
                <table class="compare-table premium-compare-table compare-count-${vehicles.size()}">
                    <thead>
                    <tr>
                        <th class="compare-label-head"><span>START</span><strong>ĐỘI HÌNH<br>SO SÁNH</strong><small>Vuốt ngang để xem đủ xe</small></th>
                        <c:forEach items="${vehicles}" var="car" varStatus="loop">
                            <th class="compare-car-head">
                                <article class="compare-car-card">
                                    <div class="compare-image-stage">
                                        <span class="grid-number">0${loop.index+1}</span>
                                        <span class="brand-chip"><c:out value="${car.brandName}"/></span>
                                        <c:if test="${car.limited}"><b class="compare-limited">LIMITED</b></c:if>
                                        <c:choose>
                                            <c:when test="${not empty car.imageUrl}">
                                                <img src="${car.imageUrl}" alt="${car.brandName} ${car.modelName}"
                                                     onerror="this.hidden=true;this.nextElementSibling.classList.add('show')">
                                                <div class="compare-image-fallback">🏁</div>
                                            </c:when>
                                            <c:otherwise><div class="compare-image-fallback show">🏁</div></c:otherwise>
                                        </c:choose>
                                    </div>
                                    <div class="compare-card-info">
                                        <small><c:out value="${car.brandName}"/> / SELECT</small>
                                        <h2 title="${car.modelName}"><c:out value="${car.modelName}"/></h2>
                                        <strong><fmt:formatNumber value="${car.price}" pattern="#,##0"/> ₫</strong>
                                        <div class="compare-card-actions">
                                            <a href="${pageContext.request.contextPath}/car?id=${car.id}">Xem chi tiết</a>
                                            <form method="post" action="${pageContext.request.contextPath}/compare">
                                                <input type="hidden" name="vehicleId" value="${car.id}">
                                                <button type="submit">Bỏ xe ×</button>
                                            </form>
                                        </div>
                                    </div>
                                </article>
                            </th>
                        </c:forEach>
                    </tr>
                    </thead>
                    <tbody>
                    <tr class="price-row"><th>Giá niêm yết</th><c:forEach items="${vehicles}" var="car"><td><strong><fmt:formatNumber value="${car.price}" pattern="#,##0"/> ₫</strong></td></c:forEach></tr>
                    <tr><th>Đời xe</th><c:forEach items="${vehicles}" var="car"><td><b>${car.modelYear}</b></td></c:forEach></tr>
                    <tr><th>Tình trạng</th><c:forEach items="${vehicles}" var="car"><td><span class="condition-pill ${car.conditionType=='USED'?'used':'new'}">${car.conditionType=='USED'?'Đã qua sử dụng':'Xe mới'}</span></td></c:forEach></tr>
                    <tr><th>Số kilomet</th><c:forEach items="${vehicles}" var="car"><td><fmt:formatNumber value="${car.mileageKm==null?0:car.mileageKm}" pattern="#,##0"/> km</td></c:forEach></tr>
                    <tr><th>Màu sắc</th><c:forEach items="${vehicles}" var="car"><td><span class="color-value"><i></i><c:out value="${car.color}"/></span></td></c:forEach></tr>
                    <tr><th>Tồn kho</th><c:forEach items="${vehicles}" var="car"><td><b>${car.quantity}</b> xe sẵn sàng</td></c:forEach></tr>
                    <tr class="compare-final-row"><th>Quyết định</th><c:forEach items="${vehicles}" var="car"><td><a href="${pageContext.request.contextPath}/car?id=${car.id}">Chọn xe này →</a></td></c:forEach></tr>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</main>
<script defer src="${pageContext.request.contextPath}/assets/js/racing-motion.js?v=20260808spotlight1"></script>
</body>
</html>
