<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!-- Thiết lập locale từ session -->
<fmt:setLocale value="${sessionScope.lang != null ? sessionScope.lang : 'vi'}" />
<fmt:setBundle basename="messages" />

<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/view/Header.css">

<style>
    .language-switcher {
        display: flex;
        gap: 10px;
        align-items: center;
    }
    .lang-btn {
        background: rgba(255, 255, 255, 0.2);
        border: 2px solid rgba(255, 255, 255, 0.3);
        color: white;
        padding: 8px 15px;
        border-radius: 20px;
        cursor: pointer;
        transition: all 0.3s ease;
        font-weight: 600;
        text-decoration: none;
        font-size: 14px;
    }
    .lang-btn:hover {
        background: rgba(255, 255, 255, 0.3);
        transform: scale(1.05);
    }
    .lang-btn.active {
        background: white;
        color: #7B68EE;
        border-color: white;
    }
</style>

<header>
    <img src="${pageContext.request.contextPath}/Assignment/Logo/logo.png" alt="Logo">
    <h1 class="slogan"><fmt:message key="header.slogan"/></h1>

    <div style="display: flex; align-items: center; gap: 15px;">
        <!-- Language Switcher -->
        <div class="language-switcher">
            <a href="${pageContext.request.contextPath}/lang?val=vi"
               class="lang-btn ${sessionScope.lang == 'vi' || empty sessionScope.lang ? 'active' : ''}"
               title="Tiếng Việt">
                🇻🇳 VI
            </a>
            <a href="${pageContext.request.contextPath}/lang?val=en"
               class="lang-btn ${sessionScope.lang == 'en' ? 'active' : ''}"
               title="English">
                🇬🇧 EN
            </a>
        </div>

        <!-- User Info -->
        <c:if test="${not empty currentUser}">
            <span style="color: white; font-size: 14px;">
                👤 ${currentUser.fullName}
            </span>
        </c:if>
    </div>
</header>