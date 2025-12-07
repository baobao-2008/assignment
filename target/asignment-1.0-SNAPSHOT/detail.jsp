<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!-- Thiết lập locale -->
<fmt:setLocale value="${sessionScope.lang != null ? sessionScope.lang : 'vi'}" />
<fmt:setBundle basename="messages" />

<!-- ✅ Biến lưu ngôn ngữ hiện tại -->
<c:set var="currentLang" value="${sessionScope.lang != null ? sessionScope.lang : 'vi'}" />

<!DOCTYPE html>
<html lang="${currentLang}">
<head>
    <title>${ao.getDisplayTenAo(currentLang)} - Chi tiết sản phẩm</title>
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
                <img src="${pageContext.request.contextPath}${ao.hinhAnh}"
                     alt="${ao.getDisplayTenAo(currentLang)}">
            </div>

            <div class="detail-info">
                <!-- ✅ TÊN SẢN PHẨM THEO NGÔN NGỮ -->
                <h2>${ao.getDisplayTenAo(currentLang)}</h2>

                <div class="info-row">
                    <span class="info-label">
                        <c:choose>
                            <c:when test="${currentLang == 'en'}">Product ID:</c:when>
                            <c:otherwise>Mã sản phẩm:</c:otherwise>
                        </c:choose>
                    </span>
                    <span class="info-value">#${ao.id}</span>
                </div>

                <div class="info-row">
                    <span class="info-label"><fmt:message key="filter.material"/>:</span>
                    <!-- ✅ CHẤT LIỆU THEO NGÔN NGỮ -->
                    <span class="info-value">${ao.getDisplayChatLieu(currentLang)}</span>
                </div>

                <div class="info-row">
                    <span class="info-label"><fmt:message key="filter.color"/>:</span>
                    <!-- ✅ MÀU SẮC THEO NGÔN NGỮ -->
                    <span class="info-value">${ao.getDisplayMauAo(currentLang)}</span>
                </div>

                <div class="info-row">
                    <span class="info-label"><fmt:message key="filter.size"/>:</span>
                    <span class="info-value">${ao.sizeAo}</span>
                </div>

                <div class="info-row">
                    <span class="info-label"><fmt:message key="detail.stock"/>:</span>
                    <c:choose>
                        <c:when test="${ao.soLuong > 20}">
                            <span class="stock-status in-stock">
                                <c:choose>
                                    <c:when test="${currentLang == 'en'}">
                                        ✓ In Stock (${ao.soLuong} items)
                                    </c:when>
                                    <c:otherwise>
                                        ✓ Còn hàng (${ao.soLuong} sản phẩm)
                                    </c:otherwise>
                                </c:choose>
                            </span>
                        </c:when>
                        <c:when test="${ao.soLuong > 0}">
                            <span class="stock-status low-stock">
                                <c:choose>
                                    <c:when test="${currentLang == 'en'}">
                                        ⚠ Low Stock (${ao.soLuong} left)
                                    </c:when>
                                    <c:otherwise>
                                        ⚠ Sắp hết (${ao.soLuong} sản phẩm)
                                    </c:otherwise>
                                </c:choose>
                            </span>
                        </c:when>
                        <c:otherwise>
                            <span class="stock-status out-of-stock">
                                ✗ <fmt:message key="home.out_stock"/>
                            </span>
                        </c:otherwise>
                    </c:choose>
                </div>

                <div class="price">
                    <fmt:formatNumber value="${ao.gia}" pattern="#,###"/>₫
                </div>

                <div style="margin-top: 30px;">
                    <a href="${pageContext.request.contextPath}/trang-chu" class="btn-back">
                        ← <fmt:message key="detail.back"/>
                    </a>
                </div>
            </div>
        </div>

        <div class="description-box">
            <h3>📝 <fmt:message key="detail.desc"/></h3>
            <p>
                <c:choose>
                    <c:when test="${currentLang == 'en'}">
                        ${ao.getDisplayTenAo(currentLang)} is made from premium ${ao.getDisplayChatLieu(currentLang)}
                        fabric, providing a soft and breathable feel. The product comes in ${ao.getDisplayMauAo(currentLang)}
                        color, easy to mix and match. Available in sizes ${ao.sizeAo}, suitable for various body types.
                    </c:when>
                    <c:otherwise>
                        ${ao.getDisplayTenAo(currentLang)} được làm từ chất liệu ${ao.getDisplayChatLieu(currentLang)}
                        cao cấp, mang lại cảm giác mềm mại, thoáng mát khi mặc. Sản phẩm có màu ${ao.getDisplayMauAo(currentLang)}
                        thời trang, dễ dàng phối đồ. Với các size ${ao.sizeAo}, sản phẩm phù hợp với nhiều vóc dáng khác nhau.
                    </c:otherwise>
                </c:choose>
            </p>
        </div>
    </div>

    <jsp:include page="view/footer.jsp"/>
</div>
</body>
</html>