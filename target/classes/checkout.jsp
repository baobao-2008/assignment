<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Thanh toán</title>
    <link rel="stylesheet" href="check.css">
</head>
<body>
<div class="checkout-container">
    <!-- Header -->
    <div class="checkout-header">
        <h1>Thanh toán đơn hàng</h1>
        <a href="${pageContext.request.contextPath}/cart" class="btn-back">← Quay lại giỏ hàng</a>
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
            <h2>Thông tin giao hàng</h2>
            <form action="${pageContext.request.contextPath}/place-order" method="post">
                <!-- Họ tên -->
                <div class="form-group">
                    <label for="fullName">Họ và tên <span class="required">*</span></label>
                    <input type="text"
                           id="fullName"
                           name="fullName"
                           value="${sessionScope.currentUser.fullName}"
                           required
                           placeholder="Nhập họ và tên">
                </div>

                <!-- Email -->
                <div class="form-group">
                    <label for="email">Email <span class="required">*</span></label>
                    <input type="email"
                           id="email"
                           name="email"
                           required
                           placeholder="example@email.com"
                           pattern="[a-z0-9._%+-]+@[a-z0-9.-]+\.[a-z]{2,}$">
                    <small style="color: #7f8c8d;">Email để nhận xác nhận đơn hàng</small>
                </div>

                <!-- Email -->
                <div class="form-group">
                    <label for="email">Email <span class="required">*</span></label>
                    <input type="email"
                           id="email"
                           name="email"
                           required
                           placeholder="example@gmail.com">
                    <small style="color: #7f8c8d; font-size: 13px;">📧 Email nhận thông báo đơn hàng</small>
                </div>

                <!-- Số điện thoại -->
                <div class="form-group">
                    <label for="phone">Số điện thoại <span class="required">*</span></label>
                    <input type="tel"
                           id="phone"
                           name="phone"
                           required
                           placeholder="0xxxxxxxxx"
                           pattern="[0-9]{10,11}">
                </div>

                <!-- Địa chỉ -->
                <div class="form-group">
                    <label for="address">Địa chỉ giao hàng <span class="required">*</span></label>
                    <textarea id="address"
                              name="address"
                              required
                              rows="3"
                              placeholder="Số nhà, tên đường, phường/xã, quận/huyện, tỉnh/thành phố"></textarea>
                </div>

                <!-- Ghi chú -->
                <div class="form-group">
                    <label for="notes">Ghi chú (không bắt buộc)</label>
                    <textarea id="notes"
                              name="notes"
                              rows="3"
                              placeholder="Ghi chú về đơn hàng, ví dụ: giao hàng giờ hành chính"></textarea>
                </div>

                <!-- Phương thức thanh toán -->
                <div class="form-group">
                    <label>Phương thức thanh toán <span class="required">*</span></label>
                    <div class="payment-methods">
                        <label class="payment-option">
                            <input type="radio" name="paymentMethod" value="cod" checked>
                            <div class="payment-label">
                                <strong>💵 Thanh toán khi nhận hàng (COD)</strong>
                                <small>Thanh toán bằng tiền mặt khi nhận hàng</small>
                            </div>
                        </label>

                        <label class="payment-option">
                            <input type="radio" name="paymentMethod" value="bank">
                            <div class="payment-label">
                                <strong>🏦 Chuyển khoản ngân hàng</strong>
                                <small>Chuyển khoản trước, giao hàng sau khi đã nhận tiền</small>
                            </div>
                        </label>
                    </div>
                </div>

                <!-- Submit Button -->
                <button type="submit" class="btn-submit">Đặt hàng</button>
            </form>
        </div>

        <!-- Order Summary -->
        <div class="order-summary">
            <h2>Đơn hàng của bạn</h2>

            <c:set var="currentLang" value="${sessionScope.lang != null ? sessionScope.lang : 'vi'}" />

            <div class="order-items">
                <c:forEach var="item" items="${sessionScope.cart.items}">
                    <div class="order-item">
                        <img src="${pageContext.request.contextPath}${item.product.hinhAnh}"
                             alt="${item.product.getDisplayTenAo(currentLang)}"
                             onerror="this.src='${pageContext.request.contextPath}/Assignment/placeholder.png'">
                        <div class="item-info">
                            <!-- ✅ TÊN SẢN PHẨM THEO NGÔN NGỮ -->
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
                    <span>Tạm tính:</span>
                    <span><fmt:formatNumber value="${sessionScope.cart.totalPrice}" pattern="#,##0"/>đ</span>
                </div>
                <div class="total-row">
                    <span>Phí vận chuyển:</span>
                    <span class="text-success">Miễn phí</span>
                </div>
                <div class="total-row total-final">
                    <span>Tổng cộng:</span>
                    <span><fmt:formatNumber value="${sessionScope.cart.totalPrice}" pattern="#,##0"/>đ</span>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
    // Validate form trước khi submit
    document.querySelector('form').addEventListener('submit', function(e) {
        const phone = document.getElementById('phone').value;
        const email = document.getElementById('email').value;

        // Validate phone number
        if (!/^[0-9]{10,11}$/.test(phone)) {
            e.preventDefault();
            alert('Số điện thoại không hợp lệ! Vui lòng nhập 10-11 số.');
            return false;
        }

        // Validate email
        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            e.preventDefault();
            alert('Email không hợp lệ! Vui lòng nhập đúng định dạng email.');
            return false;
        }

        return true;
    });
</script>
</body>
</html>