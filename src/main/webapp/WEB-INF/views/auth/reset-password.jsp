<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Đặt mật khẩu mới | Car Store</title>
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
            <c:choose>
                <c:when test="${validToken}">
                    <form class="switch-auth-form reset-form" method="post" action="${pageContext.request.contextPath}/reset-password">
                        <input type="hidden" name="token" value="<c:out value='${token}'/>">
                        <div class="form-brand"><span>CB</span><b>DRIVER ID</b></div>
                        <p class="form-kicker">NEW PASSWORD / 04</p>
                        <h1>Mật khẩu mới</h1>
                        <p class="form-subtitle">Tạo mật khẩu mới có ít nhất 8 ký tự cho tài khoản Car Store.</p>
                        <c:if test="${not empty error}"><div class="store-alert error"><c:out value="${error}"/></div></c:if>
                        <label class="switch-field"><span>Mật khẩu mới</span><div><i>●</i><input name="password" type="password" autocomplete="new-password" minlength="8" placeholder="Tối thiểu 8 ký tự" required></div></label>
                        <label class="switch-field"><span>Nhập lại mật khẩu</span><div><i>●</i><input name="confirmPassword" type="password" autocomplete="new-password" minlength="8" placeholder="Nhập lại mật khẩu" required></div></label>
                        <button class="switch-submit" type="submit"><span>Lưu mật khẩu mới</span><b>→</b></button>
                        <small class="auth-safe">✓ Sau khi lưu, liên kết này sẽ tự động hết hiệu lực</small>
                    </form>
                </c:when>
                <c:otherwise>
                    <div class="switch-auth-form reset-form reset-invalid">
                        <div class="form-brand"><span>CB</span><b>DRIVER ID</b></div>
                        <p class="form-kicker">LINK EXPIRED</p>
                        <h1>Liên kết hết hạn</h1>
                        <div class="store-alert error">Liên kết không hợp lệ, đã được sử dụng hoặc đã quá 30 phút.</div>
                        <a class="switch-submit reset-action-link" href="${pageContext.request.contextPath}/forgot-password"><span>Gửi yêu cầu mới</span><b>→</b></a>
                        <a class="reset-back-link" href="${pageContext.request.contextPath}/login">Trở lại đăng nhập</a>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
        <aside class="password-reset-visual reset-password-visual">
            <div class="panel-number">04</div>
            <p>SECURE RESTART</p>
            <h2>Mật khẩu mới.<br>Hành trình mới.</h2>
            <span>Token chỉ lưu dưới dạng mã băm trong cơ sở dữ liệu và không thể dùng lại sau khi đổi mật khẩu.</span>
            <div class="reset-security-badge"><b>1×</b><span>chỉ dùng<br>một lần</span></div>
        </aside>
    </div>
</main>
</body>
</html>
