package Controller;

import Model.Cart;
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

            // Validate
            if (productIdStr == null || productIdStr.trim().isEmpty()) {
                sendJsonResponse(resp, false, "ID sản phẩm không hợp lệ", 0);
                return;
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

            // Kiểm tra số lượng yêu cầu
            int currentQuantityInCart = 0;
            for (Model.CartItem item : cart.getItems()) {
                if (item.getProduct().getId() == productId) {
                    currentQuantityInCart = item.getQuantity();
                    break;
                }
            }

            if (currentQuantityInCart + quantity > product.getSoLuong()) {
                sendJsonResponse(resp, false,
                        "Không đủ số lượng trong kho. Còn lại: " +
                                (product.getSoLuong() - currentQuantityInCart), 0);
                return;
            }

            // Thêm vào giỏ hàng
            cart.addItem(product, quantity);
            session.setAttribute("cart", cart);

            // Log
            System.out.println("✅ Đã thêm vào giỏ: " + product.getTenAo() +
                    " x" + quantity +
                    " | Tổng SL trong giỏ: " + cart.getTotalQuantity());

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
     * Thêm sản phẩm vào giỏ hàng (form submit)
     */
    private void addToCart(HttpServletRequest req, Cart cart) {
        try {
            int productId = Integer.parseInt(req.getParameter("productId"));
            int quantity = Integer.parseInt(req.getParameter("quantity"));

            if (quantity <= 0) {
                throw new RuntimeException("Số lượng phải lớn hơn 0!");
            }

            // Lấy thông tin sản phẩm từ database
            WebModel product = webRepository.getById(productId);

            if (product == null) {
                throw new RuntimeException("Không tìm thấy sản phẩm!");
            }

            // Kiểm tra số lượng hiện có trong giỏ
            int currentQuantity = 0;
            for (Model.CartItem item : cart.getItems()) {
                if (item.getProduct().getId() == productId) {
                    currentQuantity = item.getQuantity();
                    break;
                }
            }

            // Kiểm tra tổng số lượng (trong giỏ + muốn thêm) có vượt quá tồn kho không
            if (currentQuantity + quantity > product.getSoLuong()) {
                throw new RuntimeException("Không đủ số lượng trong kho! Bạn đã có " + currentQuantity +
                        " sản phẩm trong giỏ. Kho chỉ còn " + product.getSoLuong() + " sản phẩm.");
            }

            cart.addItem(product, quantity);
            System.out.println("✅ Đã thêm vào giỏ: " + product.getTenAo() + " x " + quantity);

        } catch (NumberFormatException e) {
            System.err.println("❌ Lỗi: ID hoặc số lượng không hợp lệ");
            throw new RuntimeException("ID hoặc số lượng không hợp lệ");
        } catch (Exception e) {
            System.err.println("❌ Lỗi: " + e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * Cập nhật số lượng sản phẩm trong giỏ
     */
    private void updateCart(HttpServletRequest req, Cart cart) {
        try {
            int productId = Integer.parseInt(req.getParameter("productId"));
            int quantity = Integer.parseInt(req.getParameter("quantity"));

            // Kiểm tra tồn kho
            WebModel product = webRepository.getById(productId);
            if (product != null && quantity > product.getSoLuong()) {
                throw new RuntimeException("Số lượng vượt quá tồn kho! Kho chỉ còn " + product.getSoLuong() + " sản phẩm.");
            }

            cart.updateQuantity(productId, quantity);
            System.out.println("✅ Đã cập nhật số lượng: " + productId + " -> " + quantity);

        } catch (NumberFormatException e) {
            System.err.println("❌ Lỗi: ID hoặc số lượng không hợp lệ");
            throw new RuntimeException("ID hoặc số lượng không hợp lệ");
        } catch (Exception e) {
            System.err.println("❌ Lỗi: " + e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * Xóa sản phẩm khỏi giỏ hàng
     */
    private void removeFromCart(HttpServletRequest req, Cart cart) {
        try {
            int productId = Integer.parseInt(req.getParameter("productId"));
            cart.removeItem(productId);
            System.out.println("✅ Đã xóa sản phẩm ID: " + productId);
        } catch (NumberFormatException e) {
            System.err.println("❌ Lỗi: ID không hợp lệ");
        }
    }
}