<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<head>
    <title>Chi tiết sản phẩm</title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="trangchu.css">
    <link rel="stylesheet" href="detail.css">

</head>
<body>
<div class="container">
    <jsp:include page="view/header.jsp"/>

    <div class="detail-container">
        <div class="detail-content">
            <div class="detail-image">
                <img src="${pageContext.request.contextPath}${ao.hinhAnh}" alt="${ao.tenAo}">
            </div>

            <div class="detail-info">
                <h2>${ao.tenAo}</h2>

                <div class="info-row">
                    <span class="info-label">Mã sản phẩm:</span>
                    <span class="info-value">#${ao.id}</span>
                </div>

                <div class="info-row">
                    <span class="info-label">Chất liệu:</span>
                    <span class="info-value">${ao.chatLieu}</span>
                </div>

                <div class="info-row">
                    <span class="info-label">Màu sắc:</span>
                    <span class="info-value">${ao.mauAo}</span>
                </div>

                <div class="info-row">
                    <span class="info-label">Size:</span>
                    <span class="info-value">${ao.sizeAo}</span>
                </div>

                <div class="info-row">
                    <span class="info-label">Tình trạng:</span>
                    <c:choose>
                        <c:when test="${ao.soLuong > 20}">
                            <span class="stock-status in-stock">✓ Còn hàng (${ao.soLuong} sản phẩm)</span>
                        </c:when>
                        <c:when test="${ao.soLuong > 0}">
                            <span class="stock-status low-stock">⚠ Sắp hết (${ao.soLuong} sản phẩm)</span>
                        </c:when>
                        <c:otherwise>
                            <span class="stock-status out-of-stock">✗ Hết hàng</span>
                        </c:otherwise>
                    </c:choose>
                </div>

                <div class="price">
                    <fmt:formatNumber value="${ao.gia}" pattern="#,###"/>đ
                </div>

                <div style="margin-top: 30px;">
                    <a href="${pageContext.request.contextPath}/trang-chu" class="btn-back">← Quay lại trang chủ</a>
                </div>
            </div>
        </div>

        <div class="description-box">
            <h3>📝 Mô tả sản phẩm</h3>
            <p>
                ${ao.tenAo} được làm từ chất liệu ${ao.chatLieu} cao cấp, mang lại cảm giác mềm mại,
                thoáng mát khi mặc. Sản phẩm có màu ${ao.mauAo} thời trang, dễ dàng phối đồ.
                Với các size ${ao.sizeAo}, sản phẩm phù hợp với nhiều vóc dáng khác nhau.
            </p>
        </div>
    </div>

    <jsp:include page="view/footer.jsp"/>
</div>

</body>
</html>