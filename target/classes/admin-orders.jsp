<%--
  Created by IntelliJ IDEA.
  User: ADMIN
  Date: 07/12/2025
  Time: 10:44 SA
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Quản lý đơn hàng</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/admincrud.css">
</head>
<body>
<div class="container">
    <jsp:include page="view/header.jsp"/>

    <div class="admin-nav">
        <h2 style="color: white; margin: 0;">📋 Quản lý hóa đơn</h2>
        <a href="${pageContext.request.contextPath}/admin-crud" class="btn-back">Quản lý Sản phẩm</a>
        <a href="${pageContext.request.contextPath}/admin-logs" class="btn-back">Lịch sử & Thống kê</a>
    </div>

    <div class="container-admin">
        <table class="product-table">
            <thead>
            <tr>
                <th>Mã ĐH</th>
                <th>Khách hàng</th>
                <th>Ngày đặt</th>
                <th>Tổng tiền</th>
                <th>Trạng thái</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${listOrders}" var="o">
                <tr>
                    <td><strong>${o.orderCode}</strong></td>
                    <td>${o.customerName}</td>
                    <td><fmt:formatDate value="${o.orderDate}" pattern="dd/MM/yyyy HH:mm"/></td>
                    <td style="color: #e74c3c; font-weight: bold;">
                        <fmt:formatNumber value="${o.totalAmount}" type="currency" currencySymbol="₫"/>
                    </td>
                    <td>
                            <span style="padding: 5px 10px; border-radius: 15px; background: #e3f2fd; color: #1976d2;">
                                    ${o.status}
                            </span>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>
</body>
</html>