<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!-- Thiết lập locale -->
<fmt:setLocale value="${sessionScope.lang != null ? sessionScope.lang : 'vi'}" />
<fmt:setBundle basename="messages" />

<!-- Khai báo biến ngôn ngữ -->
<c:set var="currentLang" value="${sessionScope.lang != null ? sessionScope.lang : 'vi'}" />

<!DOCTYPE html>
<html lang="${currentLang}">
<head>
    <title><fmt:message key="admin.list_title"/></title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/admincrud.css">
</head>
<body>
<div class="container">
    <jsp:include page="view/header.jsp"/>

    <div class="admin-nav">
        <div style="display: flex; gap: 10px;">
            <a href="${pageContext.request.contextPath}/admin-add" class="btn-add">
                <fmt:message key="admin.add_new"/>
            </a>
            <a href="${pageContext.request.contextPath}/admin-orders" class="btn-info">
                <fmt:message key="admin.order_btn"/>
            </a>
            <a href="${pageContext.request.contextPath}/admin-logs" class="btn-info">
                 <fmt:message key="admin.stats_btn"/>
            </a>
        </div>
        <div>
            <a href="${pageContext.request.contextPath}/trang-chu" class="btn-back">
                 <fmt:message key="admin.back_home"/>
            </a>
        </div>
    </div>

    <div class="container-admin">
        <h2><fmt:message key="admin.list_title"/></h2>

        <c:if test="${not empty param.success}">
            <div class="message success">
                ✓ <fmt:message key="admin.success"/>
            </div>
        </c:if>
        <c:if test="${not empty param.error}">
            <div class="message error">
                ⚠️ <fmt:message key="admin.error"/>
            </div>
        </c:if>

        <!-- Statistics Cards -->
        <div class="stats-container">
            <div class="stat-card">
                <div class="stat-icon">📦</div>
                <div class="stat-value">${danhSachAo.size()}</div>
                <div class="stat-label"><fmt:message key="admin.total_products"/></div>
            </div>
            <div class="stat-card">
                <div class="stat-icon">🔥</div>
                <div class="stat-value">
                    <c:set var="hotCount" value="0"/>
                    <c:forEach items="${danhSachAo}" var="ao">
                        <c:if test="${ao.hot}">
                            <c:set var="hotCount" value="${hotCount + 1}"/>
                        </c:if>
                    </c:forEach>
                    ${hotCount}
                </div>
                <div class="stat-label"><fmt:message key="admin.hot_products"/></div>
            </div>
            <div class="stat-card">
                <div class="stat-icon">📊</div>
                <div class="stat-value">
                    <c:set var="totalStock" value="0"/>
                    <c:forEach items="${danhSachAo}" var="ao">
                        <c:set var="totalStock" value="${totalStock + ao.soLuong}"/>
                    </c:forEach>
                    ${totalStock}
                </div>
                <div class="stat-label"><fmt:message key="admin.total_stock"/></div>
            </div>
            <div class="stat-card">
                <div class="stat-icon">⚠️</div>
                <div class="stat-value">
                    <c:set var="lowStock" value="0"/>
                    <c:forEach items="${danhSachAo}" var="ao">
                        <c:if test="${ao.soLuong <= 20}">
                            <c:set var="lowStock" value="${lowStock + 1}"/>
                        </c:if>
                    </c:forEach>
                    ${lowStock}
                </div>
                <div class="stat-label"><fmt:message key="admin.low_stock"/></div>
            </div>
        </div>

        <c:choose>
            <c:when test="${empty danhSachAo}">
                <div class="empty-state">
                    <div style="font-size: 80px;">📭</div>
                    <h3>
                        <c:choose>
                            <c:when test="${currentLang == 'en'}">No products yet</c:when>
                            <c:otherwise>Chưa có sản phẩm nào</c:otherwise>
                        </c:choose>
                    </h3>
                    <p>
                        <c:choose>
                            <c:when test="${currentLang == 'en'}">Add your first product!</c:when>
                            <c:otherwise>Hãy thêm sản phẩm đầu tiên của bạn!</c:otherwise>
                        </c:choose>
                    </p>
                    <a href="${pageContext.request.contextPath}/admin-add" class="btn-add"
                       style="display: inline-block; margin-top: 10px;">
                        ➕ <fmt:message key="admin.add_new"/>
                    </a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-container">
                    <table class="product-table">
                        <thead>
                        <tr>
                            <th style="width: 60px;">ID</th>
                            <th style="width: 100px;"><fmt:message key="admin.col_img"/></th>
                            <th><fmt:message key="admin.col_name"/></th>
                            <th style="width: 120px;"><fmt:message key="admin.col_material"/></th>
                            <th style="width: 120px;"><fmt:message key="admin.col_color"/></th>
                            <th style="width: 120px;"><fmt:message key="admin.col_size"/></th>
                            <th style="width: 100px;"><fmt:message key="admin.col_stock"/></th>
                            <th style="width: 120px;"><fmt:message key="admin.col_price"/></th>
                            <th style="width: 90px;"><fmt:message key="admin.col_hot"/></th>
                            <th style="width: 200px;"><fmt:message key="admin.col_action"/></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach items="${danhSachAo}" var="ao">
                            <tr>
                                <td><strong>#${ao.id}</strong></td>
                                <td>
                                    <img src="${pageContext.request.contextPath}${ao.hinhAnh}"
                                         alt="${ao.getDisplayTenAo(currentLang)}"
                                         onclick="window.location.href='${pageContext.request.contextPath}/admin-detail?id=${ao.id}'"
                                         title="Click để xem chi tiết"
                                         style="cursor: pointer;">
                                </td>

                                <!-- TÊN SẢN PHẨM: Hiển thị theo ngôn ngữ -->
                                <td style="text-align: left; font-weight: 600;">
                                        ${ao.getDisplayTenAo(currentLang)}
                                </td>

                                <!-- CHẤT LIỆU: Hiển thị theo ngôn ngữ -->
                                <td style="text-align: center;">
                                        ${ao.getDisplayChatLieu(currentLang)}
                                </td>

                                <!-- MÀU SẮC: Hiển thị theo ngôn ngữ -->
                                <td style="text-align: center;">
                                    <div style="padding: 4px 10px; background-color: #f0f0f0; border-radius: 10px; font-size: 12px;">
                                            ${ao.getDisplayMauAo(currentLang)}
                                    </div>
                                </td>

                                <td style="font-size: 12px; text-align: center;">${ao.sizeAo}</td>

                                <td style="text-align: center;">
                                    <c:choose>
                                        <c:when test="${ao.soLuong > 50}">
                                            <span class="stock-status stock-high">${ao.soLuong}</span>
                                        </c:when>
                                        <c:when test="${ao.soLuong > 20}">
                                            <span class="stock-status stock-medium">${ao.soLuong}</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="stock-status stock-low">${ao.soLuong}</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>

                                <td class="price" style="text-align: right;">
                                    <fmt:formatNumber value="${ao.gia}" pattern="#,###"/>đ
                                </td>

                                <td style="text-align: center;">
                                    <a href="${pageContext.request.contextPath}/admin-toggle-hot?id=${ao.id}"
                                       class="btn-hot ${ao.hot ? 'active' : ''}"
                                       title="${ao.hot ? 'Bỏ đánh dấu HOT' : 'Đánh dấu HOT'}">
                                            ${ao.hot ? '🔥 HOT' : '⭐'}
                                    </a>
                                </td>

                                <td style="text-align: center;">
                                    <a href="${pageContext.request.contextPath}/admin-edit?id=${ao.id}"
                                       class="btn-edit"
                                       title="<fmt:message key='admin.edit'/>">
                                        ✏️ <fmt:message key="admin.edit"/>
                                    </a>
                                    <a href="${pageContext.request.contextPath}/admin-delete?id=${ao.id}"
                                       class="btn-delete"
                                       onclick="return confirm('<c:choose><c:when test="${currentLang == 'en'}">Are you sure you want to delete this product?\n\nThis action cannot be undone!</c:when><c:otherwise>⚠️ Bạn có chắc chắn muốn xóa sản phẩm \"${ao.tenAo}\" không?\n\nHành động này không thể hoàn tác!</c:otherwise></c:choose>')"
                                    title="<fmt:message key='admin.delete'/>">
                                    🗑️ <fmt:message key="admin.delete"/>
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <jsp:include page="view/footer.jsp"/>
</div>

<script>
    // Auto hide success/error messages after 5 seconds
    setTimeout(function() {
        const messages = document.querySelectorAll('.message');
        messages.forEach(function(msg) {
            msg.style.transition = 'opacity 0.5s';
            msg.style.opacity = '0';
            setTimeout(function() {
                msg.remove();
            }, 500);
        });
    }, 5000);

    // Hover effect for table rows
    document.querySelectorAll('.product-table tbody tr').forEach(function(row) {
        row.addEventListener('mouseenter', function() {
            this.style.backgroundColor = '#f8f9fa';
        });
        row.addEventListener('mouseleave', function() {
            this.style.backgroundColor = '';
        });
    });
</script>
</body>
</html>