package Controller;

import Model.User;
import Repository.WebRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/admin-logs")
public class AdminLogServlet extends HttpServlet {
    private WebRepository webRepo = new WebRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("currentUser");

        // ✅ SỬA: So sánh trực tiếp với Enum (An toàn hơn so sánh chuỗi)
        if (user == null || user.getRole() != User.UserRole.ADMIN) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ Admin mới có quyền truy cập trang này");
            return;
        }

        // Lấy dữ liệu thống kê
        req.setAttribute("logs", webRepo.getAllLogs());
        req.setAttribute("top5Sold", webRepo.getTopSellingReal());

        req.getRequestDispatcher("/admin-logs.jsp").forward(req, resp);
    }
}