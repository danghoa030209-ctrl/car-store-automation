<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Đơn hàng của tôi</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/store.css?v=20260723r4">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/customer-auth.css?v=20260723e">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/orders.css?v=20260724p2">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/commerce-flow.css?v=20260724c2">
</head>
<body class="orders-body">
<header class="header">
    <a class="logo" href="${pageContext.request.contextPath}/home"><span>CB</span>Car Store</a>
    <nav>
        <a href="${pageContext.request.contextPath}/home#cars">Mua xe</a>
        <a href="${pageContext.request.contextPath}/cart">Giỏ hàng</a>
        <a href="${pageContext.request.contextPath}/my-test-drives">Lịch lái thử</a>
        <a href="${pageContext.request.contextPath}/profile">Hồ sơ</a>
    </nav>
</header>
<main class="container orders-page">
    <div class="section-head">
        <div><p class="eyebrow dark">TÀI KHOẢN</p><h2>Đơn hàng của tôi</h2><p>Thanh toán, theo dõi xác minh và in hóa đơn tại một nơi.</p></div>
    </div>

    <c:if test="${not empty param.created}"><div class="store-alert success">Đặt xe thành công. Mã đơn: ${param.created}</div></c:if>
    <c:if test="${not empty param.paymentRequested}"><div class="store-alert success">Đã gửi yêu cầu thanh toán ${param.paymentRequested}. Showroom sẽ kiểm tra và xác nhận.</div></c:if>
    <c:if test="${not empty param.cancelled}"><div class="store-alert success">Đã hủy đơn.</div></c:if>
    <c:if test="${not empty param.error}"><div class="store-alert error">${param.error}</div></c:if>

    <div class="order-list">
        <c:forEach items="${orders}" var="o">
            <article class="customer-order">
                <div class="order-main">
                    <small>${o.orderCode}</small>
                    <h3>${o.vehicleName}</h3>
                    <p>${o.quantity} xe · <time class="local-date">${o.createdAt}</time></p>
                    <div class="order-badges">
                        <span class="order-status status-${o.status}">${o.status}</span>
                        <c:if test="${o.purchaseType=='INSTALLMENT'}"><span class="installment-badge">TRẢ GÓP ${o.installmentMonths} THÁNG</span></c:if>
                    </div>
                    <c:if test="${not empty o.deliveryScheduledAt}">
                        <div class="delivery-card">
                            <strong>🚚 Lịch nhận xe mong muốn</strong>
                            <time class="local-date">${o.deliveryScheduledAt}</time>
                            <small>${o.deliveryAddress}</small>
                            <small>Trạng thái: ${o.deliveryStatus}</small>
                        </div>
                    </c:if>
                </div>

                <div class="order-finance">
                    <strong class="order-total"><fmt:formatNumber value="${o.totalAmount}" pattern="#,##0"/> ₫</strong>
                    <small>Đã xác nhận: <fmt:formatNumber value="${o.paidAmount}" pattern="#,##0"/> ₫ · ${o.paymentStatus}</small>

                    <c:if test="${o.latestPaymentRequest=='REQUESTED'}"><div class="payment-pending">Đang chờ showroom xác minh thanh toán</div></c:if>
                    <c:if test="${o.latestPaymentRequest=='REJECTED'}"><div class="payment-rejected">Giao dịch gần nhất bị từ chối. Bạn có thể gửi lại.</div></c:if>

                    <c:if test="${o.status!='CANCELLED'&&o.paidAmount>0}">
                        <a class="invoice-link" href="${pageContext.request.contextPath}/my-orders/invoice?orderCode=${o.orderCode}">▤ Xem / in hóa đơn</a>
                    </c:if>

                    <c:if test="${o.status!='CANCELLED'&&o.paymentStatus!='PAID'&&o.latestPaymentRequest!='REQUESTED'}">
                        <details class="payment-box">
                            <summary>Thanh toán đơn hàng</summary>
                            <form class="payment-form" method="post" action="${pageContext.request.contextPath}/my-orders/pay"
                                  data-order-code="${o.orderCode}" data-bank="${bankCode}"
                                  data-account="${bankAccount}" data-account-name="${bankAccountName}">
                                <input type="hidden" name="orderCode" value="${o.orderCode}">
                                <fmt:formatNumber value="${o.totalAmount-o.paidAmount}" pattern="0" var="remainingAmount"/>
                                <fmt:formatNumber value="${o.purchaseType=='INSTALLMENT'&&o.paidAmount==0?o.downPayment:o.totalAmount-o.paidAmount}" pattern="0" var="defaultPaymentAmount"/>
                                <label>Số tiền thanh toán
                                    <input class="payment-amount" name="amount" type="number" min="1"
                                           max="${remainingAmount}" step="1"
                                           value="${defaultPaymentAmount}"
                                           required>
                                </label>
                                <label>Hình thức thanh toán
                                    <select name="method" class="payment-method">
                                        <option value="BANK_TRANSFER">QR / Chuyển khoản ngân hàng</option>
                                        <option value="CARD">Thẻ ngân hàng tại showroom</option>
                                        <option value="CASH">Tiền mặt khi nhận xe</option>
                                    </select>
                                </label>

                                <div class="bank-guide">
                                    <div class="qr-payment-panel">
                                        <c:choose>
                                            <c:when test="${qrConfigured}">
                                                <div class="qr-frame">
                                                    <img class="vietqr-image" alt="Mã QR thanh toán đơn ${o.orderCode}">
                                                    <span>VIETQR · SCAN TO PAY</span>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="qr-config-warning">Chưa cấu hình tài khoản QR trong payment.properties.</div>
                                            </c:otherwise>
                                        </c:choose>
                                        <div class="bank-details">
                                            <small>Ngân hàng</small><strong>${bankCode}</strong>
                                            <small>Số tài khoản</small><strong>${bankAccount}</strong>
                                            <small>Chủ tài khoản</small><strong>${bankAccountName}</strong>
                                            <small>Nội dung bắt buộc</small><strong>${o.orderCode}</strong>
                                        </div>
                                    </div>
                                    <label>Mã giao dịch hoặc số tham chiếu
                                        <input class="transaction-reference" name="transactionReference" placeholder="Ví dụ: FT232345678">
                                    </label>
                                    <small class="qr-note">QR tự cập nhật theo số tiền phía trên. Hãy kiểm tra đúng người nhận trước khi chuyển.</small>
                                </div>

                                <div class="method-note card-note">Thanh toán bằng thẻ được thực hiện trực tiếp tại showroom.</div>
                                <div class="method-note cash-note">Bạn thanh toán tiền mặt khi nhận xe; showroom sẽ cấp phiếu thu.</div>
                                <button class="primary">Gửi để showroom xác minh</button>
                                <small>Bấm nút này không tự xác nhận đã trả tiền. Doanh thu chỉ được ghi nhận sau khi nhân viên duyệt giao dịch.</small>
                            </form>
                        </details>
                    </c:if>

                    <c:if test="${o.status=='NEW'&&o.paidAmount==0&&o.latestPaymentRequest!='REQUESTED'}">
                        <form method="post" action="${pageContext.request.contextPath}/my-orders/cancel" onsubmit="return confirm('Bạn chắc chắn muốn hủy đơn?')">
                            <input type="hidden" name="orderCode" value="${o.orderCode}">
                            <button class="danger-link">Hủy đơn</button>
                        </form>
                    </c:if>
                </div>
            </article>
        </c:forEach>
        <c:if test="${empty orders}"><div class="empty">Bạn chưa có đơn hàng.</div></c:if>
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
document.querySelectorAll('.payment-form').forEach(form => {
    const method = form.querySelector('.payment-method');
    const amount = form.querySelector('.payment-amount');
    const bankGuide = form.querySelector('.bank-guide');
    const reference = form.querySelector('.transaction-reference');
    const qr = form.querySelector('.vietqr-image');
    const cardNote = form.querySelector('.card-note');
    const cashNote = form.querySelector('.cash-note');

    function updateQr() {
        if (!qr) return;
        const bank = form.dataset.bank;
        const account = form.dataset.account;
        const accountName = form.dataset.accountName;
        const orderCode = form.dataset.orderCode;
        const paymentAmount = Math.max(0, Math.round(Number(amount.value) || 0));
        qr.src = 'https://img.vietqr.io/image/'
            + encodeURIComponent(bank) + '-' + encodeURIComponent(account)
            + '-compact2.png?amount=' + paymentAmount
            + '&addInfo=' + encodeURIComponent(orderCode)
            + '&accountName=' + encodeURIComponent(accountName);
    }

    function toggleMethod() {
        const bank = method.value === 'BANK_TRANSFER';
        bankGuide.style.display = bank ? 'grid' : 'none';
        cardNote.style.display = method.value === 'CARD' ? 'block' : 'none';
        cashNote.style.display = method.value === 'CASH' ? 'block' : 'none';
        reference.required = bank;
        if (bank) updateQr();
    }

    method.addEventListener('change', toggleMethod);
    amount.addEventListener('input', updateQr);
    toggleMethod();
});
</script>
<script defer src="${pageContext.request.contextPath}/assets/js/racing-motion.js?v=20260808spotlight1"></script>
</body>
</html>
