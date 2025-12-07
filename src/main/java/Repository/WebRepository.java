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
     * Lấy tất cả sản phẩm từ bảng Ao (CÓ HỖ TRỢ ĐA NGÔN NGỮ)
     */
    public List<WebModel> getAll() {
        List<WebModel> list = new ArrayList<>();
        String sql = "SELECT id, tenAo, tenAo_EN, chatLieu, chatLieu_EN, mauAo, mauAo_EN, " +
                "sizeAo, soLuong, gia, hinhAnh, isHot FROM Ao ORDER BY id DESC";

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
     * Lấy sản phẩm theo ID (CÓ HỖ TRỢ ĐA NGÔN NGỮ)
     */
    public WebModel getById(int id) {
        String sql = "SELECT id, tenAo, tenAo_EN, chatLieu, chatLieu_EN, mauAo, mauAo_EN, " +
                "sizeAo, soLuong, gia, hinhAnh, isHot FROM Ao WHERE id = ?";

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
     * Thêm sản phẩm mới (CÓ HỖ TRỢ ĐA NGÔN NGỮ)
     */
    public boolean add(WebModel ao) {
        String sql = "INSERT INTO Ao (tenAo, tenAo_EN, chatLieu, chatLieu_EN, mauAo, mauAo_EN, " +
                "sizeAo, soLuong, gia, hinhAnh, isHot) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, ao.getTenAo());
            ps.setString(2, ao.getTenAo_EN());
            ps.setString(3, ao.getChatLieu());
            ps.setString(4, ao.getChatLieu_EN());
            ps.setString(5, ao.getMauAo());
            ps.setString(6, ao.getMauAo_EN());
            ps.setString(7, ao.getSizeAo());
            ps.setInt(8, ao.getSoLuong());
            ps.setDouble(9, ao.getGia());
            ps.setString(10, ao.getHinhAnh());
            ps.setBoolean(11, ao.isHot());

            int affected = ps.executeUpdate();

            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        ao.setId(rs.getInt(1));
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
     * Cập nhật sản phẩm (CÓ HỖ TRỢ ĐA NGÔN NGỮ)
     */
    public boolean update(WebModel ao) {
        String sql = "UPDATE Ao SET tenAo = ?, tenAo_EN = ?, chatLieu = ?, chatLieu_EN = ?, " +
                "mauAo = ?, mauAo_EN = ?, sizeAo = ?, soLuong = ?, gia = ?, " +
                "hinhAnh = ?, isHot = ? WHERE id = ?";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ao.getTenAo());
            ps.setString(2, ao.getTenAo_EN());
            ps.setString(3, ao.getChatLieu());
            ps.setString(4, ao.getChatLieu_EN());
            ps.setString(5, ao.getMauAo());
            ps.setString(6, ao.getMauAo_EN());
            ps.setString(7, ao.getSizeAo());
            ps.setInt(8, ao.getSoLuong());
            ps.setDouble(9, ao.getGia());
            ps.setString(10, ao.getHinhAnh());
            ps.setBoolean(11, ao.isHot());
            ps.setInt(12, ao.getId());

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
     * Toggle (Đảo trạng thái) HOT của sản phẩm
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
     * Set cứng trạng thái Hot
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
     * Gợi ý sản phẩm sắp hết hàng (CÓ HỖ TRỢ ĐA NGÔN NGỮ)
     */
    public List<WebModel> getSuggestedHotProducts(int threshold) {
        List<WebModel> list = new ArrayList<>();
        String sql = "SELECT TOP 5 id, tenAo, tenAo_EN, chatLieu, chatLieu_EN, mauAo, mauAo_EN, " +
                "sizeAo, soLuong, gia, hinhAnh, isHot " +
                "FROM Ao WHERE isHot = 0 AND soLuong < ? ORDER BY soLuong ASC";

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
     * Tìm kiếm theo tên (TÌM CẢ TIẾNG VIỆT VÀ TIẾNG ANH)
     */
    public List<WebModel> searchByName(String keyword) {
        List<WebModel> list = new ArrayList<>();
        String sql = "SELECT id, tenAo, tenAo_EN, chatLieu, chatLieu_EN, mauAo, mauAo_EN, " +
                "sizeAo, soLuong, gia, hinhAnh, isHot " +
                "FROM Ao WHERE tenAo LIKE ? OR tenAo_EN LIKE ? ORDER BY id DESC";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);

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
        StringBuilder sql = new StringBuilder(
                "SELECT id, tenAo, tenAo_EN, chatLieu, chatLieu_EN, mauAo, mauAo_EN, " +
                        "sizeAo, soLuong, gia, hinhAnh, isHot FROM Ao WHERE 1=1"
        );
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

    // ==================== PHẦN 4: THỐNG KÊ & LOG ====================

    /**
     * Ghi log lịch sử thay đổi sản phẩm
     */
    public void logProductChange(String action, String productName, String desc, String user) {
        String sql = "INSERT INTO ProductLogs (actionType, productName, description, performedBy) " +
                "VALUES (?, ?, ?, ?)";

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
     * Lấy danh sách Log hoạt động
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
     * Top 5 sản phẩm bán chạy nhất (CÓ HỖ TRỢ ĐA NGÔN NGỮ)
     */
    public List<WebModel> getTopSellingReal() {
        List<WebModel> list = new ArrayList<>();
        String sql = "SELECT TOP 5 p.id, p.tenAo, p.tenAo_EN, p.chatLieu, p.chatLieu_EN, " +
                "p.mauAo, p.mauAo_EN, p.sizeAo, p.soLuong, p.gia, p.hinhAnh, p.isHot, " +
                "SUM(d.quantity) as daBan " +
                "FROM Ao p " +
                "JOIN OrderDetails d ON p.id = d.productId " +
                "GROUP BY p.id, p.tenAo, p.tenAo_EN, p.chatLieu, p.chatLieu_EN, " +
                "p.mauAo, p.mauAo_EN, p.sizeAo, p.soLuong, p.gia, p.hinhAnh, p.isHot " +
                "ORDER BY daBan DESC";

        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                WebModel ao = new WebModel();
                ao.setId(rs.getInt("id"));
                ao.setTenAo(rs.getString("tenAo"));
                ao.setTenAo_EN(rs.getString("tenAo_EN"));
                ao.setChatLieu(rs.getString("chatLieu"));
                ao.setChatLieu_EN(rs.getString("chatLieu_EN"));
                ao.setMauAo(rs.getString("mauAo"));
                ao.setMauAo_EN(rs.getString("mauAo_EN"));
                ao.setSizeAo(rs.getString("sizeAo"));
                ao.setSoLuong(rs.getInt("soLuong"));
                ao.setGia(rs.getDouble("gia"));
                ao.setHinhAnh(rs.getString("hinhAnh"));
                ao.setHot(rs.getBoolean("isHot"));
                list.add(ao);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ==================== UTILS (HELPER) ====================

    /**
     * Cập nhật số lượng sản phẩm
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
     * Hàm map dữ liệu từ ResultSet sang Object WebModel (HỖ TRỢ ĐA NGÔN NGỮ)
     */
    private WebModel mapResultSetToWebModel(ResultSet rs) throws SQLException {
        WebModel ao = new WebModel();
        ao.setId(rs.getInt("id"));

        // Tiếng Việt
        ao.setTenAo(rs.getString("tenAo"));
        ao.setChatLieu(rs.getString("chatLieu"));
        ao.setMauAo(rs.getString("mauAo"));

        // Tiếng Anh (có thể null)
        ao.setTenAo_EN(rs.getString("tenAo_EN"));
        ao.setChatLieu_EN(rs.getString("chatLieu_EN"));
        ao.setMauAo_EN(rs.getString("mauAo_EN"));

        // Common fields
        ao.setSizeAo(rs.getString("sizeAo"));
        ao.setSoLuong(rs.getInt("soLuong"));
        ao.setGia(rs.getDouble("gia"));
        ao.setHinhAnh(rs.getString("hinhAnh"));
        ao.setHot(rs.getBoolean("isHot"));

        return ao;
    }
}