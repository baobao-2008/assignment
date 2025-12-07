package Repository;

import JDBC.dbConnector;
import Model.Cart;
import Model.CartItem;
import Model.Order;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {

    // Lưu đơn hàng vào DB (Sử dụng Transaction để đảm bảo toàn vẹn dữ liệu)
    public boolean createOrder(Order order, Cart cart) {
        Connection conn = null;
        PreparedStatement psOrder = null;
        PreparedStatement psDetail = null;
        PreparedStatement psUpdateStock = null;
        ResultSet rs = null;

        String sqlOrder = "INSERT INTO Orders (orderCode, customerName, customerPhone, customerEmail, shippingAddress, paymentMethod, totalAmount, note) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO OrderDetails (orderId, productId, productName, quantity, price, selectedSize) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlUpdateStock = "UPDATE Ao SET soLuong = soLuong - ? WHERE id = ?";

        try {
            conn = dbConnector.getConnection();
            conn.setAutoCommit(false); // ⚠️ BẮT ĐẦU TRANSACTION

            // 1. Insert bảng Orders
            psOrder = conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS);
            psOrder.setString(1, order.getOrderCode());
            psOrder.setString(2, order.getCustomerName());
            psOrder.setString(3, order.getCustomerPhone());
            psOrder.setString(4, order.getCustomerEmail());
            psOrder.setString(5, order.getShippingAddress());
            psOrder.setString(6, order.getPaymentMethod());
            psOrder.setDouble(7, order.getTotalAmount());
            psOrder.setString(8, order.getNote());
            psOrder.executeUpdate();

            // Lấy ID đơn hàng vừa tạo
            rs = psOrder.getGeneratedKeys();
            int orderId = 0;
            if (rs.next()) {
                orderId = rs.getInt(1);
            }

            // 2. Insert OrderDetails & Trừ tồn kho
            psDetail = conn.prepareStatement(sqlDetail);
            psUpdateStock = conn.prepareStatement(sqlUpdateStock);

            for (CartItem item : cart.getItems()) {
                // Thêm chi tiết
                psDetail.setInt(1, orderId);
                psDetail.setInt(2, item.getProduct().getId());
                psDetail.setString(3, item.getProduct().getTenAo());
                psDetail.setInt(4, item.getQuantity());
                psDetail.setDouble(5, item.getProduct().getGia());
                psDetail.setString(6, item.getSelectedSize()); // Size khách chọn
                psDetail.addBatch();

                // Trừ tồn kho
                psUpdateStock.setInt(1, item.getQuantity());
                psUpdateStock.setInt(2, item.getProduct().getId());
                psUpdateStock.addBatch();
            }

            psDetail.executeBatch();
            psUpdateStock.executeBatch();

            conn.commit(); // ✅ XÁC NHẬN TRANSACTION
            return true;

        } catch (Exception e) {
            try {
                if (conn != null) conn.rollback(); // ❌ GẶP LỖI THÌ ROLLBACK
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            // Đóng resources... (giống các file cũ)
        }
    }
    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM Orders ORDER BY orderDate DESC";
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Order o = new Order();
                o.setId(rs.getInt("id"));
                o.setOrderCode(rs.getString("orderCode"));
                o.setCustomerName(rs.getString("customerName"));
                o.setTotalAmount(rs.getDouble("totalAmount"));
                o.setStatus(rs.getString("status"));
                o.setOrderDate(rs.getTimestamp("orderDate"));
                list.add(o);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}