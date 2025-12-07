package Filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import jakarta.servlet.jsp.jstl.core.Config;
import java.io.IOException;
import java.util.Locale;

@WebFilter("/*")
public class LocaleFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpSession session = req.getSession();

        // Chỉ xử lý nếu trong Session chưa có ngôn ngữ
        if (session.getAttribute("lang") == null) {
            String lang = "vi"; // Mặc định là Việt

            // Tìm trong Cookie xem trước đây khách chọn gì chưa
            Cookie[] cookies = req.getCookies();
            if (cookies != null) {
                for (Cookie c : cookies) {
                    if ("user_lang".equals(c.getName())) {
                        lang = c.getValue();
                        break;
                    }
                }
            }

            // Khôi phục lại ngôn ngữ
            Config.set(session, Config.FMT_LOCALE, new Locale(lang));
            session.setAttribute("lang", lang);
        }

        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) {}
    @Override
    public void destroy() {}
}