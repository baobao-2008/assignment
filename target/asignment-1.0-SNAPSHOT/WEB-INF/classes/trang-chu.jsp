<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<fmt:setLocale value="${sessionScope.lang != null ? sessionScope.lang : 'vi'}" />
<fmt:setBundle basename="messages" />

<!DOCTYPE html>
<html lang="${sessionScope.lang != null ? sessionScope.lang : 'vi'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="header.slogan"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/trangchu.css">
</head>
<body>
<div class="container">
    <!-- Header -->
    <jsp:include page="view/header.jsp"/>

    <!-- NAVIGATION -->
    <nav>
        <ul>
            <li><a href="${pageContext.request.contextPath}/trang-chu">
                <fmt:message key="header.home"/>
            </a></li>
            <li><a href="#thuong-hieu">
                <fmt:message key="header.brand"/>
            </a></li>
            <li><a href="#chinh-sach">
                <fmt:message key="header.policy"/>
            </a></li>
        </ul>

        <div style="display: flex; align-items: center; gap: 20px;">
            <!-- Nút lọc -->
            <span class="loc" onclick="toggleFilter()"
                  style="font-size: 28px; cursor: pointer; color: white;"
                  title="<fmt:message key='header.search_tooltip'/>">
                🔍
            </span>

            <!-- Icon giỏ hàng -->
            <a href="${pageContext.request.contextPath}/cart"
               style="position: relative; text-decoration: none; display: inline-block;"
               title="<fmt:message key='header.cart_badge'/>">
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

            <!-- Nút CRUD -->
            <c:if test="${currentUser.canManageProducts()}">
                <a href="${pageContext.request.contextPath}/admin-crud"
                   style="text-decoration: none;"
                   title="<fmt:message key='header.admin'/>">
                    <img src="${pageContext.request.contextPath}/Assignment/Logo/CURD.png"
                         alt="CRUD" class="curd"
                         style="width: 28px; height: 28px; filter: brightness(0) invert(1);">
                </a>
            </c:if>

            <!-- Logout -->
            <a href="${pageContext.request.contextPath}/logout"
               style="text-decoration: none;"
               title="<fmt:message key='header.logout'/>">
                <img src="${pageContext.request.contextPath}/Assignment/Logo/log_out.png"
                     alt="Logout"
                     style="width: 28px; height: 28px; filter: brightness(0) invert(1);">
            </a>
        </div>
    </nav>

    <!-- FILTER SIDEBAR -->
    <div class="filter-overlay" id="filterOverlay"></div>
    <div class="filter-sidebar" id="filterSidebar">
        <div class="filter-header">
            <h2><fmt:message key="filter.title"/></h2>
            <button class="close-filter" onclick="toggleFilter()" type="button">×</button>
        </div>

        <form action="${pageContext.request.contextPath}/filter" method="get" id="filterForm">
            <!-- Lọc theo màu sắc -->
            <div class="filter-section">
                <h3><fmt:message key="filter.color"/></h3>
                <select name="mauSac" class="filter-select">
                    <option value=""><fmt:message key="filter.all"/></option>
                    <option value="Đen" ${selectedMau == 'Đen' ? 'selected' : ''}>Đen</option>
                    <option value="Trắng" ${selectedMau == 'Trắng' ? 'selected' : ''}>Trắng</option>
                    <option value="Đỏ" ${selectedMau == 'Đỏ' ? 'selected' : ''}>Đỏ</option>
                    <option value="Xanh dương" ${selectedMau == 'Xanh dương' ? 'selected' : ''}>Xanh dương</option>
                    <option value="Hồng" ${selectedMau == 'Hồng' ? 'selected' : ''}>Hồng</option>
                </select>
            </div>

            <!-- Lọc theo chất liệu -->
            <div class="filter-section">
                <h3><fmt:message key="filter.material"/></h3>
                <select name="chatLieu" class="filter-select">
                    <option value=""><fmt:message key="filter.all"/></option>
                    <option value="Cotton" ${selectedChatLieu == 'Cotton' ? 'selected' : ''}>Cotton</option>
                    <option value="Bamboo" ${selectedChatLieu == 'Bamboo' ? 'selected' : ''}>Bamboo</option>
                    <option value="Thun lạnh" ${selectedChatLieu == 'Thun lạnh' ? 'selected' : ''}>Thun lạnh</option>
                </select>
            </div>

            <!-- Lọc theo size -->
            <div class="filter-section">
                <h3><fmt:message key="filter.size"/></h3>
                <select name="size" class="filter-select">
                    <option value=""><fmt:message key="filter.all"/></option>
                    <option value="S" ${selectedSize == 'S' ? 'selected' : ''}>S</option>
                    <option value="M" ${selectedSize == 'M' ? 'selected' : ''}>M</option>
                    <option value="L" ${selectedSize == 'L' ? 'selected' : ''}>L</option>
                    <option value="XL" ${selectedSize == 'XL' ? 'selected' : ''}>XL</option>
                </select>
            </div>

            <button type="submit" class="apply-filter-btn">
                <fmt:message key="filter.apply"/>
            </button>
            <button type="button" class="reset-filter-btn"
                    onclick="window.location.href='${pageContext.request.contextPath}/trang-chu'">
                <fmt:message key="filter.reset"/>
            </button>
        </form>
    </div>

    <!-- BANNER -->
    <div class="banner-container">
        <c:choose>
            <c:when test="${not empty listBanners}">
                <c:forEach var="banner" items="${listBanners}">
                    <div class="banner-slide">
                        <img src="${pageContext.request.contextPath}${banner.imagePath}"
                             alt="${banner.title}">
                    </div>
                </c:forEach>
            </c:when>
            <c:otherwise>
                <div class="banner-slide">
                    <img src="${pageContext.request.contextPath}/Assignment/Banner/banner_1.png"
                         alt="<fmt:message key='home.banner_alt'/>">
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <c:set var="currentLang" value="${sessionScope.lang != null ? sessionScope.lang : 'vi'}" />

    <!-- GỢI Ý SẢN PHẨM -->
    <c:if test="${not empty goiYSanPham}">
        <div class="suggest-container">
            <h2 class="section-title">
                <fmt:message key="home.suggest_title"/>
            </h2>
        </div>

        <div class="product_list">
            <c:forEach var="ao" items="${goiYSanPham}">
                <div class="img_ao">
                    <div class="img-wrapper">
                    <span class="badge-hot badge-low-stock">
                        <fmt:message key="home.low_stock_badge">
                            <fmt:param value="${ao.soLuong}"/>
                        </fmt:message>
                    </span>

                        <img src="${pageContext.request.contextPath}${ao.hinhAnh}"
                             alt="${ao.getDisplayTenAo(currentLang)}"
                             onclick="viewDetail(${ao.id})"
                             onerror="this.src='${pageContext.request.contextPath}/Assignment/default-image.jpg'">

                        <div class="hover-overlay">
                            <button class="hover-view-btn" onclick="viewDetail(${ao.id})" type="button">
                                <fmt:message key="home.view_detail"/>
                            </button>
                        </div>
                    </div>

                    <!-- ✅ DÙNG PHƯƠNG THỨC getDisplayTenAo() -->
                    <h3>${ao.getDisplayTenAo(currentLang)}</h3>

                    <h3 class="price">
                        <fmt:formatNumber value="${ao.gia}" type="currency"
                                          currencySymbol="₫" groupingUsed="true"/>
                    </h3>

                    <button class="btn-add-to-cart"
                            data-product-id="${ao.id}"
                            data-product-name="${ao.getDisplayTenAo(currentLang)}"
                            type="button">
                        <fmt:message key="home.add_cart"/>
                    </button>
                </div>
            </c:forEach>
        </div>
        <hr class="section-divider">
    </c:if>

    <!-- DANH SÁCH SẢN PHẨM CHÍNH -->
    <div class="product_list">
        <c:choose>
            <c:when test="${empty danhSachAo}">
                <div class="empty-state">
                    <h2><fmt:message key="home.empty"/></h2>
                    <p>Vui lòng thử lại với bộ lọc khác</p>
                    <a href="${pageContext.request.contextPath}/trang-chu" class="btn-continue">
                        <fmt:message key="home.view_all"/>
                    </a>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach var="ao" items="${danhSachAo}">
                    <div class="img_ao">
                        <div class="img-wrapper">
                            <c:if test="${ao.hot}">
                            <span class="badge-hot">
                                <fmt:message key="home.hot_badge"/>
                            </span>
                            </c:if>

                            <img src="${pageContext.request.contextPath}${ao.hinhAnh}"
                                 alt="${ao.getDisplayTenAo(currentLang)}"
                                 onclick="viewDetail(${ao.id})"
                                 onerror="this.src='${pageContext.request.contextPath}/Assignment/default-image.jpg'">

                            <div class="hover-overlay">
                                <button class="hover-view-btn"
                                        onclick="viewDetail(${ao.id})"
                                        type="button">
                                    <fmt:message key="home.view_detail"/>
                                </button>
                            </div>
                        </div>

                        <!-- ✅ DÙNG PHƯƠNG THỨC getDisplayTenAo() -->
                        <h3>${ao.getDisplayTenAo(currentLang)}</h3>

                        <h3 class="price">
                            <fmt:formatNumber value="${ao.gia}" type="currency"
                                              currencySymbol="₫" groupingUsed="true"/>
                        </h3>

                        <button class="btn-add-to-cart"
                                data-product-id="${ao.id}"
                                data-product-name="${ao.getDisplayTenAo(currentLang)}"
                                type="button"
                            ${ao.soLuong <= 0 ? 'disabled' : ''}>
                            <fmt:message key="${ao.soLuong <= 0 ? 'home.out_stock' : 'home.add_cart'}"/>
                        </button>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>

    <!-- FOOTER -->
    <jsp:include page="view/footer.jsp"/>
