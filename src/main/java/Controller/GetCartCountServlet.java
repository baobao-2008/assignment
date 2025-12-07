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

@WebServlet("/add-to-cart")
public class GetCartCountServlet extends HttpServlet {

    private WebRepository webRepository = new WebRepository();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            // Lấy parameters
            String productIdStr = req.getParameter("productId");
            String quantityStr = req.getParameter("quantity");
            // 1. ✅ THÊM: Lấy tham số size từ request
            String size = req.getParameter("size");

            // Validate
            if (productIdStr == null || productIdStr.trim().isEmpty()) {
                sendErrorResponse(resp, "ID sản phẩm không hợp lệ");
                return;
            }

            // Xử lý size mặc định nếu null
            if (size == null || size.trim().isEmpty()) {
                size = "M"; // Size mặc định
            }

            int productId = Integer.parseInt(productIdStr);
            int quantity = 1; // Mặc định là 1

            if (quantityStr != null && !quantityStr.trim().isEmpty()) {
                quantity = Integer.parseInt(quantityStr);
            }

            if (quantity <= 0) {
                sendErrorResponse(resp, "Số lượng phải lớn hơn 0");
                return;
            }

            // Lấy hoặc tạo session
            HttpSession session = req.getSession(true);
            Cart cart = (Cart) session.getAttribute("cart");

            if (cart == null) {
                cart = new Cart();
                session.setAttribute("cart", cart);
            }

            // Lấy thông tin sản phẩm từ database
            WebModel product = webRepository.getById(productId);

            if (product == null) {
                sendErrorResponse(resp, "Không tìm thấy sản phẩm");
                return;
            }

            // Kiểm tra tồn kho
            if (product.getSoLuong() <= 0) {
                sendErrorResponse(resp, "Sản phẩm đã hết hàng");
                return;
            }

            // Kiểm tra số lượng yêu cầu (Tính tổng các item cùng ID trong giỏ)
            int currentQuantityInCart = 0;
            for (CartItem item : cart.getItems()) {
                if (item.getProduct().getId() == productId) {
                    currentQuantityInCart += item.getQuantity();
                }
            }

            if (currentQuantityInCart + quantity > product.getSoLuong()) {
                sendErrorResponse(resp, "Không đủ số lượng trong kho. Còn lại: " +
                        (product.getSoLuong() - currentQuantityInCart));
                return;
            }

            // 2. ✅ SỬA LỖI Ở ĐÂY: Truyền thêm size vào hàm addItem
            cart.addItem(product, quantity, size);

            session.setAttribute("cart", cart);

            // Log
            System.out.println("✅ Đã thêm vào giỏ: " + product.getTenAo() +
                    " | Size: " + size + " x" + quantity +
                    " | Tổng SL trong giỏ: " + cart.getTotalQuantity());

            // Trả về JSON response
            sendSuccessResponse(resp, cart.getTotalQuantity());

        } catch (NumberFormatException e) {
            System.err.println("❌ Lỗi parse number: " + e.getMessage());
            sendErrorResponse(resp, "Dữ liệu không hợp lệ");
        } catch (Exception e) {
            System.err.println("❌ Lỗi thêm vào giỏ: " + e.getMessage());
            e.printStackTrace();
            sendErrorResponse(resp, "Có lỗi xảy ra: " + e.getMessage());
        }
    }

    /**
     * Gửi response thành công
     */
    private void sendSuccessResponse(HttpServletResponse resp, int totalQuantity)
            throws IOException {
        String json = String.format(
                "{\"success\": true, \"message\": \"Đã thêm vào giỏ hàng\", \"totalQuantity\": %d}",
                totalQuantity
        );
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().write(json);
    }

    /**
     * Gửi response lỗi
     */
    private void sendErrorResponse(HttpServletResponse resp, String message)
            throws IOException {
        String json = String.format(
                "{\"success\": false, \"message\": \"%s\"}",
                message.replace("\"", "\\\"")
        );
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        resp.getWriter().write(json);
    }
}