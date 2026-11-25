<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %><%@ taglib prefix="c" uri="jakarta.tags.core" %><%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!doctype html><html lang="vi"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Car Store Racing - Ô tô và xe hai bánh</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/store.css?v=20260808filter2"><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/nav.css?v=20260723r1"><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/vehicle-images.css?v=20260723r1"><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/discovery.css?v=20260723r1"><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/home-premium.css?v=20260808motion7"><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/showroom-cards.css?v=20260808cards2"></head><body class="store-home">
<header class="header"><a class="logo" href="${pageContext.request.contextPath}/home"><span>CB</span>Car Store</a><nav><a href="#cars">Mua xe</a><a href="${pageContext.request.contextPath}/sell-car">Bán xe</a><a href="${pageContext.request.contextPath}/compare">So sánh (${sessionScope.compareCount==null?0:sessionScope.compareCount})</a><a href="${pageContext.request.contextPath}/cart">Giỏ hàng (${sessionScope.cartCount==null?0:sessionScope.cartCount})</a><c:choose><c:when test="${not empty sessionScope.customerUser}"><a href="${pageContext.request.contextPath}/favorites">Yêu thích</a><a href="${pageContext.request.contextPath}/my-orders">Đơn của tôi</a><a href="${pageContext.request.contextPath}/my-test-drives">Lịch của tôi</a><a href="${pageContext.request.contextPath}/profile">${sessionScope.customerUser.fullName()}</a><form method="post" action="${pageContext.request.contextPath}/logout"><button class="nav-button">Đăng xuất</button></form></c:when><c:otherwise><a href="${pageContext.request.contextPath}/login">Đăng nhập</a><a class="nav-register" href="${pageContext.request.contextPath}/register">Đăng ký</a></c:otherwise></c:choose></nav></header>
<section class="hero cinematic-hero">
    <div class="hero-copy"><div class="hero-badge"><span></span> PIT LANE / SEASON 2026</div><p class="eyebrow">ENGINEERED FOR THE FAST LANE</p><h1>Sẵn sàng.<br><em>Tăng tốc.</em></h1><p>Chọn chiếc xe mang DNA đường đua, đặt lịch lái thử và làm chủ hành trình ngay từ vạch xuất phát.</p><div class="hero-actions"><a class="primary" href="#cars">Vào pit chọn xe</a><a class="hero-link" href="#experience">Khám phá quy trình →</a></div><div class="hero-trust"><span><strong>00:00</strong> Thời điểm bắt đầu</span><span><strong>100%</strong> Kiểm định</span><span><strong>24/7</strong> Race support</span></div></div>
</section>
<section class="luxury-strip"><span>START YOUR ENGINE</span><i></i><span>PIT INSPECTION</span><i></i><span>RACE FINANCE</span><i></i><span>FAST DELIVERY</span></section>
<section id="experience" class="showroom-experience">
    <div class="experience-intro"><p class="eyebrow dark">PIT STOP EXPERIENCE</p><h2>Từ garage đến vạch xuất phát.<br>Mọi bước đều có chiến thuật.</h2></div>
    <div class="experience-grid">
        <article class="experience-card dark"><span>01</span><div><small>GRID SELECTION</small><h3>Chọn chiến mã của bạn</h3><p>So sánh hiệu năng, đời xe và tình trạng như chọn xe trên starting grid.</p></div></article>
        <article class="experience-card gold"><span>02</span><div><small>HOT LAP</small><h3>Đặt lịch lái thử</h3><p>Chọn khung giờ, vào cockpit và cảm nhận chiếc xe trước quyết định.</p></div></article>
        <article class="experience-card light"><span>03</span><div><small>CHEQUERED FLAG</small><h3>Thanh toán và nhận xe</h3><p>Theo dõi từng trạng thái cho tới khi xe cán đích tại lịch giao của bạn.</p></div></article>
    </div>
</section>
<main id="cars" class="container">
<div class="section-head catalog-head"><div><p class="eyebrow dark">KHO XE SHOWROOM</p><h2>Xe đang bán</h2><p>Chọn xe để xem chi tiết, yêu thích hoặc so sánh.</p></div><div class="catalog-count"><strong>${vehicles.size()}</strong><span>xe phù hợp</span></div></div>
<nav class="vehicle-family-nav" aria-label="Chọn nhóm phương tiện">
    <a class="${empty selectedVehicleGroup?'active':''}" href="${pageContext.request.contextPath}/home#cars"><small>ALL GRID</small><strong>Tất cả xe</strong><span>Toàn bộ showroom</span></a>
    <a class="${selectedVehicleGroup=='FOUR_WHEEL'?'active':''}" href="${pageContext.request.contextPath}/home?vehicleGroup=FOUR_WHEEL#cars"><small>4 WHEELS</small><strong>Xe bốn bánh</strong><span>Ô tô xăng · Ô tô điện</span></a>
    <a class="${selectedVehicleGroup=='TWO_WHEEL'?'active':''}" href="${pageContext.request.contextPath}/home?vehicleGroup=TWO_WHEEL#cars"><small>2 WHEELS</small><strong>Xe hai bánh</strong><span>Mô tô · Xe máy · Xe máy điện</span></a>
