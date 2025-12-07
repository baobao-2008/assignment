<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mềm - Mát - Mặc là thích</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/trangchu.css">
</head>
<body>
<div class="container">

    <!-- Header -->
    <jsp:include page="view/header.jsp"/>

    <!-- NAVIGATION -->
    <nav>
        <ul>
            <li><a href="${pageContext.request.contextPath}/trang-chu">Trang chủ</a></li>
            <li><a href="#thuong-hieu">Thương hiệu</a></li>
            <li><a href="#chinh-sach">Chính sách</a></li>
        </ul>

        <div style="display: flex; align-items: center; gap: 20px;">
            <!-- Nút lọc -->
            <span class="loc" onclick="toggleFilter()"
                  style="font-size: 28px; cursor: pointer; color: white;"
                  title="Lọc sản phẩm">
                🔍
            </span>

            <!-- Icon giỏ hàng với badge -->
            <a href="${pageContext.request.contextPath}/cart"
               style="position: relative; text-decoration: none; display: inline-block;">
                <span class="gioHang" style="font-size: 28px; color: white;">🛒</span>
                <span id="cartBadge" style="
                        position: absolute;
                        top: -8px;
                        right: -10px;
                        background: #e74c3c;
                        color: white;
                        border-radius: 50%;
                        padding: 2px 8px;
                        font-size: 12px;
                        font-weight: bold;
                        min-width: 20px;
                        text-align: center;
                        box-shadow: 0 2px 5px rgba(0,0,0,0.3);
                        display: ${not empty cart && cart.totalQuantity > 0 ? 'block' : 'none'};">
                    ${not empty cart ? cart.totalQuantity : 0}
                </span>
            </a>

            <!-- Nút CRUD (cho admin/staff) -->
            <c:if test="${currentUser.canManageProducts()}">
                <a href="${pageContext.request.contextPath}/admin-crud"
                   style="text-decoration: none;"
                   title="Quản lý sản phẩm">
                    <img src="${pageContext.request.contextPath}/Assignment/Logo/CURD.png"
                         alt="CRUD" class="curd"
                         style="width: 28px; height: 28px; filter: brightness(0) invert(1);">
                </a>
            </c:if>

            <!-- Logout -->
            <a href="${pageContext.request.contextPath}/logout"
               style="text-decoration: none;"
               title="Đăng xuất">
                <img src="${pageContext.request.contextPath}/Assignment/Logo/log_out.png"
                     alt="Logout"
                     style="width: 28px; height: 28px; filter: brightness(0) invert(1);">
            </a>
        </div>
    </nav>

    <!-- FILTER OVERLAY -->
    <div class="filter-overlay" id="filterOverlay"></div>

    <!-- FILTER SIDEBAR -->
    <div class="filter-sidebar" id="filterSidebar">
        <div class="filter-header">
            <h2>🔍 Lọc sản phẩm</h2>
            <button class="close-filter" onclick="toggleFilter()" type="button">×</button>
        </div>

        <form action="${pageContext.request.contextPath}/filter" method="get" id="filterForm">
            <!-- Lọc theo màu sắc -->
            <div class="filter-section">
                <h3>Màu sắc</h3>
                <select name="mauSac" class="filter-select">
                    <option value="">-- Tất cả --</option>
                    <option value="Đen" ${selectedMau == 'Đen' ? 'selected' : ''}>Đen</option>
                    <option value="Trắng" ${selectedMau == 'Trắng' ? 'selected' : ''}>Trắng</option>
                    <option value="Đỏ" ${selectedMau == 'Đỏ' ? 'selected' : ''}>Đỏ</option>
                    <option value="Xanh dương" ${selectedMau == 'Xanh dương' ? 'selected' : ''}>Xanh dương</option>
                    <option value="Hồng" ${selectedMau == 'Hồng' ? 'selected' : ''}>Hồng</option>
                </select>
            </div>

            <!-- Lọc theo chất liệu -->
            <div class="filter-section">
                <h3>Chất liệu</h3>
                <select name="chatLieu" class="filter-select">
                    <option value="">-- Tất cả --</option>
                    <option value="Cotton" ${selectedChatLieu == 'Cotton' ? 'selected' : ''}>Cotton</option>
                    <option value="Bamboo" ${selectedChatLieu == 'Bamboo' ? 'selected' : ''}>Bamboo</option>
                    <option value="Thun lạnh" ${selectedChatLieu == 'Thun lạnh' ? 'selected' : ''}>Thun lạnh</option>
                </select>
            </div>

            <!-- Lọc theo size -->
            <div class="filter-section">
                <h3>Size</h3>
                <select name="size" class="filter-select">
                    <option value="">-- Tất cả --</option>
                    <option value="S" ${selectedSize == 'S' ? 'selected' : ''}>S</option>
                    <option value="M" ${selectedSize == 'M' ? 'selected' : ''}>M</option>
                    <option value="L" ${selectedSize == 'L' ? 'selected' : ''}>L</option>
                    <option value="XL" ${selectedSize == 'XL' ? 'selected' : ''}>XL</option>
                </select>
            </div>

            <button type="submit" class="apply-filter-btn">Áp dụng lọc</button>
            <button type="button" class="reset-filter-btn"
                    onclick="window.location.href='${pageContext.request.contextPath}/trang-chu'">
                Xóa bộ lọc
            </button>
        </form>
    </div>

    <!-- BANNER -->
    <div class="banner-container">
        <c:choose>
            <c:when test="${not empty listBanners}">
                <c:forEach var="banner" items="${listBanners}">
                    <div class="banner-slide">
                        <img src="${pageContext.request.contextPath}${banner.imagePath}" alt="${banner.title}">
                    </div>
                </c:forEach>
            </c:when>
            <c:otherwise>
                <div class="banner-slide">
                    <img src="${pageContext.request.contextPath}/Assignment/Banner/banner_1.png" alt="Banner Default">
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <c:if test="${not empty goiYSanPham}">
        <div class="suggest-container">
            <h2 class="section-title">
                🔥 Sắp hết hàng - Mua ngay kẻo lỡ
            </h2>
        </div>

        <div class="product_list">
            <c:forEach var="ao" items="${goiYSanPham}">
                <div class="img_ao">
                    <div class="img-wrapper">
                        <span class="badge-hot badge-low-stock">
                            ⚡ Còn ${ao.soLuong} cái
                        </span>

                        <img src="${pageContext.request.contextPath}${ao.hinhAnh}"
                             alt="${ao.tenAo}"
                             onclick="viewDetail(${ao.id})"
                             onerror="this.src='${pageContext.request.contextPath}/Assignment/default-image.jpg'">

                        <div class="hover-overlay">
                            <button class="hover-view-btn" onclick="viewDetail(${ao.id})" type="button">
                                👁️ Xem chi tiết
                            </button>
                        </div>
                    </div>

                    <h3>${ao.tenAo}</h3>
                    <h3 class="price">
                        <fmt:formatNumber value="${ao.gia}" type="currency" currencySymbol="₫" groupingUsed="true"/>
                    </h3>

                    <button class="btn-add-to-cart"
                            data-product-id="${ao.id}"
                            data-product-name="${ao.tenAo}"
                            type="button">
                        🛒 Thêm vào giỏ
                    </button>
                </div>
            </c:forEach>
        </div>

        <hr class="section-divider">
    </c:if>
    <!-- PRODUCT LIST -->
    <div class="product_list">
        <c:choose>
            <c:when test="${empty danhSachAo}">
                <div class="empty-state">
                    <h2>Không tìm thấy sản phẩm nào</h2>
                    <p>Vui lòng thử lại với bộ lọc khác</p>
                    <a href="${pageContext.request.contextPath}/trang-chu"
                       class="btn-continue">Xem tất cả sản phẩm</a>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach var="ao" items="${danhSachAo}">
                    <div class="img_ao">
                        <!-- Image Wrapper with Hover Overlay -->
                        <div class="img-wrapper">
                            <!-- Badge HOT -->
                            <c:if test="${ao.hot}">
                                <span class="badge-hot">🔥 HOT</span>
                            </c:if>

                            <!-- Product Image -->
                            <img src="${pageContext.request.contextPath}${ao.hinhAnh}"
                                 alt="${ao.tenAo}"
                                 onclick="viewDetail(${ao.id})"
                                 onerror="this.src='${pageContext.request.contextPath}/Assignment/default-image.jpg'">

                            <!-- Hover Overlay with View Detail Button -->
                            <div class="hover-overlay">
                                <button class="hover-view-btn"
                                        onclick="viewDetail(${ao.id})"
                                        type="button">
                                    👁️ Xem chi tiết
                                </button>
                            </div>
                        </div>

                        <!-- Product Info -->
                        <h3>${ao.tenAo}</h3>
                        <h3 class="price">
                            <fmt:formatNumber value="${ao.gia}" type="currency"
                                              currencySymbol="₫" groupingUsed="true"/>
                        </h3>

                        <!-- Add to Cart Button -->
                        <button class="btn-add-to-cart"
                                data-product-id="${ao.id}"
                                data-product-name="${ao.tenAo}"
                                type="button"
                            ${ao.soLuong <= 0 ? 'disabled' : ''}>
                                ${ao.soLuong <= 0 ? '⚠️ Hết hàng' : '🛒 Thêm vào giỏ'}
                        </button>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>

    <!-- FOOTER -->
    <jsp:include page="view/footer.jsp"/>

