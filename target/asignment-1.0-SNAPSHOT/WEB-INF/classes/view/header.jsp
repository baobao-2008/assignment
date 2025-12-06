<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/view/Header.css">
<header>
    <img src="${pageContext.request.contextPath}/Assignment/Logo/logo.png" alt="Logo">
    <h1 class="slogan">Mềm – mát – mặc là thích</h1>
    <div style="display: flex; align-items: center; gap: 15px;">
        <c:if test="${not empty currentUser}">
                <span style="color: white; font-size: 14px;">
                    👤 ${currentUser.fullName}
                </span>
        </c:if>
    </div>
</header>
