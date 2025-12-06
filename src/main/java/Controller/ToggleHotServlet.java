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

@WebServlet("/admin-toggle-hot")
public class ToggleHotServlet extends HttpServlet {
    private WebRepository webRepository = new WebRepository();

    /**
     * POST: Xử lý AJAX request để toggle HOT (trả về JSON)
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Kiểm tra quyền
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null || !currentUser.canManageProducts()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            int id = Integer.parseInt(req.getParameter("id"));
            String action = req.getParameter("action"); // "on" hoặc "off"

            boolean isHot = "on".equals(action);
            boolean success = webRepository.setHot(id, isHot);

            if (success) {
                // Trả về JSON response
                resp.setContentType("application/json");
                resp.setCharacterEncoding("UTF-8");
                resp.getWriter().write("{\"success\": true, \"isHot\": " + isHot + "}");
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"success\": false, \"message\": \"Không tìm thấy sản phẩm\"}");
            }

        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"success\": false, \"message\": \"ID không hợp lệ\"}");
        }
    }

    /**
     * GET: Toggle HOT qua link thông thường (redirect về trang crud)
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Kiểm tra quyền
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null || !currentUser.canManageProducts()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            int id = Integer.parseInt(req.getParameter("id"));
            webRepository.toggleHot(id);
            resp.sendRedirect(req.getContextPath() + "/admin-crud");
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/admin-crud?error=invalid_id");
        }
    }
}