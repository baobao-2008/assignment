package Repository;

import JDBC.dbConnector;
import Model.ProductLog;
import Model.WebModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WebRepository {

    // ==================== PHẦN 1: QUẢN LÝ SẢN PHẨM (CRUD) ====================

    /**
     * Lấy tất cả sản phẩm từ bảng Ao
     */
    public List<WebModel> getAll() {
        List<WebModel> list = new ArrayList<>();
        // Sắp xếp ID giảm dần để thấy sản phẩm mới thêm lên đầu
        String sql = "SELECT * FROM Ao ORDER BY id DESC";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToWebModel(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy sản phẩm theo ID
     */
    public WebModel getById(int id) {
        String sql = "SELECT * FROM Ao WHERE id = ?";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToWebModel(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Thêm sản phẩm mới
     */
    public boolean add(WebModel ao) {
        String sql = "INSERT INTO Ao (tenAo, chatLieu, mauAo, sizeAo, soLuong, gia, hinhAnh, isHot) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, ao.getTenAo());
            ps.setString(2, ao.getChatLieu());
            ps.setString(3, ao.getMauAo());
            ps.setString(4, ao.getSizeAo());
            ps.setInt(5, ao.getSoLuong());
            ps.setDouble(6, ao.getGia());
            ps.setString(7, ao.getHinhAnh());
            ps.setBoolean(8, ao.isHot());

            int affected = ps.executeUpdate();

            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        ao.setId(rs.getInt(1)); // Cập nhật ID vừa sinh ra
                    }
                }
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Cập nhật sản phẩm
     */
    public boolean update(WebModel ao) {
        String sql = "UPDATE Ao SET tenAo = ?, chatLieu = ?, mauAo = ?, sizeAo = ?, " +
                "soLuong = ?, gia = ?, hinhAnh = ?, isHot = ? WHERE id = ?";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ao.getTenAo());
            ps.setString(2, ao.getChatLieu());
            ps.setString(3, ao.getMauAo());
            ps.setString(4, ao.getSizeAo());
            ps.setInt(5, ao.getSoLuong());
            ps.setDouble(6, ao.getGia());
            ps.setString(7, ao.getHinhAnh());
            ps.setBoolean(8, ao.isHot());
            ps.setInt(9, ao.getId());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Xóa sản phẩm
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM Ao WHERE id = ?";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ==================== PHẦN 2: LOGIC HOT & GỢI Ý ====================

    /**
     * Toggle (Đảo trạng thái) HOT của sản phẩm (Dùng cho nút bấm nhanh)
     */
    public boolean toggleHot(int id) {
        String sql = "UPDATE Ao SET isHot = CASE WHEN isHot = 1 THEN 0 ELSE 1 END WHERE id = ?";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Set cứng trạng thái Hot (Dùng trong form sửa)
     */
    public boolean setHot(int id, boolean isHot) {
        String sql = "UPDATE Ao SET isHot = ? WHERE id = ?";
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, isHot);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Gợi ý sản phẩm sắp hết hàng (nhưng chưa Hot) để user mua nhanh
     * Logic: Lấy top 5 sp chưa Hot và số lượng < ngưỡng (ví dụ 50)
     */
    public List<WebModel> getSuggestedHotProducts(int threshold) {
        List<WebModel> list = new ArrayList<>();
        String sql = "SELECT TOP 5 * FROM Ao WHERE isHot = 0 AND soLuong < ? ORDER BY soLuong ASC";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToWebModel(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ==================== PHẦN 3: TÌM KIẾM & LỌC ====================

    /**
     * Tìm kiếm theo tên (Like search)
     */
    public List<WebModel> searchByName(String keyword) {
        List<WebModel> list = new ArrayList<>();
        String sql = "SELECT * FROM Ao WHERE tenAo LIKE ? ORDER BY id DESC";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToWebModel(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Bộ lọc đa năng (Chất liệu, Màu, Size, Hot)
     */
    public List<WebModel> filter(String chatLieu, String mauSac, String size, Boolean isHot) {
        List<WebModel> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Ao WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (chatLieu != null && !chatLieu.isEmpty()) {
            sql.append(" AND chatLieu = ?");
            params.add(chatLieu);
        }
        if (mauSac != null && !mauSac.isEmpty()) {
            sql.append(" AND mauAo = ?");
            params.add(mauSac);
        }
        if (size != null && !size.isEmpty()) {
            sql.append(" AND sizeAo LIKE ?");
            params.add("%" + size + "%");
        }
        if (isHot != null) {
            sql.append(" AND isHot = ?");
            params.add(isHot);
        }
        sql.append(" ORDER BY id DESC");

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToWebModel(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ==================== PHẦN 4: THỐNG KÊ & LOG (THEO SQL BẠN CUNG CẤP) ====================

    /**
     * Ghi log lịch sử thay đổi sản phẩm vào bảng ProductLogs
     */
    public void logProductChange(String action, String productName, String desc, String user) {
        String sql = "INSERT INTO ProductLogs (actionType, productName, description, performedBy) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, action);
            ps.setString(2, productName);
            ps.setString(3, desc);
            ps.setString(4, user);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Lấy danh sách Log hoạt động từ bảng ProductLogs
     */
    public List<ProductLog> getAllLogs() {
        List<ProductLog> list = new ArrayList<>();
        String sql = "SELECT * FROM ProductLogs ORDER BY logDate DESC";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new ProductLog(
                        rs.getInt("id"),
                        rs.getString("actionType"),
                        rs.getString("productName"),
                        rs.getString("description"),
                        rs.getString("performedBy"),
                        rs.getTimestamp("logDate")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Top 5 sản phẩm bán chạy nhất THỰC TẾ (Join bảng Ao và OrderDetails)
     * Query này tính tổng số lượng (quantity) trong bảng OrderDetails theo từng sản phẩm
     */
    public List<WebModel> getTopSellingReal() {
        List<WebModel> list = new ArrayList<>();

        // SQL: Join Ao với OrderDetails, Group by thông tin Ao, Order by tổng số lượng bán giảm dần
        String sql = "SELECT TOP 5 p.id, p.tenAo, p.chatLieu, p.mauAo, p.sizeAo, p.soLuong, p.gia, p.hinhAnh, p.isHot, " +
                "SUM(d.quantity) as daBan " +
                "FROM Ao p " +
                "JOIN OrderDetails d ON p.id = d.productId " +
                "GROUP BY p.id, p.tenAo, p.chatLieu, p.mauAo, p.sizeAo, p.soLuong, p.gia, p.hinhAnh, p.isHot " +
                "ORDER BY daBan DESC";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Map dữ liệu vào object
                WebModel ao = new WebModel();
                ao.setId(rs.getInt("id"));
                ao.setTenAo(rs.getString("tenAo"));
                ao.setChatLieu(rs.getString("chatLieu"));
                ao.setMauAo(rs.getString("mauAo"));
                ao.setSizeAo(rs.getString("sizeAo"));
                ao.setSoLuong(rs.getInt("soLuong")); // Đây là số lượng còn trong kho
                ao.setGia(rs.getDouble("gia"));
                ao.setHinhAnh(rs.getString("hinhAnh"));
                ao.setHot(rs.getBoolean("isHot"));

                // (Optional) Nếu bạn muốn hiển thị số lượng đã bán, bạn có thể thêm field 'soldCount' vào WebModel
                // int daBan = rs.getInt("daBan");

                list.add(ao);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ==================== UTILS (HELPER) ====================

    /**
     * Cập nhật số lượng sản phẩm (Dùng khi thanh toán đơn hàng)
     */
    public boolean updateQuantity(int id, int newQuantity) {
        String sql = "UPDATE Ao SET soLuong = ? WHERE id = ?";
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, newQuantity);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Hàm map dữ liệu từ ResultSet sang Object WebModel
     */
    private WebModel mapResultSetToWebModel(ResultSet rs) throws SQLException {
        WebModel ao = new WebModel();
        ao.setId(rs.getInt("id"));
        ao.setTenAo(rs.getString("tenAo"));
        ao.setChatLieu(rs.getString("chatLieu"));
        ao.setMauAo(rs.getString("mauAo"));
        ao.setSizeAo(rs.getString("sizeAo"));
        ao.setSoLuong(rs.getInt("soLuong"));
        ao.setGia(rs.getDouble("gia"));
        ao.setHinhAnh(rs.getString("hinhAnh"));
        ao.setHot(rs.getBoolean("isHot"));
        return ao;
    }
}