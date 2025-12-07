package Controller;

import Model.User;
import Repository.OrderRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/admin-orders")
public class AdminOrderServlet extends HttpServlet {
    private OrderRepository orderRepo = new OrderRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("currentUser");

        // ✅ SỬA: Kiểm tra quyền bằng Enum
        // Cho phép: ADMIN hoặc STAFF_ORDER
        if (user == null ||
                (user.getRole() != User.UserRole.ADMIN && user.getRole() != User.UserRole.STAFF_ORDER)) {
            // Nếu không có quyền, đá về trang login
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        req.setAttribute("listOrders", orderRepo.getAllOrders());
        req.getRequestDispatcher("/admin-orders.jsp").forward(req, resp);
    }
}