<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Giỏ hàng</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/store.css?v=20260727catalog5">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/orders.css?v=20260723d">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/cart-premium.css?v=20260727c1">
</head>
<body class="cart-page">
<header class="header">
    <a class="logo" href="${pageContext.request.contextPath}/home"><span>CB</span>Car Store</a>
    <nav>
        <a href="${pageContext.request.contextPath}/home#cars">Tiếp tục mua xe</a>
        <a href="${pageContext.request.contextPath}/my-orders">Đơn của tôi</a>
        <a href="${pageContext.request.contextPath}/profile">Hồ sơ</a>
    </nav>
</header>

<main class="container cart-main">
    <div class="cart-heading">
        <div>
            <p class="eyebrow dark">PIT LANE / CHECKOUT</p>
            <h1>Giỏ hàng của bạn</h1>
            <p>Kiểm tra xe, số lượng và lịch nhận trước khi đặt hàng.</p>
        </div>
        <div class="cart-count"><strong>${sessionScope.cartCount==null?0:sessionScope.cartCount}</strong><span>XE TRONG GIỎ</span></div>
    </div>

    <c:if test="${not empty sessionScope.cartError}">
        <div class="store-alert error">${sessionScope.cartError}</div>
        <c:remove var="cartError" scope="session"/>
    </c:if>
    <c:if test="${not empty param.added}"><div class="store-alert success">Đã thêm xe vào giỏ hàng.</div></c:if>

    <div class="cart-layout">
        <section class="order-list cart-items">
            <div class="cart-list-head"><span>XE ĐÃ CHỌN</span><i></i><b>READY</b></div>
            <c:forEach items="${lines}" var="line">
                <article class="customer-order cart-line">
                    <a class="cart-thumb" href="${pageContext.request.contextPath}/car?id=${line.vehicle.id}">
                        <c:choose>
                            <c:when test="${not empty line.vehicle.imageUrl}">
                                <img src="${line.vehicle.imageUrl}" alt="${line.vehicle.brandName} ${line.vehicle.modelName}" onerror="this.style.display='none';this.nextElementSibling.classList.add('show')">
                                <span class="cart-image-fallback">🚘</span>
                            </c:when>
                            <c:otherwise><span class="cart-image-fallback show">🚘</span></c:otherwise>
                        </c:choose>
                        <em>VIEW CAR →</em>
                    </a>

                    <div class="cart-vehicle-info">
                        <small>${line.vehicle.brandName}</small>
                        <h3>${line.vehicle.modelName}</h3>
                        <div class="cart-meta">
                            <span>Đời ${line.vehicle.modelYear}</span>
                            <span>${line.vehicle.color}</span>
                            <span>Kho còn ${line.vehicle.quantity}</span>
                        </div>
                        <p><span>Đơn giá</span><strong><fmt:formatNumber value="${line.vehicle.price}" pattern="#,##0"/> ₫</strong></p>
                    </div>

                    <div class="cart-controls">
                        <form method="post" action="${pageContext.request.contextPath}/cart" class="quantity-form">
                            <input type="hidden" name="action" value="update">
                            <input type="hidden" name="vehicleId" value="${line.vehicle.id}">
                            <label>
                                <span>Số lượng</span>
                                <input name="quantity" type="number" min="1" max="${line.vehicle.quantity}" value="${line.quantity}" aria-label="Số lượng xe">
                            </label>
                            <button title="Cập nhật số lượng">Cập nhật</button>
                        </form>
                        <div class="line-total">
                            <span>Thành tiền</span>
                            <strong><fmt:formatNumber value="${line.lineTotal}" pattern="#,##0"/> ₫</strong>
                        </div>
                        <form method="post" action="${pageContext.request.contextPath}/cart" class="remove-form">
                            <input type="hidden" name="action" value="remove">
                            <input type="hidden" name="vehicleId" value="${line.vehicle.id}">
                            <button class="danger-link" title="Xóa xe khỏi giỏ">× Xóa</button>
                        </form>
                    </div>
                </article>
            </c:forEach>
            <c:if test="${empty lines}"><div class="empty">Giỏ hàng đang trống. <a href="${pageContext.request.contextPath}/home#cars">Chọn xe ngay</a></div></c:if>
        </section>

        <c:if test="${not empty lines}">
            <aside class="cart-summary">
                <div class="summary-head"><span>ORDER SUMMARY</span><b>01</b></div>
                <h3>Tóm tắt đơn hàng</h3>
                <p class="summary-total"><span>Tạm tính</span><strong><fmt:formatNumber value="${cartTotal}" pattern="#,##0"/> ₫</strong></p>
                <form method="post" action="${pageContext.request.contextPath}/cart/checkout">
                    <label>Hình thức mua
                        <select id="purchaseType" name="purchaseType">
                            <option value="FULL_PAYMENT">Thanh toán toàn bộ</option>
                            <option value="INSTALLMENT">Mua trả góp</option>
                        </select>
                    </label>
                    <div id="installmentFields" class="installment-fields">
                        <div class="finance-note">Trả trước tối thiểu 30%. Lãi suất minh họa 8,5%/năm.</div>
                        <label>Tiền trả trước<input id="downPayment" name="downPayment" type="number" step="1000000"></label>
                        <label>Kỳ hạn
                            <select id="installmentMonths" name="installmentMonths">
                                <option value="12">12 tháng</option><option value="24">24 tháng</option><option value="36">36 tháng</option><option value="48">48 tháng</option><option value="60">60 tháng</option>
                            </select>
                        </label>
                        <div id="financeResult" class="finance-result"></div>
                    </div>
                    <fieldset class="delivery-fields">
                        <legend>Lịch nhận xe</legend>
                        <label>Ngày giờ mong muốn<input id="deliveryScheduledAt" name="deliveryScheduledAt" type="datetime-local" required></label>
                        <label>Địa chỉ giao/nhận<textarea name="deliveryAddress" maxlength="255" rows="3" placeholder="Địa chỉ giao xe hoặc tên showroom nhận xe" required></textarea></label>
                    </fieldset>
                    <label>Ghi chú<textarea name="note" rows="3" placeholder="Yêu cầu thêm cho showroom..."></textarea></label>
                    <button class="primary summary-submit"><span>Đặt toàn bộ xe</span><b>→</b></button>
                </form>
                <div class="summary-safe"><span>✓</span> Nhân viên showroom sẽ gọi lại để xác nhận đơn và lịch giao xe.</div>
            </aside>
        </c:if>
    </div>
