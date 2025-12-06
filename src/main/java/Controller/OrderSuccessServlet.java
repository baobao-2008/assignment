package Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/order-success")
public class OrderSuccessServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        String orderCode = (String) session.getAttribute("orderCode");

        if (orderCode == null) {
            resp.sendRedirect(req.getContextPath() + "/trang-chu");
            return;
        }
        req.getRequestDispatcher("/order-success.jsp").forward(req, resp);
    }
}