package Controller;

import Model.Cart;
import Model.CartItem;
import Model.Order;
import Model.User;
import Model.WebModel;
import Repository.OrderRepository;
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
import java.util.Date;

@WebServlet("/place-order")
public class PlaceOrderServlet extends HttpServlet {

    // Repository để xử lý DB
    private OrderRepository orderRepository = new OrderRepository();
    private WebRepository webRepository = new WebRepository();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        HttpSession session = req.getSession();
        Cart cart = (Cart) session.getAttribute("cart");
        User currentUser = (User) session.getAttribute("currentUser");

        // 1. Kiểm tra đăng nhập
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // 2. Kiểm tra giỏ hàng
        if (cart == null || cart.isEmpty()) {
            req.setAttribute("error", "Giỏ hàng trống!");
            req.getRequestDispatcher("/cart.jsp").forward(req, resp);
            return;
        }

        try {
            // 3. Lấy thông tin từ form checkout.jsp
            String fullName = req.getParameter("fullName");
            String phone = req.getParameter("phone");
            String address = req.getParameter("address");
            String notes = req.getParameter("notes");
            String paymentMethod = req.getParameter("paymentMethod");
            String email = req.getParameter("email");

            // 4. Validate dữ liệu đầu vào
            if (fullName == null || fullName.trim().isEmpty()) {
                throw new Exception("Vui lòng nhập họ tên!");
            }
            if (phone == null || phone.trim().isEmpty()) {
                throw new Exception("Vui lòng nhập số điện thoại!");
            }
            if (address == null || address.trim().isEmpty()) {
                throw new Exception("Vui lòng nhập địa chỉ giao hàng!");
            }
            if (email == null || email.trim().isEmpty() || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new Exception("Email không hợp lệ!");
            }

            // 5. Kiểm tra tồn kho lần cuối trước khi lưu DB
            // (Mặc dù OrderRepository có xử lý, nhưng check trước ở đây để báo lỗi chi tiết cho user)
            for (CartItem item : cart.getItems()) {
                WebModel product = webRepository.getById(item.getProduct().getId());
                if (product == null) {
                    throw new Exception("Sản phẩm " + item.getProduct().getTenAo() + " không tồn tại!");
                }
                if (product.getSoLuong() < item.getQuantity()) {
                    throw new Exception("Sản phẩm " + item.getProduct().getTenAo() +
                            " chỉ còn " + product.getSoLuong() + " sản phẩm! Vui lòng cập nhật giỏ hàng.");
                }
            }

            // 6. Tạo đối tượng Order để chuẩn bị lưu
            Order order = new Order();
            String orderCode = generateOrderCode(); // Tạo mã đơn hàng DH...

            order.setOrderCode(orderCode);
            order.setCustomerName(fullName.trim());
            order.setCustomerPhone(phone.trim());
            order.setCustomerEmail(email.trim());
            order.setShippingAddress(address.trim());
            order.setNote(notes != null ? notes.trim() : "");
            order.setPaymentMethod(paymentMethod);
            order.setTotalAmount(cart.getTotalPrice());
            order.setOrderDate(new Date()); // Ngày hiện tại
            order.setStatus("Chờ xác nhận");

            // 7. GỌI REPOSITORY ĐỂ LƯU VÀO DATABASE
            // Hàm này sẽ lưu Order, OrderDetails và Tự động trừ tồn kho trong 1 Transaction
            boolean isSaved = orderRepository.createOrder(order, cart);

            if (!isSaved) {
                throw new Exception("Lỗi hệ thống: Không thể tạo đơn hàng. Vui lòng thử lại sau!");
            }

            // 8. Lưu thông tin hiển thị trang Success (Session tạm)
            session.setAttribute("orderCode", orderCode);
            // Lưu đối tượng OrderInfo để hiển thị đầy đủ bên trang success
            Order successOrderInfo = new Order();
            successOrderInfo.setOrderCode(orderCode);
            successOrderInfo.setCustomerName(fullName);
            successOrderInfo.setCustomerEmail(email);
            successOrderInfo.setCustomerPhone(phone);
            successOrderInfo.setShippingAddress(address);
            successOrderInfo.setPaymentMethod(paymentMethod);
            successOrderInfo.setTotalAmount(cart.getTotalPrice());

            session.setAttribute("orderInfo", successOrderInfo); // Dùng cái này ở order-success.jsp

            // 9. Gửi Email cảm ơn (Bất đồng bộ - Không để lỗi email chặn quy trình)
            try {
                OrderEmailService.sendOrderThankYouEmail(
                        email.trim(),
                        fullName.trim(),
                        orderCode,
                        phone.trim(),
                        address.trim(),
                        cart,
                        cart.getTotalPrice()
                );
            } catch (Exception emailError) {
                System.err.println("⚠️ Không thể gửi email: " + emailError.getMessage());
            }

            // 10. Xóa giỏ hàng và chuyển hướng
            cart.clear();
            session.setAttribute("cart", cart); // Cập nhật lại session giỏ hàng rỗng

            System.out.println("✅ Đặt hàng thành công: " + orderCode);
            resp.sendRedirect(req.getContextPath() + "/order-success");

        } catch (Exception e) {
            // Xử lý lỗi: Log và quay lại trang checkout với thông báo lỗi
            e.printStackTrace();
            req.setAttribute("error", e.getMessage());
            req.setAttribute("cart", cart); // Gửi lại cart để hiển thị

            // Giữ lại thông tin user đã nhập để họ không phải gõ lại
            req.setAttribute("enteredFullName", req.getParameter("fullName"));
            req.setAttribute("enteredPhone", req.getParameter("phone"));
            req.setAttribute("enteredAddress", req.getParameter("address"));
            req.setAttribute("enteredEmail", req.getParameter("email"));

            req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
        }
    }

    /**
     * Tạo mã đơn hàng dựa trên thời gian thực
     * Ví dụ: DH20231025123045
     */
    private String generateOrderCode() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        return "DH" + timestamp;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Nếu truy cập trực tiếp link /place-order bằng GET thì đá về checkout
        resp.sendRedirect(req.getContextPath() + "/checkout");
    }
}