</nav>
<section class="catalog-filter-panel">
<form class="filters catalog-filters">
<c:if test="${not empty selectedVehicleGroup}"><input type="hidden" name="vehicleGroup" value="${selectedVehicleGroup}"></c:if>
<c:if test="${not empty selectedVehicleCategory}"><input type="hidden" name="vehicleCategory" value="${selectedVehicleCategory}"></c:if>
<label class="filter-search"><span>Tìm nhanh</span><input id="vehicleSearch" name="q" value="${keyword}" list="vehicleSuggestions" autocomplete="off" aria-label="Tìm hãng hoặc mẫu xe" placeholder="Tìm hãng hoặc mẫu xe..."><datalist id="vehicleSuggestions"><c:forEach items="${vehicleSuggestions}" var="vehicleName"><option value="<c:out value='${vehicleName}'/>"></option></c:forEach></datalist></label>
<label class="filter-brand"><span>Hãng xe</span><select name="brand"><option value="">Tất cả hãng</option><c:forEach items="${brands}" var="brand"><option value="<c:out value='${brand}'/>" ${selectedBrand==brand?'selected':''}><c:out value="${brand}"/></option></c:forEach></select></label>
<label class="filter-condition"><span>Tình trạng</span><select name="condition"><option value="">Xe mới và xe cũ</option><option value="NEW" ${condition=='NEW'?'selected':''}>Xe mới</option><option value="USED" ${condition=='USED'?'selected':''}>Xe đã qua sử dụng</option></select></label>
<label class="filter-source"><span>Nguồn xe</span><select name="source"><option value="">Tất cả nguồn</option><option value="COMPANY" ${selectedSource=='COMPANY'?'selected':''}>Xe từ công ty</option><option value="INDIVIDUAL" ${selectedSource=='INDIVIDUAL'?'selected':''}>LIMITED · Xe cá nhân</option></select></label>
<label class="filter-money"><span>Giá từ</span><input name="minPrice" type="number" min="0" step="10000000" value="${minPrice}" placeholder="0 ₫"></label>
<label class="filter-money"><span>Giá đến</span><input name="maxPrice" type="number" min="0" step="10000000" value="${maxPrice}" placeholder="Không giới hạn"></label>
<label class="filter-year"><span>Đời từ</span><input name="minYear" type="number" min="1900" max="2100" value="${minYear}" placeholder="2018"></label>
<label class="filter-year"><span>Đời đến</span><input name="maxYear" type="number" min="1900" max="2100" value="${maxYear}" placeholder="2026"></label>
<label class="filter-sort"><span>Sắp xếp</span><select name="sort"><option value="newest" ${selectedSort=='newest'?'selected':''}>Mới cập nhật</option><option value="price-asc" ${selectedSort=='price-asc'?'selected':''}>Giá thấp đến cao</option><option value="price-desc" ${selectedSort=='price-desc'?'selected':''}>Giá cao đến thấp</option><option value="year-desc" ${selectedSort=='year-desc'?'selected':''}>Đời xe mới nhất</option></select></label>
<div class="filter-actions"><button type="submit">Áp dụng bộ lọc</button><a href="${pageContext.request.contextPath}/home#cars">Xóa bộ lọc</a></div>
</form>
</section>
<c:if test="${empty selectedVehicleGroup or selectedVehicleGroup=='FOUR_WHEEL'}">
<section class="vehicle-family-section four-wheel-section">
    <div class="vehicle-family-heading"><div><small>4 WHEELS / CAR DIVISION</small><h3>Xe bốn bánh</h3><p>Ô tô động cơ xăng và ô tô điện cho mọi hành trình.</p></div><strong>${fourWheelVehicles.size()} xe</strong></div>
    <div class="vehicle-subcategory-links"><a class="${selectedVehicleCategory=='CAR_GAS'?'active':''}" href="${pageContext.request.contextPath}/home?vehicleCategory=CAR_GAS#cars">Ô tô xăng</a><a class="${selectedVehicleCategory=='CAR_ELECTRIC'?'active':''}" href="${pageContext.request.contextPath}/home?vehicleCategory=CAR_ELECTRIC#cars">Ô tô điện</a></div>
    <div class="car-grid"><c:forEach items="${fourWheelVehicles}" var="car"><%@ include file="fragments/vehicle-card.jspf" %></c:forEach><c:if test="${empty fourWheelVehicles}"><div class="empty family-empty">Chưa tìm thấy xe bốn bánh phù hợp.</div></c:if></div>
</section>
</c:if>
<c:if test="${empty selectedVehicleGroup or selectedVehicleGroup=='TWO_WHEEL'}">
<section class="vehicle-family-section two-wheel-section">
    <div class="vehicle-family-heading"><div><small>2 WHEELS / RIDER DIVISION</small><h3>Xe hai bánh</h3><p>Mô tô hiệu năng cao, xe máy đô thị và xe máy điện.</p></div><strong>${twoWheelVehicles.size()} xe</strong></div>
    <div class="vehicle-subcategory-links"><a class="${selectedVehicleCategory=='MOTORCYCLE'?'active':''}" href="${pageContext.request.contextPath}/home?vehicleCategory=MOTORCYCLE#cars">Mô tô</a><a class="${selectedVehicleCategory=='MOTORBIKE'?'active':''}" href="${pageContext.request.contextPath}/home?vehicleCategory=MOTORBIKE#cars">Xe máy</a><a class="${selectedVehicleCategory=='ELECTRIC_MOTORBIKE'?'active':''}" href="${pageContext.request.contextPath}/home?vehicleCategory=ELECTRIC_MOTORBIKE#cars">Xe máy điện</a></div>
    <div class="car-grid"><c:forEach items="${twoWheelVehicles}" var="car"><%@ include file="fragments/vehicle-card.jspf" %></c:forEach><c:if test="${empty twoWheelVehicles}"><div class="empty family-empty">Chưa có xe hai bánh phù hợp. Hãy thêm xe từ trang quản lý.</div></c:if></div>
</section>
</c:if>
</main><footer>© 2026 Car Store · Dữ liệu đồng bộ với Car Business Management</footer><script defer src="${pageContext.request.contextPath}/assets/js/vehicle-search.js?v=1"></script><script defer src="${pageContext.request.contextPath}/assets/js/racing-motion.js?v=20260808spotlight1"></script></body></html>
