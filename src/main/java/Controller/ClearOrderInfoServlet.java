package Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/clear-order-info")
public class ClearOrderInfoServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        session.removeAttribute("orderCode");
        session.removeAttribute("orderFullName");
        session.removeAttribute("orderPhone");
        session.removeAttribute("orderAddress");
        session.removeAttribute("orderNotes");
        session.removeAttribute("orderPaymentMethod");
        session.removeAttribute("orderTotal");
        session.removeAttribute("orderDate");
        session.removeAttribute("orderItems");
        resp.sendRedirect(req.getContextPath() + "/trang-chu");
    }
}