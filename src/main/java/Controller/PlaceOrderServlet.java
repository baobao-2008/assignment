package Controller;

import Model.Cart;
import Model.CartItem;
import Model.User;
import Model.WebModel;
import Repository.WebRepository;
import Service.OrderEmailService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@WebServlet("/place-order")
public class PlaceOrderServlet extends HttpServlet {

    private WebRepository webRepository = new WebRepository();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        HttpSession session = req.getSession();
        Cart cart = (Cart) session.getAttribute("cart");
        User currentUser = (User) session.getAttribute("currentUser");

        // Kiểm tra đăng nhập
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Kiểm tra giỏ hàng
        if (cart == null || cart.isEmpty()) {
            req.setAttribute("error", "Giỏ hàng trống!");
            req.getRequestDispatcher("/cart.jsp").forward(req, resp);
            return;
        }

        try {
            // Lấy thông tin từ form
            String fullName = req.getParameter("fullName");
            String phone = req.getParameter("phone");
            String address = req.getParameter("address");
            String notes = req.getParameter("notes");
            String paymentMethod = req.getParameter("paymentMethod");
            String email = req.getParameter("email"); // Email khách hàng

            // Validate thông tin
            if (fullName == null || fullName.trim().isEmpty()) {
                throw new Exception("Vui lòng nhập họ tên!");
            }
            if (phone == null || phone.trim().isEmpty()) {
                throw new Exception("Vui lòng nhập số điện thoại!");
            }
            if (address == null || address.trim().isEmpty()) {
                throw new Exception("Vui lòng nhập địa chỉ giao hàng!");
            }
            if (email == null || email.trim().isEmpty()) {
                throw new Exception("Vui lòng nhập email!");
            }

            // Validate email format
            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new Exception("Email không hợp lệ!");
            }

            // Kiểm tra tồn kho trước khi đặt hàng
            for (CartItem item : cart.getItems()) {
                WebModel product = webRepository.getById(item.getProduct().getId());

                if (product == null) {
                    throw new Exception("Sản phẩm " + item.getProduct().getTenAo() + " không tồn tại!");
                }

                if (product.getSoLuong() < item.getQuantity()) {
                    throw new Exception("Sản phẩm " + item.getProduct().getTenAo() +
                            " chỉ còn " + product.getSoLuong() + " sản phẩm!");
                }
            }

            // Lưu tổng tiền trước khi xóa giỏ hàng
            double totalAmount = cart.getTotalPrice();

            // Cập nhật số lượng tồn kho
            for (CartItem item : cart.getItems()) {
                WebModel product = webRepository.getById(item.getProduct().getId());
                int newQuantity = product.getSoLuong() - item.getQuantity();
                webRepository.updateQuantity(product.getId(), newQuantity);
            }

            // Tạo mã đơn hàng
            String orderCode = generateOrderCode();

            // Lưu thông tin đơn hàng vào session (để hiển thị trang success)
            session.setAttribute("orderCode", orderCode);
            session.setAttribute("orderFullName", fullName);
            session.setAttribute("orderPhone", phone);
            session.setAttribute("orderAddress", address);
            session.setAttribute("orderNotes", notes);
            session.setAttribute("orderPaymentMethod", paymentMethod);
            session.setAttribute("orderTotal", totalAmount);
            session.setAttribute("orderDate", LocalDateTime.now());
            session.setAttribute("orderItems", cart.getItems());

            // ✅ GỬI EMAIL CÁM ƠN KHÁCH HÀNG (BẤT ĐỒNG BỘ)
            try {
                OrderEmailService.sendOrderThankYouEmail(
                        email.trim(),
                        fullName.trim(),
                        orderCode,
                        phone.trim(),
                        address.trim(),
                        cart,
                        totalAmount
                );
                System.out.println("📧 Đã gửi email cảm ơn đến: " + email);
            } catch (Exception emailError) {
                // Log lỗi nhưng không ảnh hưởng đến việc đặt hàng
                System.err.println("⚠️ Không thể gửi email (đơn hàng vẫn được tạo): " + emailError.getMessage());
            }

            // Xóa giỏ hàng
            cart.clear();
            session.setAttribute("cart", cart);

            // Log
            System.out.println("✅ Đơn hàng " + orderCode + " đã được tạo thành công!");
            System.out.println("   Khách hàng: " + fullName);
            System.out.println("   Email: " + email);
            System.out.println("   Tổng tiền: " + totalAmount + "đ");

            // Redirect đến trang thành công
            resp.sendRedirect(req.getContextPath() + "/order-success");

        } catch (Exception e) {
            System.err.println("❌ Lỗi đặt hàng: " + e.getMessage());
            e.printStackTrace();

            req.setAttribute("error", e.getMessage());
            req.setAttribute("cart", cart);
            req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
        }
    }

    /**
     * Tạo mã đơn hàng duy nhất
     */
    private String generateOrderCode() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        return "DH" + timestamp;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Redirect về trang checkout nếu truy cập GET
        resp.sendRedirect(req.getContextPath() + "/checkout");
    }
}