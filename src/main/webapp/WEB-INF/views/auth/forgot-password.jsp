<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Quên mật khẩu | Car Store</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/store.css?v=20260728background6">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/customer-auth.css?v=20260808authmotion4">
</head>
<body class="switch-auth-body">
<header class="header">
    <a class="logo" href="${pageContext.request.contextPath}/home"><span>CB</span>Car Store</a>
    <a class="auth-home-link" href="${pageContext.request.contextPath}/login">← Trở lại đăng nhập</a>
</header>
<main class="auth-switch-page password-reset-page">
    <div class="auth-motion-scene" aria-hidden="true"><i></i><i></i><i></i><i></i><i></i><b></b></div>
    <div class="password-reset-shell">
        <section class="password-reset-form-panel">
            <form class="switch-auth-form reset-form" method="post" action="${pageContext.request.contextPath}/forgot-password">
                <div class="form-brand"><span>CB</span><b>DRIVER ID</b></div>
                <p class="form-kicker">ACCOUNT RECOVERY / 03</p>
                <h1>Quên mật khẩu</h1>
                <p class="form-subtitle">Nhập email đã đăng ký. Chúng tôi sẽ gửi đường dẫn bảo mật để bạn tạo mật khẩu mới.</p>

                <c:if test="${not empty success}"><div class="store-alert success"><c:out value="${success}"/></div></c:if>
                <c:if test="${not empty error}"><div class="store-alert error"><c:out value="${error}"/></div></c:if>

                <label class="switch-field"><span>Email tài khoản</span><div><i>@</i><input name="email" type="email" autocomplete="email" value="<c:out value='${submittedEmail}'/>" placeholder="Nhập địa chỉ email" required></div></label>
                <button class="switch-submit" type="submit"><span>Gửi liên kết đặt lại</span><b>→</b></button>
                <a class="reset-back-link" href="${pageContext.request.contextPath}/login">Tôi đã nhớ mật khẩu</a>
                <small class="auth-safe">✓ Liên kết hết hạn sau 30 phút và chỉ dùng được một lần</small>
            </form>
        </section>
        <aside class="password-reset-visual">
            <div class="panel-number">03</div>
            <p>PIT CREW SECURITY</p>
            <h2>Khôi phục<br>Driver ID</h2>
            <span>Car Store không bao giờ gửi lại mật khẩu cũ. Bạn sẽ tự tạo một mật khẩu hoàn toàn mới.</span>
            <div class="reset-security-badge"><b>30</b><span>phút<br>hiệu lực</span></div>
        </aside>
    </div>
</main>
</body>
</html>