</div>

<!-- JavaScript (giữ nguyên) -->
<script>
    function toggleFilter() {
        const sidebar = document.getElementById('filterSidebar');
        const overlay = document.getElementById('filterOverlay');
        if (sidebar && overlay) {
            sidebar.classList.toggle('active');
            overlay.classList.toggle('active');
        }
    }

    const overlay = document.getElementById('filterOverlay');
    if (overlay) {
        overlay.addEventListener('click', toggleFilter);
    }

    function viewDetail(productId) {
        window.location.href = '${pageContext.request.contextPath}/admin-detail?id=' + productId;
    }

    function addToCart(button, productId, productName) {
        const originalText = button.innerHTML;
        button.disabled = true;
        button.classList.add('adding');
        button.innerHTML = '⏳ Đang thêm...';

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
                    updateCartBadge(data.totalQuantity);
                    showToast('✅ Đã thêm "' + productName + '" vào giỏ hàng!', 'success');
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

    function updateCartBadge(count) {
        const badge = document.getElementById('cartBadge');
        if (badge) {
            badge.textContent = count;
            badge.style.display = count > 0 ? 'block' : 'none';
            badge.style.animation = 'none';
            setTimeout(() => {
                badge.style.animation = 'bounce 0.5s ease';
            }, 10);
        }
    }

    function showToast(message, type) {
        document.querySelectorAll('.toast').forEach(toast => toast.remove());
        const toast = document.createElement('div');
        toast.className = 'toast ' + (type || 'success');
        toast.textContent = message;
        document.body.appendChild(toast);
        setTimeout(() => {
            toast.style.animation = 'slideOutRight 0.3s ease';
            setTimeout(() => toast.remove(), 300);
        }, 3000);
    }

    document.addEventListener('DOMContentLoaded', function() {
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