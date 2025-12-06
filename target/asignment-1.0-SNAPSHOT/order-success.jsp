<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Đặt hàng thành công - Baobashop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/Header.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/order-success.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/footer.css">
</head>
<body>
<div class="container">
    <!-- Include Header -->
    <jsp:include page="view/header.jsp"/>

    <div class="success-container">
        <div class="success-card">
            <div class="success-icon">
                <div class="checkmark">✓</div>
            </div>

            <h1>Đặt hàng thành công!</h1>
            <p class="success-message">
                Cảm ơn bạn đã đặt hàng tại Baobashop. Chúng tôi đã nhận được đơn hàng của bạn.
            </p>

            <c:if test="${not empty orderInfo}">
                <div class="order-details">
                    <h2>📋 Thông tin đơn hàng</h2>

                    <div class="detail-row">
                        <span class="label">Mã đơn hàng:</span>
                        <span class="value"><strong>${orderInfo.orderCode}</strong></span>
                    </div>

                    <div class="detail-row">
                        <span class="label">Người nhận:</span>
                        <span class="value">${orderInfo.customerName}</span>
                    </div>

                    <div class="detail-row">
                        <span class="label">Email:</span>
                        <span class="value">${orderInfo.customerEmail}</span>
                    </div>

                    <div class="detail-row">
                        <span class="label">Số điện thoại:</span>
                        <span class="value">${orderInfo.customerPhone}</span>
                    </div>

                    <div class="detail-row">
                        <span class="label">Địa chỉ giao hàng:</span>
                        <span class="value">${orderInfo.shippingAddress}</span>
                    </div>

                    <div class="detail-row">
                        <span class="label">Phương thức thanh toán:</span>
                        <span class="value">${orderInfo.paymentMethod}</span>
                    </div>

                    <div class="detail-row total">
                        <span class="label">Tổng tiền:</span>
                        <span class="value">
                            <fmt:formatNumber value="${orderInfo.totalAmount}" type="currency"
                                              currencySymbol="₫" groupingUsed="true"/>
                        </span>
                    </div>
                </div>

                <div class="email-notification">
                    <p>
                        📧 Chúng tôi đã gửi email xác nhận đơn hàng đến <strong>${orderInfo.customerEmail}</strong>
                    </p>
                    <p class="note">
                        Vui lòng kiểm tra hộp thư đến hoặc thư rác của bạn.
                    </p>
                </div>
            </c:if>

            <div class="next-steps">
                <h3>📦 Bước tiếp theo</h3>
                <ul>
                    <li>Chúng tôi sẽ xử lý và xác nhận đơn hàng trong vòng 24 giờ</li>
                    <li>Bạn sẽ nhận được thông báo khi đơn hàng được giao cho đơn vị vận chuyển</li>
                    <li>Thời gian giao hàng dự kiến: 3-5 ngày làm việc</li>
                </ul>
            </div>

            <div class="action-buttons">
                <a href="${pageContext.request.contextPath}/trang-chu" class="btn-continue">
                    Tiếp tục mua sắm
                </a>
                <a href="#" onclick="window.print(); return false;" class="btn-print">
                    In đơn hàng
                </a>
            </div>
        </div>
    </div>

    <!-- Include Footer -->
    <jsp:include page="view/footer.jsp"/>
</div>

<script>
    // Xóa thông tin đơn hàng khỏi session sau khi hiển thị
    window.addEventListener('load', function() {
        setTimeout(function() {
            fetch('${pageContext.request.contextPath}/clear-order-info', {
                method: 'POST'
            });
        }, 3000);
    });
</script>
</body>
</html>