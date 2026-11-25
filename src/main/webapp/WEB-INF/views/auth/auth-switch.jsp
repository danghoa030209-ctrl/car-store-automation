<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>${initialRegister?'Đăng ký':'Đăng nhập'}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/store.css?v=20260728background6">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/customer-auth.css?v=20260808authmotion4">
</head>
<body class="switch-auth-body">
<header class="header">
    <a class="logo" href="${pageContext.request.contextPath}/home"><span>CB</span>Car Store</a>
    <a class="auth-home-link" href="${pageContext.request.contextPath}/home">← Trở lại showroom</a>
</header>

<main class="auth-switch-page">
    <div class="auth-motion-scene" aria-hidden="true"><i></i><i></i><i></i><i></i><i></i><b></b></div>
    <div id="authSwitchShell" class="auth-switch-shell animated-auth-shell">
        <input id="authModeToggle" class="auth-mode-toggle" type="checkbox"
               aria-label="Chuyển giữa đăng nhập và đăng ký" ${initialRegister?'checked':''}>
        <div class="auth-form-stack">
            <section class="auth-view auth-login-view">
                <form class="switch-auth-form" method="post" action="${pageContext.request.contextPath}/login">
                    <input type="hidden" name="redirect" value="<c:out value='${param.redirect}'/>">
                    <div class="form-brand"><span>CB</span><b>DRIVER ID</b></div>
                    <p class="form-kicker">MEMBER ACCESS / 01</p>
                    <h1>Đăng nhập</h1>
                    <p class="form-subtitle">Tiếp tục hành trình cùng Car Store.</p>

                    <c:if test="${not empty param.registered}"><div class="store-alert success">Đăng ký thành công. Hãy đăng nhập.</div></c:if>
                    <c:if test="${param.reset=='success'}"><div class="store-alert success">Đổi mật khẩu thành công. Bạn có thể đăng nhập ngay.</div></c:if>
                    <c:if test="${not initialRegister and not empty error}"><div class="store-alert error">${error}</div></c:if>
                    <c:if test="${param.facebook=='not-configured'}"><div class="store-alert error">Đăng nhập Facebook chưa được cấu hình.</div></c:if>
                    <c:if test="${param.facebook=='cancelled'}"><div class="store-alert error">Phiên đăng nhập Facebook không hợp lệ.</div></c:if>

                    <c:choose>
                        <c:when test="${facebookConfigured}">
                            <a class="social-login" href="${pageContext.request.contextPath}/auth/facebook"><b>f</b><span>Tiếp tục với Facebook</span></a>
                        </c:when>
                        <c:otherwise><span class="social-login disabled"><b>f</b><span>Facebook chưa cấu hình</span></span></c:otherwise>
                    </c:choose>
                    <div class="switch-divider"><span>hoặc đăng nhập bằng email</span></div>

                    <label class="switch-field"><span>Email</span><div><i>@</i><input name="email" type="email" autocomplete="email" placeholder="Nhập địa chỉ email" required></div></label>
                    <label class="switch-field"><span>Mật khẩu</span><div><i>●</i><input name="password" type="password" autocomplete="current-password" placeholder="Nhập mật khẩu" required></div></label>
                    <div class="forgot-password-row"><a href="${pageContext.request.contextPath}/forgot-password">Quên mật khẩu?</a></div>
                    <button class="switch-submit"><span>Đăng nhập</span><b>→</b></button>
                    <small class="auth-safe">✓ Đăng nhập an toàn vào garage cá nhân</small>
                </form>
            </section>

            <section class="auth-view auth-register-view">
                <form class="switch-auth-form register-form" method="post" action="${pageContext.request.contextPath}/register">
                    <div class="form-brand"><span>CB</span><b>NEW DRIVER</b></div>
                    <p class="form-kicker">MEMBER REGISTRATION / 02</p>
                    <h1>Tạo tài khoản</h1>
                    <p class="form-subtitle">Gia nhập Car Store và bắt đầu hành trình của bạn.</p>

                    <c:if test="${initialRegister and not empty error}"><div class="store-alert error">${error}</div></c:if>

                    <div class="register-fields">
                        <label class="switch-field"><span>Họ và tên</span><div><i>◆</i><input name="fullName" autocomplete="name" placeholder="Nhập họ và tên" required></div></label>
                        <label class="switch-field"><span>Số điện thoại</span><div><i>☎</i><input name="phone" autocomplete="tel" placeholder="Nhập số điện thoại" required></div></label>
                        <label class="switch-field field-wide"><span>Email</span><div><i>@</i><input name="email" type="email" autocomplete="email" placeholder="Nhập địa chỉ email" required></div></label>
                        <label class="switch-field"><span>Mật khẩu</span><div><i>●</i><input name="password" type="password" autocomplete="new-password" minlength="8" placeholder="Tối thiểu 8 ký tự" required></div></label>
                        <label class="switch-field"><span>Nhập lại mật khẩu</span><div><i>●</i><input name="confirmPassword" type="password" autocomplete="new-password" minlength="8" placeholder="Nhập lại mật khẩu" required></div></label>
                    </div>
                    <button class="switch-submit"><span>Đăng ký thành viên</span><b>→</b></button>
                    <small class="auth-safe">✓ Thông tin của bạn được bảo vệ an toàn</small>
                </form>
            </section>
        </div>

        <aside class="auth-red-panel sliding-red-panel">
            <div class="panel-content panel-to-register">
                <div class="panel-number">02</div>
                <p>NEW DRIVER</p>
                <h2>Chào<br>tay đua mới!</h2>
                <span>Tạo tài khoản để lưu xe yêu thích, đặt lịch lái thử và theo dõi đơn hàng.</span>
                <button class="panel-switch-button" type="button" data-auth-show="register">Tạo tài khoản <b>→</b></button>
            </div>
            <div class="panel-content panel-to-login">
                <div class="panel-number">01</div>
                <p>MEMBER LOGIN</p>
                <h2>Đã là<br>thành viên?</h2>
                <span>Đăng nhập để quay lại garage, lịch lái thử và những mẫu xe bạn đã lưu.</span>
                <button class="panel-switch-button" type="button" data-auth-show="login">Đăng nhập ngay <b>→</b></button>
            </div>
            <div class="panel-track"><i></i><i></i><i></i><i></i><i></i></div>
        </aside>
    </div>
</main>
<script defer src="${pageContext.request.contextPath}/assets/js/auth-switch.js?v=20260728a2"></script>
</body>
</html>
