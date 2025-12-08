<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!-- Thiết lập locale -->
<fmt:setLocale value="${sessionScope.lang != null ? sessionScope.lang : 'vi'}" />
<fmt:setBundle basename="messages" />

<!-- ✅ QUAN TRỌNG: Khai báo biến ngôn ngữ -->
<c:set var="currentLang" value="${sessionScope.lang != null ? sessionScope.lang : 'vi'}" />

<!DOCTYPE html>
<html lang="${currentLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="cart.title"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/cart.css">
</head>
<body>
<div class="container">
    <jsp:include page="view/header.jsp"/>

    <div class="cart-container">
        <div class="cart-header">
            <h1><fmt:message key="cart.title"/></h1>
            <div class="cart-count">
                <c:choose>
                    <c:when test="${not empty cart && cart.totalQuantity > 0}">
                        ${cart.totalQuantity}
                        <c:choose>
                            <c:when test="${currentLang == 'en'}">items</c:when>
                            <c:otherwise>sản phẩm</c:otherwise>
                        </c:choose>
                    </c:when>
                    <c:otherwise>
                        0
                        <c:choose>
                            <c:when test="${currentLang == 'en'}">items</c:when>
                            <c:otherwise>sản phẩm</c:otherwise>
                        </c:choose>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="cart-content">
            <c:choose>
                <c:when test="${empty cart || cart.isEmpty()}">
                    <div class="empty-cart">
                        <div style="font-size: 80px;">🛒</div>
                        <h2><fmt:message key="cart.empty"/></h2>
                        <a href="${pageContext.request.contextPath}/trang-chu" class="btn-continue">
                            <fmt:message key="cart.continue"/>
                        </a>
                    </div>
                </c:when>
                <c:otherwise>
                    <table class="cart-table">
                        <thead>
                        <tr>
                            <th><fmt:message key="cart.product"/></th>
                            <th><fmt:message key="cart.price"/></th>
                            <th><fmt:message key="cart.quantity"/></th>
                            <th><fmt:message key="cart.total"/></th>
                            <th><fmt:message key="cart.action"/></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${cart.items}">
                            <tr>
                                <td>
                                    <div class="product-info">
                                        <img src="${pageContext.request.contextPath}${item.product.hinhAnh}"
                                             alt="${item.product.getDisplayTenAo(currentLang)}"
                                             onerror="this.src='${pageContext.request.contextPath}/Assignment/placeholder.png'">
                                        <div>
                                            <!-- ✅ TÊN SẢN PHẨM THEO NGÔN NGỮ -->
                                            <div class="product-name">
                                                    ${item.product.getDisplayTenAo(currentLang)}
                                            </div>
                                            <div class="product-details">
                                                <c:choose>
                                                    <c:when test="${currentLang == 'en'}">
                                                        Color: ${item.product.getDisplayMauAo(currentLang)} | Size: ${item.selectedSize}
                                                    </c:when>
                                                    <c:otherwise>
                                                        Màu: ${item.product.getDisplayMauAo(currentLang)} | Size: ${item.selectedSize}
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>
                                    </div>
                                </td>
                                <td>
                                    <div class="price">
                                        <fmt:formatNumber value="${item.product.gia}" pattern="#,###"/>đ
                                    </div>
                                </td>
                                <td>
                                    <form action="${pageContext.request.contextPath}/cart" method="post"
                                          style="display: inline;">
                                        <input type="hidden" name="action" value="update">
                                        <input type="hidden" name="productId" value="${item.product.id}">
                                        <input type="hidden" name="size" value="${item.selectedSize}">
                                        <div class="quantity-control">
                                            <button type="button"
                                                    onclick="changeQuantity(this, -1, ${item.product.soLuong})">
                                                -
                                            </button>
                                            <input type="number"
                                                   name="quantity"
                                                   value="${item.quantity}"
                                                   min="1"
                                                   max="${item.product.soLuong}"
                                                   onchange="this.form.submit()">
                                            <button type="button"
                                                    onclick="changeQuantity(this, 1, ${item.product.soLuong})">
                                                +
                                            </button>
                                        </div>
                                    </form>
                                </td>
                                <td>
                                    <div class="price">
                                        <fmt:formatNumber value="${item.totalPrice}" pattern="#,###"/>đ
                                    </div>
                                </td>
                                <td>
                                    <form action="${pageContext.request.contextPath}/cart" method="post"
                                          style="display: inline;">
                                        <input type="hidden" name="action" value="remove">
                                        <input type="hidden" name="productId" value="${item.product.id}">
                                        <input type="hidden" name="size" value="${item.selectedSize}">
                                        <button type="submit" class="btn-remove"
                                                onclick="return confirm('<c:choose><c:when test="${currentLang == 'en'}">Are you sure you want to remove this product?</c:when><c:otherwise>Bạn có chắc muốn xóa sản phẩm này?</c:otherwise></c:choose>')">
                                            <fmt:message key="cart.delete"/>
                                        </button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>

                    <div class="cart-summary">
                        <div class="summary-info">
                            <div class="total-label"><fmt:message key="cart.sum_total"/>:</div>
                            <div class="total-price">
                                <fmt:formatNumber value="${cart.totalPrice}" pattern="#,###"/>đ
                            </div>
                        </div>
                        <div class="cart-actions">
                            <form action="${pageContext.request.contextPath}/cart" method="post"
                                  style="display: inline;">
                                <input type="hidden" name="action" value="clear">
                                <button type="submit" class="btn-action btn-clear"
                                        onclick="return confirm('<c:choose><c:when test="${currentLang == 'en'}">Are you sure you want to clear the entire cart?</c:when><c:otherwise>Bạn có chắc muốn xóa toàn bộ giỏ hàng?</c:otherwise></c:choose>')">
                                    <fmt:message key="cart.clear"/>
                                </button>
                            </form>
                            <a href="${pageContext.request.contextPath}/checkout" class="btn-action btn-checkout">
                                <fmt:message key="cart.payment"/>
                            </a>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <jsp:include page="view/footer.jsp"/>
</div>

<script>
    function changeQuantity(button, change, maxStock) {
        const input = button.parentElement.querySelector('input[type="number"]');
        let newValue = parseInt(input.value) + change;

        if (newValue < 1) newValue = 1;
        if (newValue > maxStock) {
            <c:choose>
            <c:when test="${currentLang == 'en'}">
            alert('Quantity cannot exceed stock (' + maxStock + ')');
            </c:when>
            <c:otherwise>
            alert('Số lượng không được vượt quá tồn kho (' + maxStock + ')');
            </c:otherwise>
            </c:choose>
            return;
        }

        input.value = newValue;
        input.form.submit();
    }
</script>
</body>
</html>