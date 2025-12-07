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
            "/login", "/login.jsp", "/Assignment/", ".css", ".js", ".png", ".jpg", ".jpeg", ".webp", ".ico", ".svg", ".gif"
    };

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        String path = request.getRequestURI();

        // 1. Cho phép tài nguyên công khai
        for (String url : PUBLIC_URLS) {
            if (path.contains(url)) {
                chain.doFilter(request, response);
                return;
            }
        }

        // 2. Kiểm tra đăng nhập
        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // 3. Phân quyền
        if (!hasPermission(currentUser, path)) {
            // Thông báo lỗi
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập chức năng này (Role: " + currentUser.getRole() + ")");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean hasPermission(User user, String path) {
        // [QUAN TRỌNG] Admin được vào TẤT CẢ các trang
        if (user.getRole() == User.UserRole.ADMIN) {
            return true;
        }

        // Staff Sản phẩm
        if (path.contains("/admin-crud") || path.contains("/admin-add") ||
                path.contains("/admin-edit") || path.contains("/admin-delete") ||
                path.contains("/admin-detail") || path.contains("/admin-toggle-hot") ||
                path.contains("/admin-banner")) { // Cho phép staff SP quản lý banner nếu cần
            return user.canManageProducts();
        }

        // Staff Hóa đơn
        if (path.contains("/admin-orders")) {
            return user.canManageOrders();
        }

        // Trang chung cho mọi user đã login
        if (path.contains("/trang-chu") || path.contains("/filter") ||
                path.contains("/detail") || path.contains("/cart") ||
                path.contains("/checkout") || path.contains("/place-order") ||
                path.contains("/order-success") || path.contains("/logout") ||
                path.contains("/add-to-cart") || path.contains("/clear-order-info") ||
                path.contains("/admin-logs")) { // Cho phép xem thống kê cơ bản
            return true;
        }

        return false;
    }

    @Override
    public void init(FilterConfig filterConfig) {}
    @Override
    public void destroy() {}
}