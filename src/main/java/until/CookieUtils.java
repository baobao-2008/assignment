package until;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CookieUtils {

    /**
     * Tạo cookie mới
     * @param name Tên cookie
     * @param value Giá trị cookie
     * @param maxAge Thời gian sống (giây), -1 = session cookie, 0 = xóa ngay
     * @return Cookie object
     */
    public static Cookie createCookie(String name, String value, int maxAge) {
        Cookie cookie = new Cookie(name, value);
        cookie.setMaxAge(maxAge);
        cookie.setPath("/"); // Cookie có hiệu lực trên toàn bộ ứng dụng
        cookie.setHttpOnly(true); // Bảo mật: không thể truy cập qua JavaScript
        return cookie;
    }

    /**
     * Thêm cookie vào response
     */
    public static void addCookie(HttpServletResponse response, String name, String value, int maxAge) {
        Cookie cookie = createCookie(name, value, maxAge);
        response.addCookie(cookie);
        System.out.println("✅ Cookie added: " + name + " = " + value);
    }

    /**
     * Lấy giá trị cookie theo tên
     */
    public static String getCookieValue(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals(name)) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    /**
     * Lấy Cookie object theo tên
     */
    public static Cookie getCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals(name)) {
                    return cookie;
                }
            }
        }
        return null;
    }

    /**
     * Kiểm tra cookie có tồn tại không
     */
    public static boolean hasCookie(HttpServletRequest request, String name) {
        return getCookie(request, name) != null;
    }

    /**
     * Xóa cookie
     */
    public static void deleteCookie(HttpServletResponse response, String name) {
        Cookie cookie = new Cookie(name, "");
        cookie.setMaxAge(0); // Đặt thời gian sống = 0 để xóa
        cookie.setPath("/");
        response.addCookie(cookie);
        System.out.println("❌ Cookie deleted: " + name);
    }

    /**
     * Cập nhật giá trị cookie
     */
    public static void updateCookie(HttpServletResponse response, String name, String newValue, int maxAge) {
        addCookie(response, name, newValue, maxAge);
    }

    // ==================== COOKIE CONSTANTS ====================

    public static final int ONE_HOUR = 60 * 60;           // 1 giờ
    public static final int ONE_DAY = 24 * 60 * 60;       // 1 ngày
    public static final int ONE_WEEK = 7 * 24 * 60 * 60;  // 1 tuần
    public static final int ONE_MONTH = 30 * 24 * 60 * 60; // 1 tháng
    public static final int ONE_YEAR = 365 * 24 * 60 * 60; // 1 năm

    // Cookie Names
    public static final String REMEMBER_USERNAME = "remember_username";
    public static final String REMEMBER_PASSWORD = "remember_password";
    public static final String USER_LANGUAGE = "user_language";
    public static final String CART_ID = "cart_id";
    public static final String LAST_VISITED = "last_visited";
}