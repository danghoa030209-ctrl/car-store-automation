<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>${car.brandName} ${car.modelName}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/store.css?v=20260727catalog5">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/vehicle-images.css?v=20260723d">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/discovery.css?v=20260723d">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/reviews.css?v=20260723d">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/detail-premium.css?v=20260808text2">
</head>
<body class="detail-page">
<header class="header">
    <a class="logo" href="${pageContext.request.contextPath}/home"><span>CB</span>Car Store</a>
    <nav>
        <a href="${pageContext.request.contextPath}/home#cars">Mua xe</a>
        <a href="${pageContext.request.contextPath}/compare">So sánh (${sessionScope.compareCount==null?0:sessionScope.compareCount})</a>
        <a href="${pageContext.request.contextPath}/cart">Giỏ hàng (${sessionScope.cartCount==null?0:sessionScope.cartCount})</a>
        <c:if test="${not empty sessionScope.customerUser}"><a href="${pageContext.request.contextPath}/favorites">Yêu thích</a></c:if>
    </nav>
</header>

<main class="detail detail-premium">
    <div class="detail-topline">
        <a class="back" href="${pageContext.request.contextPath}/home#cars">← Quay lại kho xe</a>
        <span>CAR STORE / DRIVER ID <b>#<fmt:formatNumber value="${car.id}" pattern="00"/></b></span>
    </div>

    <div class="detail-grid">
        <div class="detail-visual">
            <div class="visual-number">0<fmt:formatNumber value="${car.id}" pattern="#"/></div>
            <div class="detail-image">
                <c:choose>
                    <c:when test="${not empty car.imageUrl}">
                        <img src="${car.imageUrl}" alt="${car.brandName} ${car.modelName}" onerror="this.style.display='none';this.nextElementSibling.classList.add('show')">
                        <div class="image-fallback">🚘</div>
                    </c:when>
                    <c:otherwise><div class="image-fallback show">🚘</div></c:otherwise>
                </c:choose>
                <span>${car.brandName}</span>
                <c:if test="${car.limited}"><b class="limited-badge">LIMITED</b></c:if>
            </div>
            <div class="visual-footer"><span>PERFORMANCE SELECT</span><i></i><b>READY TO DRIVE</b></div>
        </div>

        <section class="detail-copy">
            <div class="detail-status">
                <span class="status-dot"></span>
                ${car.conditionType=='USED'?'XE ĐÃ QUA SỬ DỤNG':'XE MỚI'}
            </div>
            <c:if test="${car.limited}"><div class="limited-detail-badge">LIMITED · XE TỪ CHỦ SỞ HỮU CÁ NHÂN</div></c:if>
            <p class="detail-brand">${car.brandName}</p>
            <h1>${car.modelName}</h1>
            <div class="rating-summary"><span>★</span> <fmt:formatNumber value="${averageRating}" pattern="0.0"/>/5 <i></i> ${reviews.size()} đánh giá</div>
            <div class="price-label">GIÁ NIÊM YẾT</div>
            <strong class="detail-price"><fmt:formatNumber value="${car.price}" pattern="#,##0"/> ₫</strong>

            <div class="detail-specs">
                <div><small>Đời xe</small><strong>${car.modelYear}</strong></div>
                <div><small>Màu sắc</small><strong>${car.color}</strong></div>
                <div><small>Tồn kho</small><strong>${car.quantity} xe</strong></div>
                <div><small>Số kilomet</small><strong><fmt:formatNumber value="${car.conditionType=='USED'?car.mileageKm:0}" pattern="#,##0"/> km</strong></div>
            </div>

            <c:if test="${not empty car.description}">
                <div class="description"><h3>Mô tả xe</h3><p>${car.description}</p></div>
            </c:if>

            <div class="actions detail-actions">
                <a class="primary buy-action" href="${pageContext.request.contextPath}/checkout?vehicleId=${car.id}"><span>Mua ngay</span><b>→</b></a>
                <form method="post" action="${pageContext.request.contextPath}/cart">
                    <input type="hidden" name="action" value="add">
                    <input type="hidden" name="vehicleId" value="${car.id}">
                    <input type="hidden" name="quantity" value="1">
                    <button class="outline">＋ Thêm giỏ</button>
                </form>
                <form method="post" action="${pageContext.request.contextPath}/compare">
                    <input type="hidden" name="vehicleId" value="${car.id}">
                    <input type="hidden" name="back" value="/car?id=${car.id}">
                    <button class="outline">⇄ So sánh</button>
                </form>
                <c:choose>
                    <c:when test="${not empty sessionScope.customerUser}">
                        <form method="post" action="${pageContext.request.contextPath}/favorites/toggle">
                            <input type="hidden" name="vehicleId" value="${car.id}">
                            <input type="hidden" name="back" value="/car?id=${car.id}">
                            <button class="outline favorite-action ${isFavorite?'is-favorite':''}" aria-pressed="${isFavorite}">
                                <span>${isFavorite?'♥':'♡'}</span> ${isFavorite?'Đã yêu thích':'Yêu thích'}
                            </button>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <a class="outline favorite-action" href="${pageContext.request.contextPath}/login?redirect=/car?id=${car.id}">♡ Yêu thích</a>
                    </c:otherwise>
                </c:choose>
                <a class="outline drive-action" href="${pageContext.request.contextPath}/test-drive?vehicleId=${car.id}">🏁 Lái thử</a>
            </div>
        </section>
    </div>

    <section id="reviews" class="reviews-section">
        <div class="reviews-head">
            <div><p class="eyebrow dark">KHÁCH HÀNG</p><h2>Đánh giá xe</h2></div>
            <div class="rating-large">★ <fmt:formatNumber value="${averageRating}" pattern="0.0"/></div>
        </div>
        <c:if test="${param.review=='saved'}"><div class="review-success">Đã lưu đánh giá của bạn.</div></c:if>
        <c:if test="${not empty param.reviewError}"><div class="review-error">${param.reviewError}</div></c:if>
        <c:choose>
            <c:when test="${canReview}">
                <form class="review-form" method="post" action="${pageContext.request.contextPath}/reviews/save">
                    <input type="hidden" name="vehicleId" value="${car.id}">
                    <label>Chấm điểm<select name="rating" required><option value="5">★★★★★ - Rất tốt</option><option value="4">★★★★ - Tốt</option><option value="3">★★★ - Bình thường</option><option value="2">★★ - Chưa tốt</option><option value="1">★ - Không hài lòng</option></select></label>
                    <label>Nhận xét<textarea name="comment" maxlength="1000" rows="4" placeholder="Chia sẻ trải nghiệm của bạn..."></textarea></label>
                    <button class="primary">Gửi đánh giá</button>
                </form>
            </c:when>
            <c:when test="${empty sessionScope.customerUser}"><p class="review-hint"><a href="${pageContext.request.contextPath}/login">Đăng nhập</a> để đánh giá xe đã mua.</p></c:when>
            <c:otherwise><p class="review-hint">Bạn có thể đánh giá sau khi đơn mua xe này được showroom xác nhận hoàn tất.</p></c:otherwise>
        </c:choose>
        <div class="review-list">
            <c:forEach items="${reviews}" var="review"><article class="review-card"><div><strong>${review.customerName}</strong><span class="stars"><c:forEach begin="1" end="${review.rating}">★</c:forEach></span></div><p>${review.comment}</p><small>${review.updatedAt}</small></article></c:forEach>
            <c:if test="${empty reviews}"><div class="empty">Chưa có đánh giá cho xe này.</div></c:if>
        </div>
    </section>
</main>
<script defer src="${pageContext.request.contextPath}/assets/js/racing-motion.js?v=20260808spotlight1"></script>
</body>
</html>