</main>

<script>
const total=Number('${cartTotal}'),type=document.getElementById('purchaseType'),fields=document.getElementById('installmentFields'),down=document.getElementById('downPayment'),months=document.getElementById('installmentMonths'),result=document.getElementById('financeResult'),delivery=document.getElementById('deliveryScheduledAt');
if(delivery){const minDate=new Date(Date.now()+2*60*60*1000);delivery.min=new Date(minDate.getTime()-minDate.getTimezoneOffset()*60000).toISOString().slice(0,16);}
if(type){
    function money(v){return Math.round(v).toLocaleString('vi-VN')+' ₫'}
    function calculate(){const minimum=Math.ceil(total*.3);down.min=minimum;if(!down.value||Number(down.value)<minimum)down.value=minimum;const principal=total-Number(down.value),n=Number(months.value),r=.085/12,f=Math.pow(1+r,n);result.textContent='Tối thiểu: '+money(minimum)+' · Dự kiến/tháng: '+money(principal*r*f/(f-1));}
    function toggle(){const active=type.value==='INSTALLMENT';fields.style.display=active?'grid':'none';down.required=active;months.required=active;if(active)calculate();}
    type.onchange=toggle;down.oninput=calculate;months.onchange=calculate;toggle();
}
</script>
<script defer src="${pageContext.request.contextPath}/assets/js/racing-motion.js?v=20260808spotlight1"></script>
</body>
</html>
