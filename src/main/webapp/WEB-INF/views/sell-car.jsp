<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Thu mua xe của bạn | Car Store</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/store.css?v=20260730-buyback">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/sell-car.css?v=20260730-buyback">
</head>
<body class="sell-car-body">
<header class="header">
    <a class="logo" href="${pageContext.request.contextPath}/home"><span>CB</span>Car Store</a>
    <nav>
        <a href="${pageContext.request.contextPath}/home#cars">Mua xe</a>
        <a class="active" href="${pageContext.request.contextPath}/sell-car">Bán xe</a>
        <a href="${pageContext.request.contextPath}/my-orders">Đơn của tôi</a>
        <a href="${pageContext.request.contextPath}/profile">Hồ sơ</a>
    </nav>
</header>

<section class="buyback-hero">
    <div>
        <p class="buyback-kicker">CAR STORE / BUYBACK PIT</p>
        <h1>Bán lại xe.<br><em>Nhận giá minh bạch.</em></h1>
        <p>Gửi thông tin xe, chọn lịch kiểm định và theo dõi báo giá trực tiếp từ showroom.</p>
        <div class="buyback-steps">
            <span><b>01</b> Gửi hồ sơ</span>
            <span><b>02</b> Kiểm định xe</span>
            <span><b>03</b> Nhận báo giá</span>
        </div>
    </div>
</section>

