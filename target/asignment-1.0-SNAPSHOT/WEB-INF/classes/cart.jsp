<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="Model.Cart, Model.CartItem, Model.WebModel, java.text.DecimalFormat" %>
<%
    Cart cart = (Cart) request.getAttribute("cart");
    if (cart == null) {
        cart = new Cart();
    }
    DecimalFormat formatter = new DecimalFormat("#,###");
    String error = (String) request.getAttribute("error");
    String success = (String) request.getAttribute("success");
%>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Giỏ hàng - Baobashop</title>
    <link rel="stylesheet" href="cart.css">
</head>
<body>
<div class="cart-container">
    <div class="cart-header">
        <h1>🛒 Giỏ hàng của bạn</h1>
        <div class="cart-count">
            <span><%= cart.getTotalItems() %> Sản phẩm</span>
        </div>
    </div>

    <div class="cart-content">
        <% if (error != null) { %>
        <div class="error-message">
            ❌ <%= error %>
        </div>
        <% } %>

        <% if (success != null) { %>
        <div class="success-message">
            ✅ <%= success %>
        </div>
        <% } %>

        <% if(cart.isEmpty()) { %>
        <div class="empty-cart">
            <h2>Giỏ hàng của bạn đang trống</h2>
            <p>Hãy thêm sản phẩm vào giỏ hàng để tiếp tục mua sắm!</p>
            <a href="${pageContext.request.contextPath}/trang-chu" class="btn-continue">
                🛍️ Tiếp tục mua sắm
            </a>
        </div>
        <% } else { %>
        <table class="cart-table">
            <thead>
            <tr>
                <th>Sản phẩm</th>
                <th>Đơn giá</th>
                <th>Size</th>
                <th>Số lượng</th>
                <th>Thành tiền</th>
                <th></th>
            </tr>
            </thead>
            <c:set var="currentLang" value="${sessionScope.lang != null ? sessionScope.lang : 'vi'}" />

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
                                <div class="product-name">${item.product.getDisplayTenAo(currentLang)}</div>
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
                <div class="total-label">Tổng cộng:</div>
                <div class="total-price"><%= formatter.format(cart.getTotalPrice()) %>đ</div>
            </div>
            <div class="cart-actions">
                <a href="${pageContext.request.contextPath}/trang-chu" class="btn-action btn-continue-shopping">
                    ← Tiếp tục mua sắm
                </a>
                <form action="${pageContext.request.contextPath}/cart" method="post" style="display: inline;">
                    <input type="hidden" name="action" value="clear">
                    <button type="submit" class="btn-action btn-clear"
                            onclick="return confirm('Bạn có chắc muốn xóa toàn bộ giỏ hàng?')">
                        🗑️ Xóa tất cả
                    </button>
                </form>
                <button onclick="proceedToCheckout()" class="btn-action btn-checkout">
                    Thanh toán →
                </button>
            </div>
        </div>
        <% } %>
    </div>
</div>

<script>
    // Validate và update số lượng
    function validateAndUpdate(productId, quantity, maxQuantity) {
        quantity = parseInt(quantity);

        if (isNaN(quantity) || quantity < 1) {
            alert('Số lượng phải lớn hơn 0!');
            location.reload();
            return;
        }

        if (quantity > maxQuantity) {
            alert('Số lượng vượt quá tồn kho! Kho chỉ còn ' + maxQuantity + ' sản phẩm.');
            location.reload();
            return;
        }

        updateQuantity(productId, quantity);
    }

    function updateQuantity(productId, quantity) {
        if (quantity < 1) {
            if (confirm('Bạn có muốn xóa sản phẩm này khỏi giỏ hàng?')) {
                removeItem(productId);
            }
            return;
        }

        const form = document.createElement('form');
        form.method = 'POST';
        form.action = '${pageContext.request.contextPath}/cart';

        const actionInput = document.createElement('input');
        actionInput.type = 'hidden';
        actionInput.name = 'action';
        actionInput.value = 'update';

        const productIdInput = document.createElement('input');
        productIdInput.type = 'hidden';
        productIdInput.name = 'productId';
        productIdInput.value = productId;

        const quantityInput = document.createElement('input');
        quantityInput.type = 'hidden';
        quantityInput.name = 'quantity';
        quantityInput.value = quantity;

        form.appendChild(actionInput);
        form.appendChild(productIdInput);
        form.appendChild(quantityInput);
        document.body.appendChild(form);
        form.submit();
    }

    function removeItem(productId) {
        if (!confirm('Bạn có chắc muốn xóa sản phẩm này?')) {
            return;
        }

        const form = document.createElement('form');
        form.method = 'POST';
        form.action = '${pageContext.request.contextPath}/cart';

        const actionInput = document.createElement('input');
        actionInput.type = 'hidden';
        actionInput.name = 'action';
        actionInput.value = 'remove';

        const productIdInput = document.createElement('input');
        productIdInput.type = 'hidden';
        productIdInput.name = 'productId';
        productIdInput.value = productId;

        form.appendChild(actionInput);
        form.appendChild(productIdInput);
        document.body.appendChild(form);
        form.submit();
    }

    function updateSize(productId, size) {
        // Có thể lưu size đã chọn vào session nếu cần
        console.log('Selected size for product ' + productId + ': ' + size);
    }

    // Kiểm tra trước khi thanh toán
    function proceedToCheckout() {
        const outOfStockRows = document.querySelectorAll('.out-of-stock-row');

        if (outOfStockRows.length > 0) {
            alert('⚠️ Một số sản phẩm trong giỏ hàng vượt quá số lượng tồn kho!\n\nVui lòng điều chỉnh số lượng hoặc xóa sản phẩm trước khi thanh toán.');
            return;
        }

        window.location.href = '${pageContext.request.contextPath}/checkout';
    }

    // Auto reload nếu có lỗi sau 3 giây
    window.addEventListener('DOMContentLoaded', function() {
        const errorMsg = document.querySelector('.error-message');
        if (errorMsg) {
            setTimeout(function() {
                const msgText = errorMsg.textContent;
                if (msgText.includes('vượt quá')) {
                    // Tự động reload để cập nhật số lượng
                }
            }, 3000);
        }
    });
</script>
</body>
</html>