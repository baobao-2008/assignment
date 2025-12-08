<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>

<!-- Thiết lập locale -->
<fmt:setLocale value="${sessionScope.lang != null ? sessionScope.lang : 'vi'}" />
<fmt:setBundle basename="messages" />

<!-- Khai báo biến ngôn ngữ -->
<c:set var="currentLang" value="${sessionScope.lang != null ? sessionScope.lang : 'vi'}" />

<!DOCTYPE html>
<html lang="${currentLang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="checkout.title"/></title>
    <link rel="stylesheet" href="check.css">
</head>
<body>
<!-- Include Header -->
<jsp:include page="view/header.jsp"/>

<div class="checkout-container">
    <!-- Header -->
    <div class="checkout-header">
        <h1><fmt:message key="checkout.title"/></h1>
        <a href="${pageContext.request.contextPath}/cart" class="btn-back">
            ← <fmt:message key="checkout.back_cart"/>
        </a>
    </div>

    <!-- Error Message -->
    <c:if test="${not empty error}">
        <div class="error-message">
                ${error}
        </div>
    </c:if>

    <div class="checkout-content">
        <!-- Form Section -->
        <div class="checkout-form">
            <h2><fmt:message key="checkout.info"/></h2>
            <form action="${pageContext.request.contextPath}/place-order" method="post">

                <!-- Họ tên -->
                <div class="form-group">
                    <label for="fullName">
                        <fmt:message key="checkout.fullname"/>
                        <span class="required">*</span>
                    </label>
                    <input type="text"
                           id="fullName"
                           name="fullName"
                           value="${sessionScope.currentUser.fullName}"
                           required
                           placeholder="<fmt:message key='checkout.fullname'/>">
                </div>

                <!-- Email -->
                <div class="form-group">
                    <label for="email">
                        <fmt:message key="checkout.email"/>
                        <span class="required">*</span>
                    </label>
                    <input type="email"
                           id="email"
                           name="email"
                           required
                           placeholder="example@gmail.com">
                    <small style="color: #7f8c8d; font-size: 13px;">
                        <c:choose>
                            <c:when test="${currentLang == 'en'}">
                                📧 Email for order notifications
                            </c:when>
                            <c:otherwise>
                                📧 Email nhận thông báo đơn hàng
                            </c:otherwise>
                        </c:choose>
                    </small>
                </div>

                <!-- Số điện thoại -->
                <div class="form-group">
                    <label for="phone">
                        <fmt:message key="checkout.phone"/>
                        <span class="required">*</span>
                    </label>
                    <input type="tel"
                           id="phone"
                           name="phone"
                           required
                           placeholder="0xxxxxxxxx"
                           pattern="[0-9]{10,11}">
                </div>

                <!-- Địa chỉ -->
                <div class="form-group">
                    <label for="address">
                        <fmt:message key="checkout.address"/>
                        <span class="required">*</span>
                    </label>
                    <textarea id="address"
                              name="address"
                              required
                              rows="3"
                              placeholder="<c:choose><c:when test='${currentLang == "en"}'>House number, street, ward, district, city</c:when><c:otherwise>Số nhà, tên đường, phường/xã, quận/huyện, tỉnh/thành phố</c:otherwise></c:choose>"></textarea>
                </div>

                <!-- Ghi chú -->
                <div class="form-group">
                    <label for="notes">
                        <fmt:message key="checkout.note"/>
                        <c:if test="${currentLang == 'en'}"> (optional)</c:if>
                        <c:if test="${currentLang == 'vi'}"> (không bắt buộc)</c:if>
                    </label>
                    <textarea id="notes"
                              name="notes"
                              rows="3"
                              placeholder="<fmt:message key='checkout.note'/>"></textarea>
                </div>

                <!-- Phương thức thanh toán -->
                <div class="form-group">
                    <label>
                        <fmt:message key="checkout.payment_method"/>
                        <span class="required">*</span>
                    </label>
                    <div class="payment-methods">
                        <label class="payment-option">
                            <input type="radio" name="paymentMethod" value="cod" checked>
                            <div class="payment-label">
                                <strong>💵 <fmt:message key="checkout.cod"/></strong>
                                <small>
                                    <c:choose>
                                        <c:when test="${currentLang == 'en'}">
                                            Pay with cash upon delivery
                                        </c:when>
                                        <c:otherwise>
                                            Thanh toán bằng tiền mặt khi nhận hàng
                                        </c:otherwise>
                                    </c:choose>
                                </small>
                            </div>
                        </label>

                        <label class="payment-option">
                            <input type="radio" name="paymentMethod" value="bank">
                            <div class="payment-label">
                                <strong>🏦 <fmt:message key="checkout.banking"/></strong>
                                <small>
                                    <c:choose>
                                        <c:when test="${currentLang == 'en'}">
                                            Transfer first, deliver after payment received
                                        </c:when>
                                        <c:otherwise>
                                            Chuyển khoản trước, giao hàng sau khi đã nhận tiền
                                        </c:otherwise>
                                    </c:choose>
                                </small>
                            </div>
                        </label>
                    </div>
                </div>

                <!-- Submit Button -->
                <button type="submit" class="btn-submit">
                    <fmt:message key="checkout.confirm"/>
                </button>
            </form>
        </div>

        <!-- Order Summary -->
        <div class="order-summary">
            <h2><fmt:message key="checkout.summary"/></h2>

            <div class="order-items">
                <c:forEach var="item" items="${sessionScope.cart.items}">
                    <div class="order-item">
                        <img src="${pageContext.request.contextPath}${item.product.hinhAnh}"
                             alt="${item.product.getDisplayTenAo(currentLang)}"
                             onerror="this.src='${pageContext.request.contextPath}/Assignment/placeholder.png'">
                        <div class="item-info">
                            <!-- TÊN SẢN PHẨM THEO NGÔN NGỮ -->
                            <h4>${item.product.getDisplayTenAo(currentLang)}</h4>
                            <p>
                                <c:choose>
                                    <c:when test="${currentLang == 'en'}">
                                        Color: ${item.product.getDisplayMauAo(currentLang)} | Size: ${item.selectedSize}
                                    </c:when>
                                    <c:otherwise>
                                        Màu: ${item.product.getDisplayMauAo(currentLang)} | Size: ${item.selectedSize}
                                    </c:otherwise>
                                </c:choose>
                            </p>
                            <p>
                                <c:choose>
                                    <c:when test="${currentLang == 'en'}">
                                        Quantity: ${item.quantity}
                                    </c:when>
                                    <c:otherwise>
                                        Số lượng: ${item.quantity}
                                    </c:otherwise>
                                </c:choose>
                            </p>
                        </div>
                        <div class="item-price">
                            <fmt:formatNumber value="${item.totalPrice}" pattern="#,##0"/>đ
                        </div>
                    </div>
                </c:forEach>
            </div>

            <div class="order-totals">
                <div class="total-row">
                    <span>
                        <c:choose>
                            <c:when test="${currentLang == 'en'}">Subtotal:</c:when>
                            <c:otherwise>Tạm tính:</c:otherwise>
                        </c:choose>
                    </span>
                    <span><fmt:formatNumber value="${sessionScope.cart.totalPrice}" pattern="#,##0"/>đ</span>
                </div>
                <div class="total-row">
                    <span>
                        <c:choose>
                            <c:when test="${currentLang == 'en'}">Shipping:</c:when>
                            <c:otherwise>Phí vận chuyển:</c:otherwise>
                        </c:choose>
                    </span>
                    <span class="text-success">
                        <c:choose>
                            <c:when test="${currentLang == 'en'}">Free</c:when>
                            <c:otherwise>Miễn phí</c:otherwise>
                        </c:choose>
                    </span>
                </div>
                <div class="total-row total-final">
                    <span><fmt:message key="checkout.total"/>:</span>
                    <span><fmt:formatNumber value="${sessionScope.cart.totalPrice}" pattern="#,##0"/>đ</span>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- Include Footer -->
<jsp:include page="view/footer.jsp"/>

<script>
    // Validate form trước khi submit
    document.querySelector('form').addEventListener('submit', function(e) {
        const phone = document.getElementById('phone').value;
        const email = document.getElementById('email').value;
        const lang = '${currentLang}';

        // Validate phone number
        if (!/^[0-9]{10,11}$/.test(phone)) {
            e.preventDefault();
            if (lang === 'en') {
                alert('Invalid phone number! Please enter 10-11 digits.');
            } else {
                alert('Số điện thoại không hợp lệ! Vui lòng nhập 10-11 số.');
            }
            return false;
        }

        // Validate email
        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            e.preventDefault();
            if (lang === 'en') {
                alert('Invalid email! Please enter a valid email format.');
            } else {
                alert('Email không hợp lệ! Vui lòng nhập đúng định dạng email.');
            }
            return false;
        }

        return true;
    });
</script>
</body>
</html>