package Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import until.CookieUtils;

import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Hủy session hiện tại
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
            System.out.println("✅ Session invalidated");
        }

        // Xóa cookies Remember Me
        CookieUtils.deleteCookie(response, CookieUtils.REMEMBER_USERNAME);
        CookieUtils.deleteCookie(response, CookieUtils.REMEMBER_PASSWORD);
        System.out.println("✅ Remember Me cookies deleted");

        // Redirect về trang login
        response.sendRedirect(request.getContextPath() + "/login");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Cho phép logout qua POST method
        doGet(request, response);
    }
}