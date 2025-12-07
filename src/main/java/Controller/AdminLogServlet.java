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

        // Chỉ Admin mới được xem Log
        if (user == null || !user.getRole().getCode().equals("ADMIN")) {
            resp.sendError(403, "Chỉ Admin mới có quyền truy cập");
            return;
        }

        // Lấy lịch sử thay đổi
        req.setAttribute("logs", webRepo.getAllLogs());

        // Lấy Top 5 bán chạy thực tế
        req.setAttribute("top5Sold", webRepo.getTopSellingReal());

        req.getRequestDispatcher("/admin-logs.jsp").forward(req, resp);
    }
}