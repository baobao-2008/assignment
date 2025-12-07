<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html>
<head>
    <title>Quản lý Banner</title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/admincrud.css">
</head>
<body>
<div class="container">
    <jsp:include page="view/header.jsp"/>

    <div class="admin-nav">
        <div style="display: flex; gap: 10px;">
            <a href="${pageContext.request.contextPath}/admin-add" class="btn-add">➕ Thêm SP</a>
            <a href="${pageContext.request.contextPath}/admin-orders" class="btn-info">📋 Đơn hàng</a>
            <a href="${pageContext.request.contextPath}/admin-logs" class="btn-info">📊 Thống kê</a>
            <a href="${pageContext.request.contextPath}/admin-banner" class="btn-info" style="background-color: #9b59b6 !important;">🖼️ Banner</a>
        </div>
        <div>
            <a href="${pageContext.request.contextPath}/trang-chu" class="btn-back">← Trang chủ</a>
        </div>
    </div>

    <div class="container-admin">
        <h2 style="margin-bottom: 20px;">🖼️ Quản lý Banner</h2>

        <c:if test="${not empty param.success}">
            <div class="message success">✓ Thao tác thành công</div>
        </c:if>
        <c:if test="${not empty param.error}">
            <div class="message error">⚠️ Có lỗi xảy ra</div>
        </c:if>

        <div style="background: white; padding: 20px; border-radius: 8px; margin-bottom: 20px; box-shadow: 0 2px 5px rgba(0,0,0,0.1);">
            <h3 style="margin-top: 0;">➕ Thêm Banner mới</h3>
            <form action="${pageContext.request.contextPath}/admin-banner-add" method="post" enctype="multipart/form-data" style="display: flex; gap: 10px; align-items: center;">
                <input type="text" name="title" placeholder="Tiêu đề banner" required style="padding: 10px; width: 300px; border: 1px solid #ddd; border-radius: 5px;">
                <input type="file" name="image" accept="image/*" required style="padding: 8px;">
                <button type="submit" class="btn-add">Upload Ngay</button>
            </form>
        </div>

        <div class="table-container">
            <table class="product-table">
                <thead>
                <tr>
                    <th>Hình ảnh</th>
                    <th>Tiêu đề</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${banners}" var="b">
                    <tr>
                        <td>
                            <img src="${pageContext.request.contextPath}${b.imagePath}" style="width: 200px; height: auto; border-radius: 5px; object-fit: cover;">
                        </td>
                        <td>${b.title}</td>
                        <td>
                                <span style="padding: 5px 10px; border-radius: 15px;
                                        background: ${b.visible ? '#d4edda' : '#f8d7da'};
                                        color: ${b.visible ? '#155724' : '#721c24'}; font-weight: bold;">
                                        ${b.visible ? 'Đang hiện' : 'Đang ẩn'}
                                </span>
                        </td>
                        <td>
                            <a href="${pageContext.request.contextPath}/admin-banner-toggle?id=${b.id}" class="btn-edit" style="background-color: #3498db;">
                                    ${b.visible ? '🙈 Ẩn' : '👁️ Hiện'}
                            </a>
                            <a href="${pageContext.request.contextPath}/admin-banner-delete?id=${b.id}"
                               class="btn-delete" onclick="return confirm('Bạn chắc chắn muốn xóa banner này?')">🗑️ Xóa</a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
    <jsp:include page="view/footer.jsp"/>
</div>
</body>
</html>