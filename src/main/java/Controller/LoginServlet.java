package Controller;

import Model.User;
import Repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import until.CookieUtils;

import java.io.IOException;
import java.util.Base64;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private UserRepository userRepository = new UserRepository();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Nếu đã đăng nhập, redirect về trang chủ
        if (session != null && session.getAttribute("currentUser") != null) {
            response.sendRedirect(request.getContextPath() + "/trang-chu");
            return;
        }

        // Kiểm tra cookie Remember Me
        String rememberedUsername = CookieUtils.getCookieValue(request, CookieUtils.REMEMBER_USERNAME);
        String rememberedPassword = CookieUtils.getCookieValue(request, CookieUtils.REMEMBER_PASSWORD);

        if (rememberedUsername != null && rememberedPassword != null) {
            try {
                // Decode password từ Base64
                String decodedPassword = new String(Base64.getDecoder().decode(rememberedPassword));

                // Tự động đăng nhập
                User user = userRepository.authenticate(rememberedUsername, decodedPassword);
                if (user != null) {
                    HttpSession newSession = request.getSession(true);
                    newSession.setAttribute("currentUser", user);
                    newSession.setMaxInactiveInterval(3600);
                    System.out.println("✅ Auto login from cookie: " + user.getFullName());
                    response.sendRedirect(request.getContextPath() + "/trang-chu");
                    return;
                } else {
                    // Cookie không hợp lệ, xóa đi
                    CookieUtils.deleteCookie(response, CookieUtils.REMEMBER_USERNAME);
                    CookieUtils.deleteCookie(response, CookieUtils.REMEMBER_PASSWORD);
                }
            } catch (Exception e) {
                // Lỗi decode, xóa cookie
                CookieUtils.deleteCookie(response, CookieUtils.REMEMBER_USERNAME);
                CookieUtils.deleteCookie(response, CookieUtils.REMEMBER_PASSWORD);
            }
        }

        // Đưa username từ cookie lên form (nếu có)
        if (rememberedUsername != null) {
            request.setAttribute("username", rememberedUsername);
            request.setAttribute("rememberMe", true);
        }

        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String rememberMe = request.getParameter("rememberMe"); // checkbox

        // Validate
        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "Vui lòng nhập đầy đủ thông tin!");
            request.setAttribute("username", username);
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // Xác thực
        User user = userRepository.authenticate(username.trim(), password);

        if (user != null) {
            // Tạo session
            HttpSession session = request.getSession(true);
            session.setAttribute("currentUser", user);
            session.setMaxInactiveInterval(3600); // 1 giờ

            // Xử lý Remember Me
            if ("on".equals(rememberMe)) {
                try {
                    // Mã hóa password bằng Base64
                    String encodedPassword = Base64.getEncoder().encodeToString(password.getBytes());

                    // Lưu cookie 30 ngày
                    CookieUtils.addCookie(response, CookieUtils.REMEMBER_USERNAME,
                            username.trim(), CookieUtils.ONE_MONTH);
                    CookieUtils.addCookie(response, CookieUtils.REMEMBER_PASSWORD,
                            encodedPassword, CookieUtils.ONE_MONTH);

                    System.out.println("✅ Remember Me cookie saved for: " + username);
                } catch (Exception e) {
                    System.err.println("⚠️ Error saving Remember Me cookie: " + e.getMessage());
                }
            } else {
                // Xóa cookie nếu không chọn Remember Me
                CookieUtils.deleteCookie(response, CookieUtils.REMEMBER_USERNAME);
                CookieUtils.deleteCookie(response, CookieUtils.REMEMBER_PASSWORD);
            }

            System.out.println("✅ User logged in: " + user.getFullName() + " (" + user.getRole().getDisplayName() + ")");
            response.sendRedirect(request.getContextPath() + "/trang-chu");
        } else {
            request.setAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng!");
            request.setAttribute("username", username);
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}