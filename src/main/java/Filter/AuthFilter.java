package Filter;

import Model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final String[] PUBLIC_URLS = {
            "/login",
            "/login.jsp",
            "/Assignment/",
            ".css",
            ".js",
            ".png",
            ".jpg",
            ".jpeg",
            ".webp",
            ".ico",
            ".svg",
            ".gif"
    };

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String path = request.getRequestURI();
        String contextPath = request.getContextPath();

        // Cho phép truy cập các trang public và static resources
        if (isPublicResource(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Kiểm tra đăng nhập
        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            // Chưa đăng nhập -> redirect đến trang login
            response.sendRedirect(contextPath + "/login");
            return;
        }

        // Debug: In ra thông tin user và path
        System.out.println("🔍 User: " + currentUser.getUsername() +
                " | Role: " + currentUser.getRole().getCode() +
                " | Path: " + path);

        // Kiểm tra quyền truy cập
        if (!hasPermission(currentUser, path)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Bạn không có quyền truy cập trang này!");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }

    /**
     * Kiểm tra URL có phải public resource không
     */
    private boolean isPublicResource(String path) {
        for (String url : PUBLIC_URLS) {
            if (path.contains(url)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Kiểm tra quyền truy cập
     */
    private boolean hasPermission(User user, String path) {
        // Admin có quyền truy cập tất cả
        if (user.getRole() == User.UserRole.ADMIN) {
            System.out.println("✅ Admin has full access to: " + path);
            return true;
        }

        // Các trang mọi user đã đăng nhập đều truy cập được
        if (path.contains("/trang-chu") ||
                path.contains("/filter") ||
                path.contains("/admin-detail") ||
                path.contains("/detail") ||
                path.contains("/logout") ||
                path.contains("/cart") ||
                path.contains("/checkout") ||
                path.contains("/buy-now") ||
                path.contains("/place-order") ||
                path.contains("/order-success") ||
                path.contains("/clear-order-info")) {
            return true;
        }

        // Staff sản phẩm có quyền quản lý sản phẩm
        if (path.contains("/admin-crud") ||
                path.contains("/admin-add") ||
                path.contains("/admin-edit") ||
                path.contains("/admin-delete") ||
                path.contains("/admin-toggle-hot")) {
            boolean hasPermission = user.canManageProducts();
            System.out.println(hasPermission ?
                    "✅ User can manage products" :
                    "❌ User cannot manage products");
            return hasPermission;
        }

        // Chỉ Admin mới quản lý được banner
        if (path.contains("/admin-banner")) {
            boolean isAdmin = user.getRole() == User.UserRole.ADMIN;
            System.out.println(isAdmin ?
                    "✅ User is admin - can manage banner" :
                    "❌ User is not admin - cannot manage banner");
            return isAdmin;
        }

        // Staff hóa đơn có quyền quản lý đơn hàng
        if (path.contains("/order") || path.contains("/hoadon")) {
            return user.canManageOrders();
        }

        // Các URL khác - mặc định cho phép nếu đã đăng nhập
        return true;
    }
}