<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ page import="Model.User" %>
<%@ page import="jakarta.servlet.http.HttpServletResponse" %>

<!DOCTYPE html>
<html>
<head>
    <title>Quản lý sản phẩm</title>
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
                ➕ Thêm sản phẩm
            </a>

            <a href="${pageContext.request.contextPath}/admin-orders" class="btn-info">
                📋 Đơn hàng
            </a>

            <a href="${pageContext.request.contextPath}/admin-logs" class="btn-info">
                📊 Thống kê
            </a>
        </div>

        <div>
            <a href="${pageContext.request.contextPath}/trang-chu" class="btn-back">
                ← Trang chủ
            </a>
        </div>
    </div>

    <div class="container-admin">
        <h2>📦 Danh sách sản phẩm</h2>

        <c:if test="${not empty param.success}">
            <div class="message success">
                ✓ ${param.success}
            </div>
        </c:if>
        <c:if test="${not empty param.error}">
            <div class="message error">
                ⚠️ ${param.error}
            </div>
        </c:if>

        <div class="stats-container">
            <div class="stat-card">
                <div class="stat-icon">📦</div>
                <div class="stat-value">${danhSachAo.size()}</div>
                <div class="stat-label">Tổng sản phẩm</div>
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
                <div class="stat-label">Sản phẩm HOT</div>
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
                <div class="stat-label">Tổng tồn kho</div>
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
                <div class="stat-label">Sắp hết hàng</div>
            </div>
        </div>

        <c:choose>
            <c:when test="${empty danhSachAo}">
                <div class="empty-state">
                    <div style="font-size: 80px;">📭</div>
                    <h3>Chưa có sản phẩm nào</h3>
                    <p>Hãy thêm sản phẩm đầu tiên của bạn!</p>
                    <a href="${pageContext.request.contextPath}/admin-add" class="btn-add" style="display: inline-block; margin-top: 10px;">
                        ➕ Thêm sản phẩm
                    </a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-container">
                    <table class="product-table">
                        <thead>
                        <tr>
                            <th style="width: 60px;">ID</th>
                            <th style="width: 100px;">Hình ảnh</th>
                            <th>Tên áo</th>
                            <th style="width: 100px;">Chất liệu</th>
                            <th style="width: 100px;">Màu sắc</th>
                            <th style="width: 120px;">Size</th>
                            <th style="width: 100px;">Số lượng</th>
                            <th style="width: 120px;">Giá</th>
                            <th style="width: 90px;">HOT</th>
                            <th style="width: 180px;">Thao tác</th>
                        </tr>
                        </thead>
                        <!-- CẬP NHẬT PHẦN HIỂN THỊ TRONG BẢNG ADMIN -->
                        <!-- Thay thế phần tbody trong admin-crud.jsp -->

                        <tbody>
                        <c:forEach items="${danhSachAo}" var="ao">
                            <tr>
                                <td><strong>#${ao.id}</strong></td>
                                <td>
                                    <img src="${pageContext.request.contextPath}${ao.hinhAnh}"
                                         alt="${ao.tenAo}"
                                         onclick="window.location.href='${pageContext.request.contextPath}/admin-detail?id=${ao.id}'"
                                         title="Click để xem chi tiết">
                                </td>
                                <td style="text-align: left; font-weight: 600;">
                                    <!-- ✅ HIỂN THỊ CẢ TIẾNG VIỆT VÀ TIẾNG ANH -->
                                    <div style="margin-bottom: 5px;">
                                        🇻🇳 ${ao.tenAo}
                                    </div>
                                    <c:if test="${not empty ao.tenAo_EN}">
                                        <div style="font-size: 12px; color: #666;">
                                            🇬🇧 ${ao.tenAo_EN}
                                        </div>
                                    </c:if>
                                </td>
                                <td>
                                    <!-- ✅ CHẤT LIỆU 2 NGÔN NGỮ -->
                                    <div>${ao.chatLieu}</div>
                                    <c:if test="${not empty ao.chatLieu_EN}">
                                        <div style="font-size: 11px; color: #666;">(${ao.chatLieu_EN})</div>
                                    </c:if>
                                </td>
                                <td>
                                    <!-- ✅ MÀU SẮC 2 NGÔN NGỮ -->
                                    <span style="padding: 4px 10px; background-color: #f0f0f0; border-radius: 10px; font-size: 12px; display: block; margin-bottom: 3px;">
                                            ${ao.mauAo}
                                    </span>
                                    <c:if test="${not empty ao.mauAo_EN}">
                <span style="font-size: 10px; color: #666;">
                        ${ao.mauAo_EN}
                </span>
                                    </c:if>
                                </td>
                                <td style="font-size: 12px;">${ao.sizeAo}</td>
                                <td>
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
                                <td class="price">
                                    <fmt:formatNumber value="${ao.gia}" pattern="#,###"/>đ
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/admin-toggle-hot?id=${ao.id}"
                                       class="btn-hot ${ao.hot ? 'active' : ''}"
                                       title="${ao.hot ? 'Bỏ đánh dấu HOT' : 'Đánh dấu HOT'}">
                                            ${ao.hot ? '🔥 HOT' : '⭐ Hot'}
                                    </a>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/admin-edit?id=${ao.id}"
                                       class="btn-edit"
                                       title="<fmt:message key='admin.edit'/>">
                                        ✏️ <fmt:message key="admin.edit"/>
                                    </a>
                                    <a href="${pageContext.request.contextPath}/admin-delete?id=${ao.id}"
                                       class="btn-delete"
                                       onclick="return confirm('<fmt:message key="admin.confirm_delete"/>')"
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

    // Confirm delete with product name
    document.querySelectorAll('.btn-delete').forEach(function(btn) {
        btn.addEventListener('click', function(e) {
            if (!confirm(this.getAttribute('onclick').replace('return confirm(\'', '').replace('\')', ''))) {
                e.preventDefault();
            }
        });
    });
    // Hover effect for table rows
    document.querySelectorAll('.product-table tbody tr').forEach(function(row) {
        row.addEventListener('mouseenter', function() {
            this.style.backgroundColor = '#f0f8ff';
        });
        row.addEventListener('mouseleave', function() {
            this.style.backgroundColor = '';
        });
    });
</script>
</body>
</html>