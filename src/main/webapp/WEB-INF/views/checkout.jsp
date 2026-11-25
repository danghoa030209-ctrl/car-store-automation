<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Đặt mua ${car.brandName} ${car.modelName}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/store.css?v=20260723r4">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/orders.css?v=20260724p2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/commerce-flow.css?v=20260724c2">
</head>
<body class="commerce-body">
<header class="header">
    <a class="logo" href="${pageContext.request.contextPath}/home"><span>CB</span>Car Store</a>
    <nav>
        <a href="${pageContext.request.contextPath}/home#cars">Mua xe</a>
        <a href="${pageContext.request.contextPath}/cart">Giỏ hàng</a>
        <a href="${pageContext.request.contextPath}/my-orders">Đơn của tôi</a>
    </nav>
</header>
<main class="checkout-stage">
    <div class="checkout-shell">
        <aside class="checkout-visual">
            <c:if test="${not empty car.imageUrl}">
                <img src="${car.imageUrl}" alt="${car.brandName} ${car.modelName}">
            </c:if>
            <div class="checkout-visual-copy">
                <p class="eyebrow">CAR STORE · READY TO OWN</p>
                <h2>${car.brandName}<br>${car.modelName}</h2>
                <strong class="checkout-price"><fmt:formatNumber value="${car.price}" pattern="#,##0"/> ₫</strong>
                <div class="checkout-stock">Đời ${car.modelYear} · ${car.color} · Kho còn ${car.quantity} xe</div>
            </div>
            <div class="checkout-steps">
                <span><b>01</b> Chọn hình thức</span>
                <span><b>02</b> Hẹn nhận xe</span>
                <span><b>03</b> Showroom xác nhận</span>
            </div>
        </aside>

        <form class="checkout-card" method="post">
            <input type="hidden" name="vehicleId" value="${car.id}">
            <p class="eyebrow dark">ĐẶT MUA XE</p>
            <h1>Hoàn tất yêu cầu</h1>
            <c:if test="${not empty requestScope.error}"><div class="store-alert error">${requestScope.error}</div></c:if>

            <div class="checkout-form-row">
                <label>Số lượng
                    <input id="quantity" name="quantity" type="number" min="1" max="${car.quantity}" value="1" required>
                </label>
                <label>Hình thức mua
                    <select id="purchaseType" name="purchaseType">
                        <option value="FULL_PAYMENT">Thanh toán toàn bộ</option>
                        <option value="INSTALLMENT">Mua trả góp</option>
                    </select>
                </label>
            </div>

            <div id="installmentFields" class="installment-fields">
                <div class="finance-note">Trả trước tối thiểu 30%. Lãi suất minh họa 8,5%/năm.</div>
                <label>Tiền trả trước (VNĐ)<input id="downPayment" name="downPayment" type="number" step="1000000"></label>
                <label>Kỳ hạn
                    <select id="installmentMonths" name="installmentMonths">
                        <option value="12">12 tháng</option><option value="24">24 tháng</option>
                        <option value="36">36 tháng</option><option value="48">48 tháng</option>
                        <option value="60">60 tháng</option>
                    </select>
                </label>
                <div id="financeResult" class="finance-result"></div>
            </div>

            <fieldset class="delivery-fields">
                <legend>Lịch nhận xe mong muốn</legend>
                <div class="checkout-form-row">
                    <label>Ngày và giờ nhận xe<input id="deliveryScheduledAt" name="deliveryScheduledAt" type="datetime-local" required></label>
                    <label>Địa chỉ giao/nhận xe<textarea name="deliveryAddress" maxlength="255" rows="3" placeholder="Địa chỉ giao xe hoặc showroom nhận xe" required></textarea></label>
                </div>
                <small>Showroom sẽ liên hệ xác nhận lại lịch trước khi giao xe.</small>
            </fieldset>

            <label>Ghi chú<textarea name="note" rows="3" placeholder="Màu xe mong muốn, yêu cầu tư vấn vay..."></textarea></label>
            <button class="primary">Xác nhận đặt xe</button>
            <p class="switch"><a href="${pageContext.request.contextPath}/car?id=${car.id}">← Quay lại chi tiết xe</a></p>
        </form>
    </div>
</main>
<script>
const price=Number('${car.price}'),qty=document.getElementById('quantity'),type=document.getElementById('purchaseType'),fields=document.getElementById('installmentFields'),down=document.getElementById('downPayment'),months=document.getElementById('installmentMonths'),result=document.getElementById('financeResult'),delivery=document.getElementById('deliveryScheduledAt');
const minDate=new Date(Date.now()+2*60*60*1000);delivery.min=new Date(minDate.getTime()-minDate.getTimezoneOffset()*60000).toISOString().slice(0,16);
function money(v){return Math.round(v).toLocaleString('vi-VN')+' ₫'}
function calculate(){const total=price*Number(qty.value||1),minimum=Math.ceil(total*.3);down.min=minimum;if(!down.value||Number(down.value)<minimum)down.value=minimum;const principal=total-Number(down.value),n=Number(months.value),r=.085/12,f=Math.pow(1+r,n);result.textContent='Tổng: '+money(total)+' · Tối thiểu: '+money(minimum)+' · Dự kiến/tháng: '+money(principal*r*f/(f-1));}
function toggle(){const active=type.value==='INSTALLMENT';fields.style.display=active?'grid':'none';down.required=active;months.required=active;if(active)calculate();}
type.onchange=toggle;qty.oninput=calculate;down.oninput=calculate;months.onchange=calculate;toggle();
</script>
<script defer src="${pageContext.request.contextPath}/assets/js/racing-motion.js?v=20260808spotlight1"></script>
</body>
</html>
