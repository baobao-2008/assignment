<%--
  Created by IntelliJ IDEA.
  User: ADMIN
  Date: 07/12/2025
  Time: 10:45 SA
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lịch sử hệ thống</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/admincrud.css">
    <style>
        .split-container { display: flex; gap: 20px; }
        .panel { background: white; padding: 20px; border-radius: 8px; flex: 1; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }
        .log-item { border-left: 4px solid #ddd; padding-left: 10px; margin-bottom: 10px; }
        .log-INSERT { border-color: #2ecc71; }
        .log-UPDATE { border-color: #f1c40f; }
        .log-DELETE { border-color: #e74c3c; }
    </style>
</head>
<body>
<div class="container">
    <jsp:include page="view/header.jsp"/>

    <div class="admin-nav">
        <h2 style="color: white; margin: 0;">📊 Thống kê & Lịch sử</h2>
        <a href="${pageContext.request.contextPath}/admin-crud" class="btn-back">Quản lý Sản phẩm</a>
        <a href="${pageContext.request.contextPath}/admin-orders" class="btn-back">Quản lý Đơn hàng</a>
    </div>

    <div class="container-admin">
        <div class="split-container">
            <div class="panel">
                <h3 style="color: #d35400;">🏆 Top 5 Sản phẩm bán chạy nhất</h3>
                <table class="product-table">
                    <thead><tr><th>Ảnh</th><th>Tên sản phẩm</th><th>Giá</th></tr></thead>
                    <tbody>
                    <c:forEach items="${top5Sold}" var="p" varStatus="status">
                        <tr>
                            <td>
                                <span style="font-weight: bold; font-size: 20px; margin-right: 10px;">#${status.index + 1}</span>
                                <img src="${pageContext.request.contextPath}${p.hinhAnh}" width="50">
                            </td>
                            <td>${p.tenAo}</td>
                            <td><fmt:formatNumber value="${p.gia}" pattern="#,###"/>đ</td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>

            <div class="panel">
                <h3 style="color: #2c3e50;">📜 Lịch sử thay đổi sản phẩm</h3>
                <div style="max-height: 500px; overflow-y: auto;">
                    <c:forEach items="${logs}" var="log">
                        <div class="log-item log-${log.actionType}">
                            <div style="font-weight: bold;">
                                [${log.actionType}] ${log.productName}
                            </div>
                            <div style="font-size: 13px; color: #666;">
                                👤 ${log.performedBy} - 🕒 <fmt:formatDate value="${log.logDate}" pattern="dd/MM HH:mm"/>
                            </div>
                            <div style="font-size: 13px;">${log.description}</div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>