<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="login.css">
    <title>Đăng nhập - Baobashop</title>
</head>
<body>
<div class="login-container">
    <div class="login-header">
        <img src="${pageContext.request.contextPath}/Assignment/Logo/logo.png" alt="Logo">
        <h1>Đăng nhập</h1>
        <p>Chào mừng bạn trở lại! 👋</p>
    </div>

    <div class="login-body">
        <c:if test="${not empty error}">
            <div class="error-message">
                    ${error}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="post">
            <div class="form-group">
                <label for="username">Tên đăng nhập</label>
                <div class="input-wrapper">
                    <input type="text"
                           id="username"
                           name="username"
                           value="${username}"
                           required
                           placeholder="Nhập tên đăng nhập"
                           autofocus>
                </div>
            </div>

            <div class="form-group">
                <label for="password">Mật khẩu</label>
                <div class="input-wrapper">
                    <input type="password"
                           id="password"
                           name="password"
                           required
                           placeholder="Nhập mật khẩu">
                </div>
            </div>

            <div class="form-options">
                <label class="remember-me">
                    <input type="checkbox"
                           name="rememberMe"
                    ${rememberMe ? 'checked' : ''}>
                    <span>Ghi nhớ đăng nhập</span>
                </label>
            </div>

            <button type="submit" class="btn-login">Đăng nhập</button>
        </form>

        <div class="login-info">
            <p>📌 Tài khoản demo:</p>
            <div class="demo-list">
                <div class="demo-item">
                    <span>Admin: admin / baobao123</span>
                    <button type="button" class="btn-try" onclick="fillLogin('admin', 'baobao123')">Thử</button>
                </div>
                <div class="demo-item">
                    <span>Staff SP: staffsanpham / baobao123</span>
                    <button type="button" class="btn-try" onclick="fillLogin('staffsanpham', 'baobao123')">Thử</button>
                </div>
                <div class="demo-item">
                    <span>Staff HD: staffhoadon / baobao123</span>
                    <button type="button" class="btn-try" onclick="fillLogin('staffhoadon', 'baobao123')">Thử</button>
                </div>
                <div class="demo-item">
                    <span>Viewer: viewer / baobao123</span>
                    <button type="button" class="btn-try" onclick="fillLogin('viewer', 'baobao123')">Thử</button>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
    function fillLogin(username, password) {
        document.getElementById('username').value = username;
        document.getElementById('password').value = password;
    }
</script>
</body>
</html>