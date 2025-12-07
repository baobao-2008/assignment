package Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.jsp.jstl.core.Config;
import java.io.IOException;
import java.util.Locale;

@WebServlet("/lang")
public class LanguageServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String lang = req.getParameter("val");

        // Validate
        if (lang == null || (!lang.equals("vi") && !lang.equals("en"))) {
            lang = "vi";
        }

        // 1. Lưu vào Session (Để hiển thị ngay lập tức)
        HttpSession session = req.getSession();
        Config.set(session, Config.FMT_LOCALE, new Locale(lang)); // Cấu hình cho thẻ fmt:message
        session.setAttribute("lang", lang); // Cấu hình cho WebModel getDisplayTen

        // 2. Lưu Cookie (Để nhớ trong 30 ngày)
        Cookie cookie = new Cookie("user_lang", lang);
        cookie.setMaxAge(60 * 60 * 24 * 30);
        cookie.setPath("/");
        resp.addCookie(cookie);

        // 3. Quay lại trang cũ
        String referer = req.getHeader("referer");
        if (referer != null) {
            resp.sendRedirect(referer);
        } else {
            resp.sendRedirect(req.getContextPath() + "/trang-chu");
        }
    }
}