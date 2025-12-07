package Controller;

import Model.Cart;
import Model.CartItem;
import Model.WebModel;
import Repository.WebRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    private WebRepository webRepository = new WebRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        // Nếu là request lấy số lượng giỏ hàng (AJAX)
        if ("getCount".equals(action)) {
            getCartCount(req, resp);
            return;
        }

        // Hiển thị trang giỏ hàng
        HttpSession session = req.getSession();
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
            session.setAttribute("cart", cart);
        }
        req.setAttribute("cart", cart);
        req.getRequestDispatcher("/cart.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");

        // Nếu là request AJAX thêm vào giỏ hàng
        if ("addAjax".equals(action)) {
            addToCartAjax(req, resp);
            return;
        }

        HttpSession session = req.getSession();
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
            session.setAttribute("cart", cart);
        }

        try {
            switch (action) {
                case "add":
                    addToCart(req, cart);
                    break;
                case "update":
                    updateCart(req, cart);
                    break;
                case "remove":
                    removeFromCart(req, cart);
                    break;
                case "clear":
                    cart.clear();
                    break;
            }

            // Lưu lại cart vào session
            session.setAttribute("cart", cart);

            // Redirect về trang giỏ hàng
            resp.sendRedirect(req.getContextPath() + "/cart");
        } catch (RuntimeException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("cart", cart);
            req.getRequestDispatcher("/cart.jsp").forward(req, resp);
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
            req.setAttribute("cart", cart);
            req.getRequestDispatcher("/cart.jsp").forward(req, resp);
        }
    }

    /**
     * Thêm sản phẩm vào giỏ hàng qua AJAX
     */
    private void addToCartAjax(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            // Lấy parameters
            String productIdStr = req.getParameter("productId");
            String quantityStr = req.getParameter("quantity");
            String size = req.getParameter("size"); // ✅ THÊM: Lấy size

            // Validate
            if (productIdStr == null || productIdStr.trim().isEmpty()) {
                sendJsonResponse(resp, false, "ID sản phẩm không hợp lệ", 0);
                return;
            }

            // Xử lý size mặc định nếu null
            if (size == null || size.trim().isEmpty()) {
                size = "M"; // Hoặc size mặc định nào đó
            }

            int productId = Integer.parseInt(productIdStr);
            int quantity = 1; // Mặc định là 1

            if (quantityStr != null && !quantityStr.trim().isEmpty()) {
                quantity = Integer.parseInt(quantityStr);
            }

            if (quantity <= 0) {
                sendJsonResponse(resp, false, "Số lượng phải lớn hơn 0", 0);
                return;
            }

            // Lấy hoặc tạo session
            HttpSession session = req.getSession(true);
            Cart cart = (Cart) session.getAttribute("cart");

            if (cart == null) {
                cart = new Cart();
            }

            // Lấy thông tin sản phẩm từ database
            WebModel product = webRepository.getById(productId);

            if (product == null) {
                sendJsonResponse(resp, false, "Không tìm thấy sản phẩm", 0);
                return;
            }

            // Kiểm tra tồn kho
            if (product.getSoLuong() <= 0) {
                sendJsonResponse(resp, false, "Sản phẩm đã hết hàng", 0);
                return;
            }

            // Kiểm tra số lượng yêu cầu (Tính tổng các item cùng ID trong giỏ)
            int currentQuantityInCart = 0;
            for (CartItem item : cart.getItems()) {
                if (item.getProduct().getId() == productId) {
                    currentQuantityInCart += item.getQuantity(); // Cộng dồn tất cả các size
                }
            }

            if (currentQuantityInCart + quantity > product.getSoLuong()) {
                sendJsonResponse(resp, false,
                        "Kho chỉ còn: " + product.getSoLuong() + " sản phẩm (Bạn đã có " + currentQuantityInCart + " trong giỏ)", 0);
                return;
            }

            // ✅ SỬA: Thêm vào giỏ hàng với tham số SIZE
            cart.addItem(product, quantity, size);
            session.setAttribute("cart", cart);

            // Log
            System.out.println("✅ Đã thêm vào giỏ: " + product.getTenAo() + " | Size: " + size +
                    " x" + quantity);

            // Trả về JSON response
            sendJsonResponse(resp, true, "Đã thêm vào giỏ hàng", cart.getTotalQuantity());

        } catch (NumberFormatException e) {
            System.err.println("❌ Lỗi parse number: " + e.getMessage());
            sendJsonResponse(resp, false, "Dữ liệu không hợp lệ", 0);
        } catch (Exception e) {
            System.err.println("❌ Lỗi thêm vào giỏ: " + e.getMessage());
            e.printStackTrace();
            sendJsonResponse(resp, false, "Có lỗi xảy ra: " + e.getMessage(), 0);
        }
    }

    /**
     * Lấy số lượng sản phẩm trong giỏ hàng
     */
    private void getCartCount(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        Cart cart = (session != null) ? (Cart) session.getAttribute("cart") : null;

        int totalQuantity = (cart != null) ? cart.getTotalQuantity() : 0;

        sendJsonResponse(resp, true, "", totalQuantity);
    }

    /**
     * Gửi JSON response
     */
    private void sendJsonResponse(HttpServletResponse resp, boolean success,
                                  String message, int totalQuantity) throws IOException {
        String json = String.format(
                "{\"success\": %b, \"message\": \"%s\", \"totalQuantity\": %d}",
                success,
                message.replace("\"", "\\\""),
                totalQuantity
        );
        resp.getWriter().write(json);
    }

    /**
     * Thêm sản phẩm vào giỏ hàng (form submit truyền thống)
     */
    private void addToCart(HttpServletRequest req, Cart cart) {
        try {
            int productId = Integer.parseInt(req.getParameter("productId"));
            int quantity = Integer.parseInt(req.getParameter("quantity"));
            String size = req.getParameter("size"); // ✅ THÊM: Lấy size

            if (size == null || size.trim().isEmpty()) {
                size = "M"; // Default
            }

            if (quantity <= 0) {
                throw new RuntimeException("Số lượng phải lớn hơn 0!");
            }

            WebModel product = webRepository.getById(productId);
            if (product == null) {
                throw new RuntimeException("Không tìm thấy sản phẩm!");
            }

            // Kiểm tra số lượng hiện có trong giỏ
            int currentQuantity = 0;
            for (CartItem item : cart.getItems()) {
                if (item.getProduct().getId() == productId) {
                    currentQuantity += item.getQuantity();
                }
            }

            if (currentQuantity + quantity > product.getSoLuong()) {
                throw new RuntimeException("Không đủ số lượng trong kho!");
            }

            // ✅ SỬA: Thêm size vào hàm addItem
            cart.addItem(product, quantity, size);
            System.out.println("✅ Đã thêm vào giỏ: " + product.getTenAo() + " | Size: " + size);

        } catch (NumberFormatException e) {
            throw new RuntimeException("ID hoặc số lượng không hợp lệ");
        }
    }

    /**
     * Cập nhật số lượng sản phẩm trong giỏ
     */
    private void updateCart(HttpServletRequest req, Cart cart) {
        try {
            int productId = Integer.parseInt(req.getParameter("productId"));
            int quantity = Integer.parseInt(req.getParameter("quantity"));
            String size = req.getParameter("size"); // ✅ THÊM: Lấy size để biết update dòng nào

            if (size == null) size = "";

            // Kiểm tra tồn kho
            WebModel product = webRepository.getById(productId);
            if (product != null && quantity > product.getSoLuong()) {
                throw new RuntimeException("Số lượng vượt quá tồn kho!");
            }

            // ✅ SỬA: Update theo ProductID VÀ Size
            cart.updateQuantity(productId, size, quantity);
            System.out.println("✅ Đã cập nhật: ID=" + productId + ", Size=" + size + " -> " + quantity);

        } catch (NumberFormatException e) {
            throw new RuntimeException("Dữ liệu không hợp lệ");
        }
    }

    /**
     * Xóa sản phẩm khỏi giỏ hàng
     */
    private void removeFromCart(HttpServletRequest req, Cart cart) {
        try {
            int productId = Integer.parseInt(req.getParameter("productId"));
            String size = req.getParameter("size"); // ✅ THÊM: Lấy size để xóa đúng dòng

            if (size == null) size = "";

            // ✅ SỬA: Xóa theo ProductID VÀ Size
            cart.removeItem(productId, size);
            System.out.println("✅ Đã xóa: ID=" + productId + ", Size=" + size);
        } catch (NumberFormatException e) {
            System.err.println("❌ Lỗi: ID không hợp lệ");
        }
    }
}