<main class="buyback-container">
    <c:if test="${not empty error}"><div class="buyback-alert error"><c:out value="${error}"/></div></c:if>
    <c:if test="${not empty param.created}"><div class="buyback-alert success">Đã gửi yêu cầu <strong><c:out value="${param.created}"/></strong>. Showroom sẽ liên hệ với bạn.</div></c:if>
    <c:if test="${param.cancelled=='1'}"><div class="buyback-alert success">Đã hủy yêu cầu thu mua.</div></c:if>
    <c:if test="${param.responded=='1'}"><div class="buyback-alert success">Đã gửi phản hồi báo giá của bạn đến showroom.</div></c:if>

    <section class="buyback-layout">
        <form class="buyback-form" method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/sell-car">
            <div class="form-heading">
                <span>NEW REQUEST</span>
                <h2>Thông tin xe cần bán</h2>
                <p>Cung cấp thông tin thực tế để showroom định giá chính xác hơn.</p>
            </div>
            <div class="buyback-form-grid">
                <label>Hãng xe *
                    <input name="brandName" maxlength="80" value="<c:out value='${param.brandName}'/>" placeholder="Ví dụ: Toyota" required>
                </label>
                <label>Mẫu xe *
                    <input name="modelName" maxlength="120" value="<c:out value='${param.modelName}'/>" placeholder="Ví dụ: Camry 2.0Q" required>
                </label>
                <label>Đời xe *
                    <input name="modelYear" type="number" min="1900" max="2027" value="${param.modelYear}" placeholder="2022" required>
                </label>
                <label>Biển số xe
                    <input name="licensePlate" maxlength="20" value="<c:out value='${param.licensePlate}'/>" placeholder="51A-123.45">
                </label>
                <label>Màu sắc *
                    <input name="color" maxlength="50" value="<c:out value='${param.color}'/>" placeholder="Đen" required>
                </label>
                <label>Số kilomet đã đi *
                    <input name="mileageKm" type="number" min="0" value="${param.mileageKm}" placeholder="35000" required>
                </label>
                <label>Giá mong muốn (VNĐ) *
                    <input name="expectedPrice" type="number" min="1" step="1000000" value="${param.expectedPrice}" placeholder="750000000" required>
                </label>
                <label>Số điện thoại liên hệ *
                    <input name="contactPhone" maxlength="20" value="<c:out value='${param.contactPhone}'/>" placeholder="0901234567" required>
                </label>
                <label class="wide">Địa chỉ kiểm định xe *
                    <input name="inspectionAddress" maxlength="255" value="<c:out value='${param.inspectionAddress}'/>" placeholder="Địa chỉ của bạn hoặc tên showroom" required>
                </label>
                <label>Thời gian muốn kiểm định
                    <input name="preferredInspectionAt" type="datetime-local" value="${param.preferredInspectionAt}">
                </label>
                <label class="wide upload-field">Tải ảnh xe từ máy hoặc điện thoại
                    <input id="buybackImageFile" name="imageFile" type="file" accept="image/jpeg,image/png,image/webp">
                    <small>Chấp nhận JPG, PNG hoặc WEBP; dung lượng tối đa 5 MB.</small>
                    <span id="buybackImagePreview" class="upload-preview"></span>
                </label>
                <label class="wide">Mô tả tình trạng xe *
                    <textarea name="conditionDescription" rows="5" maxlength="1000" placeholder="Lịch sử bảo dưỡng, va chạm, tình trạng nội ngoại thất..." required><c:out value="${param.conditionDescription}"/></textarea>
                </label>
            </div>
            <div class="form-consent">
                <span>✓</span>
                <p>Gửi yêu cầu không làm xe tự động xuất hiện trong kho. Showroom chỉ lập hợp đồng sau khi kiểm định và hai bên đồng ý giá.</p>
            </div>
            <button class="submit-buyback">Gửi yêu cầu định giá <span>→</span></button>
        </form>

        <aside class="request-history">
            <div class="history-heading">
                <div><span>LIVE TRACKING</span><h2>Yêu cầu của tôi</h2></div>
                <b>${requests.size()}</b>
            </div>
            <div class="request-list">
                <c:forEach items="${requests}" var="r">
                    <article class="request-card status-${r.status()}">
                        <c:if test="${not empty r.imageUrl()}"><img src="${pageContext.request.contextPath}/buyback-images/<c:out value='${r.imageUrl()}'/>" alt="<c:out value='${r.brandName()} ${r.modelName()}'/>"></c:if>
                        <div class="request-card-head">
                            <div><small>${r.requestCode()} · ${r.createdAtText()}</small><h3><c:out value="${r.brandName()} ${r.modelName()}"/></h3></div>
                            <span>${r.statusLabel()}</span>
                        </div>
                        <div class="request-specs">
                            <span>Đời <b>${r.modelYear()}</b></span>
                            <span><b><fmt:formatNumber value="${r.mileageKm()}" pattern="#,##0"/></b> km</span>
                            <c:if test="${not empty r.licensePlate()}"><span>Biển số <b><c:out value="${r.licensePlate()}"/></b></span></c:if>
                        </div>
                        <div class="request-prices">
                            <p><small>GIÁ BẠN MONG MUỐN</small><strong><fmt:formatNumber value="${r.expectedPrice()}" pattern="#,##0"/> ₫</strong></p>
                            <c:if test="${not empty r.offeredPrice()}"><p class="offer"><small>SHOWROOM ĐỀ NGHỊ</small><strong><fmt:formatNumber value="${r.offeredPrice()}" pattern="#,##0"/> ₫</strong></p></c:if>
                        </div>
                        <div class="inspection-info">
                            <p><b>Lịch bạn đề xuất:</b> ${r.preferredInspectionText()}</p>
                            <p><b>Lịch showroom xác nhận:</b> ${r.inspectionText()}</p>
                            <c:if test="${not empty r.managementNote()}"><p class="management-note"><b>Phản hồi:</b> <c:out value="${r.managementNote()}"/></p></c:if>
                        </div>
                        <c:if test="${r.status()=='APPRAISED'}">
                            <form class="offer-response" method="post" action="${pageContext.request.contextPath}/sell-car">
                                <input type="hidden" name="id" value="${r.id()}">
                                <button name="action" value="accept-offer" onclick="return confirm('Bạn đồng ý với giá showroom đề nghị?')">Đồng ý giá</button>
                                <button name="action" value="reject-offer" onclick="return confirm('Bạn muốn từ chối báo giá này?')">Từ chối</button>
                            </form>
                        </c:if>
                        <c:if test="${r.cancellable()}">
                            <form method="post" action="${pageContext.request.contextPath}/sell-car" onsubmit="return confirm('Bạn chắc chắn muốn hủy yêu cầu này?')">
                                <input type="hidden" name="action" value="cancel">
                                <input type="hidden" name="id" value="${r.id()}">
                                <button class="cancel-request">Hủy yêu cầu</button>
                            </form>
                        </c:if>
                    </article>
                </c:forEach>
                <c:if test="${empty requests}">
                    <div class="no-request"><span>⌁</span><h3>Chưa có yêu cầu</h3><p>Hồ sơ xe bạn gửi sẽ xuất hiện tại đây.</p></div>
                </c:if>
            </div>
        </aside>
    </section>
</main>
<script>
const buybackImageFile = document.getElementById('buybackImageFile');
const buybackImagePreview = document.getElementById('buybackImagePreview');
buybackImageFile.addEventListener('change', () => {
    const file = buybackImageFile.files[0];
    buybackImagePreview.replaceChildren();
    if (!file) return;
    const image = document.createElement('img');
    image.alt = 'Xem trước ảnh xe sẽ tải lên';
    image.src = URL.createObjectURL(file);
    image.onload = () => URL.revokeObjectURL(image.src);
    buybackImagePreview.appendChild(image);
});
</script>
<script defer src="${pageContext.request.contextPath}/assets/js/racing-motion.js?v=20260808spotlight1"></script>
</body>
</html>
