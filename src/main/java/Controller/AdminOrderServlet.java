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

        // Chỉ Admin hoặc Staff Hóa Đơn mới được xem
        if (user == null || (!user.getRole().getCode().equals("ADMIN") && !user.getRole().getCode().equals("STAFF_ORDER"))) {
            resp.sendRedirect("login");
            return;
        }

        req.setAttribute("listOrders", orderRepo.getAllOrders());
        req.getRequestDispatcher("/admin-orders.jsp").forward(req, resp);
    }
}