</div>

<!-- JavaScript -->
<script>
    // Toggle filter sidebar
    function toggleFilter() {
        const sidebar = document.getElementById('filterSidebar');
        const overlay = document.getElementById('filterOverlay');

        if (sidebar && overlay) {
            sidebar.classList.toggle('active');
            overlay.classList.toggle('active');
        }
    }

    // Close filter when clicking overlay
    const overlay = document.getElementById('filterOverlay');
    if (overlay) {
        overlay.addEventListener('click', toggleFilter);
    }

    // View detail function
    function viewDetail(productId) {
        window.location.href = '${pageContext.request.contextPath}/admin-detail?id=' + productId;
    }

    // Add to cart function
    function addToCart(button, productId, productName) {
        const originalText = button.innerHTML;

        // Disable button and show loading
        button.disabled = true;
        button.classList.add('adding');
        button.innerHTML = '⏳ Đang thêm...';

        // Send AJAX request - SỬ DỤNG /cart ENDPOINT
        fetch('${pageContext.request.contextPath}/cart', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: 'action=addAjax&productId=' + productId + '&quantity=1'
        })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    // Update cart badge
                    updateCartBadge(data.totalQuantity);

                    // Show success message
                    showToast('✅ Đã thêm "' + productName + '" vào giỏ hàng!', 'success');

                    // Reset button
                    button.innerHTML = '✓ Đã thêm';
                    setTimeout(() => {
                        button.innerHTML = originalText;
                        button.disabled = false;
                        button.classList.remove('adding');
                    }, 1500);
                } else {
                    showToast('❌ ' + data.message, 'error');
                    button.innerHTML = originalText;
                    button.disabled = false;
                    button.classList.remove('adding');
                }
            })
            .catch(error => {
                console.error('Error:', error);
                showToast('❌ Có lỗi xảy ra. Vui lòng thử lại!', 'error');
                button.innerHTML = originalText;
                button.disabled = false;
                button.classList.remove('adding');
            });
    }

    // Update cart badge
    function updateCartBadge(count) {
        const badge = document.getElementById('cartBadge');
        if (badge) {
            badge.textContent = count;
            badge.style.display = count > 0 ? 'block' : 'none';

            // Animation
            badge.style.animation = 'none';
            setTimeout(() => {
                badge.style.animation = 'bounce 0.5s ease';
            }, 10);
        }
    }

    // Show toast notification
    function showToast(message, type) {
        // Remove existing toasts
        document.querySelectorAll('.toast').forEach(toast => toast.remove());

        // Create new toast
        const toast = document.createElement('div');
        toast.className = 'toast ' + (type || 'success');
        toast.textContent = message;
        document.body.appendChild(toast);

        // Auto remove after 3 seconds
        setTimeout(() => {
            toast.style.animation = 'slideOutRight 0.3s ease';
            setTimeout(() => toast.remove(), 300);
        }, 3000);
    }

    // Initialize on page load
    document.addEventListener('DOMContentLoaded', function() {
        // Setup all "Add to Cart" buttons
        const addToCartButtons = document.querySelectorAll('.btn-add-to-cart');

        addToCartButtons.forEach(button => {
            button.addEventListener('click', function(e) {
                e.preventDefault();
                e.stopPropagation();

                const productId = this.getAttribute('data-product-id');
                const productName = this.getAttribute('data-product-name');

                if (productId && !this.disabled) {
                    addToCart(this, productId, productName);
                }
            });
        });

        // Close filter when pressing ESC
        document.addEventListener('keydown', function(e) {
            if (e.key === 'Escape') {
                const sidebar = document.getElementById('filterSidebar');
                if (sidebar && sidebar.classList.contains('active')) {
                    toggleFilter();
                }
            }
        });
    });
</script>
</body>
</html>