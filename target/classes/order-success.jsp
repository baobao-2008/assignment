<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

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
    <title><fmt:message key="success.title"/> - Baobashop</title>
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

            <h1><fmt:message key="success.title"/></h1>
            <p class="success-message">
                <fmt:message key="success.message"/>
            </p>

            <c:if test="${not empty orderInfo}">
                <div class="order-details">
                    <h2>
                        <c:choose>
                            <c:when test="${currentLang == 'en'}">📋 Order Information</c:when>
                            <c:otherwise>📋 Thông tin đơn hàng</c:otherwise>
                        </c:choose>
                    </h2>

                    <div class="detail-row">
                        <span class="label">
                            <c:choose>
                                <c:when test="${currentLang == 'en'}">Order Code:</c:when>
                                <c:otherwise>Mã đơn hàng:</c:otherwise>
                            </c:choose>
                        </span>
                        <span class="value"><strong>${orderInfo.orderCode}</strong></span>
                    </div>

                    <div class="detail-row">
                        <span class="label">
                            <c:choose>
                                <c:when test="${currentLang == 'en'}">Recipient:</c:when>
                                <c:otherwise>Người nhận:</c:otherwise>
                            </c:choose>
                        </span>
                        <span class="value">${orderInfo.customerName}</span>
                    </div>

                    <div class="detail-row">
                        <span class="label">Email:</span>
                        <span class="value">${orderInfo.customerEmail}</span>
                    </div>

                    <div class="detail-row">
                        <span class="label">
                            <c:choose>
                                <c:when test="${currentLang == 'en'}">Phone:</c:when>
                                <c:otherwise>Số điện thoại:</c:otherwise>
                            </c:choose>
                        </span>
                        <span class="value">${orderInfo.customerPhone}</span>
                    </div>

                    <div class="detail-row">
                        <span class="label">
                            <c:choose>
                                <c:when test="${currentLang == 'en'}">Shipping Address:</c:when>
                                <c:otherwise>Địa chỉ giao hàng:</c:otherwise>
                            </c:choose>
                        </span>
                        <span class="value">${orderInfo.shippingAddress}</span>
                    </div>

                    <div class="detail-row">
                        <span class="label">
                            <c:choose>
                                <c:when test="${currentLang == 'en'}">Payment Method:</c:when>
                                <c:otherwise>Phương thức thanh toán:</c:otherwise>
                            </c:choose>
                        </span>
                        <span class="value">
                            <c:choose>
                                <c:when test="${orderInfo.paymentMethod == 'cod'}">
                                    <fmt:message key="checkout.cod"/>
                                </c:when>
                                <c:otherwise>
                                    <fmt:message key="checkout.banking"/>
                                </c:otherwise>
                            </c:choose>
                        </span>
                    </div>

                    <div class="detail-row total">
                        <span class="label">
                            <c:choose>
                                <c:when test="${currentLang == 'en'}">Total Amount:</c:when>
                                <c:otherwise>Tổng tiền:</c:otherwise>
                            </c:choose>
                        </span>
                        <span class="value">
                            <fmt:formatNumber value="${orderInfo.totalAmount}" type="currency"
                                              currencySymbol="₫" groupingUsed="true"/>
                        </span>
                    </div>
                </div>

                <div class="email-notification">
                    <p>
                        <c:choose>
                            <c:when test="${currentLang == 'en'}">
                                📧 We have sent an order confirmation email to <strong>${orderInfo.customerEmail}</strong>
                            </c:when>
                            <c:otherwise>
                                📧 Chúng tôi đã gửi email xác nhận đơn hàng đến <strong>${orderInfo.customerEmail}</strong>
                            </c:otherwise>
                        </c:choose>
                    </p>
                    <p class="note">
                        <c:choose>
                            <c:when test="${currentLang == 'en'}">
                                Please check your inbox or spam folder.
                            </c:when>
                            <c:otherwise>
                                Vui lòng kiểm tra hộp thư đến hoặc thư rác của bạn.
                            </c:otherwise>
                        </c:choose>
                    </p>
                </div>
            </c:if>

            <div class="next-steps">
                <h3>
                    <c:choose>
                        <c:when test="${currentLang == 'en'}">📦 Next Steps</c:when>
                        <c:otherwise>📦 Bước tiếp theo</c:otherwise>
                    </c:choose>
                </h3>
                <ul>
                    <c:choose>
                        <c:when test="${currentLang == 'en'}">
                            <li>We will process and confirm your order within 24 hours</li>
                            <li>You will receive a notification when the order is handed to the carrier</li>
                            <li>Expected delivery time: 3-5 business days</li>
                        </c:when>
                        <c:otherwise>
                            <li>Chúng tôi sẽ xử lý và xác nhận đơn hàng trong vòng 24 giờ</li>
                            <li>Bạn sẽ nhận được thông báo khi đơn hàng được giao cho đơn vị vận chuyển</li>
                            <li>Thời gian giao hàng dự kiến: 3-5 ngày làm việc</li>
                        </c:otherwise>
                    </c:choose>
                </ul>
            </div>

            <div class="action-buttons">
                <a href="${pageContext.request.contextPath}/trang-chu" class="btn-continue">
                    <fmt:message key="success.back"/>
                </a>
                <a href="#" onclick="window.print(); return false;" class="btn-print">
                    <c:choose>
                        <c:when test="${currentLang == 'en'}">Print Order</c:when>
                        <c:otherwise>In đơn hàng</c:otherwise>
                    </c:choose>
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
                method: 'GET'
            });
        }, 3000);
    });
</script>
</body>
</html>