package Repository;

import JDBC.dbConnector;
import Model.WebModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WebRepository {

    /**
     * Lấy tất cả sản phẩm
     */
    public List<WebModel> getAll() {
        List<WebModel> list = new ArrayList<>();
        String sql = "SELECT * FROM Ao ORDER BY id";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapResultSetToWebModel(rs));
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi getAll: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, rs);
        }
        return list;
    }

    /**
     * Lấy sản phẩm theo ID
     */
    public WebModel getById(int id) {
        String sql = "SELECT * FROM Ao WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToWebModel(rs);
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi getById: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, rs);
        }
        return null;
    }

    /**
     * Thêm sản phẩm mới
     */
    public boolean add(WebModel ao) {
        String sql = "INSERT INTO Ao (tenAo, chatLieu, mauAo, sizeAo, soLuong, gia, hinhAnh, isHot) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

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
                rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    ao.setId(rs.getInt(1));
                }
                System.out.println("✅ Thêm sản phẩm thành công! ID: " + ao.getId());
                return true;
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi add: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, rs);
        }
        return false;
    }

    /**
     * Cập nhật sản phẩm
     */
    public boolean update(WebModel ao) {
        String sql = "UPDATE Ao SET tenAo = ?, chatLieu = ?, mauAo = ?, sizeAo = ?, " +
                "soLuong = ?, gia = ?, hinhAnh = ?, isHot = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);

            ps.setString(1, ao.getTenAo());
            ps.setString(2, ao.getChatLieu());
            ps.setString(3, ao.getMauAo());
            ps.setString(4, ao.getSizeAo());
            ps.setInt(5, ao.getSoLuong());
            ps.setDouble(6, ao.getGia());
            ps.setString(7, ao.getHinhAnh());
            ps.setBoolean(8, ao.isHot());
            ps.setInt(9, ao.getId());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                System.out.println("✅ Cập nhật sản phẩm thành công! ID: " + ao.getId());
                return true;
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi update: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    /**
     * Xóa sản phẩm
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM Ao WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                System.out.println("✅ Xóa sản phẩm thành công! ID: " + id);
                return true;
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi delete: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    /**
     * Lấy danh sách sản phẩm HOT
     */
    public List<WebModel> getHotProducts() {
        List<WebModel> list = new ArrayList<>();
        String sql = "SELECT * FROM Ao WHERE isHot = 1 ORDER BY id";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapResultSetToWebModel(rs));
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi getHotProducts: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, rs);
        }
        return list;
    }

    /**
     * Đánh dấu sản phẩm là HOT
     */
    public boolean setHot(int id, boolean isHot) {
        String sql = "UPDATE Ao SET isHot = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);

            ps.setBoolean(1, isHot);
            ps.setInt(2, id);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                System.out.println("✅ Set HOT=" + isHot + " cho sản phẩm ID: " + id);
                return true;
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi setHot: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    /**
     * Toggle trạng thái HOT của sản phẩm
     */
    public boolean toggleHot(int id) {
        String sql = "UPDATE Ao SET isHot = CASE WHEN isHot = 1 THEN 0 ELSE 1 END WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                System.out.println("✅ Toggle HOT cho sản phẩm ID: " + id);
                return true;
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi toggleHot: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    /**
     * Lấy top N sản phẩm bán chạy (số lượng còn lại thấp = bán nhiều)
     */
    public List<WebModel> getTopSellingProducts(int limit) {
        List<WebModel> list = new ArrayList<>();
        String sql = "SELECT TOP (?) * FROM Ao ORDER BY soLuong ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, limit);

            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToWebModel(rs));
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi getTopSellingProducts: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, rs);
        }
        return list;
    }

    /**
     * Gợi ý sản phẩm HOT tự động dựa trên số lượng bán
     * (Những sản phẩm có số lượng còn lại thấp = bán chạy)
     */
    public List<WebModel> getSuggestedHotProducts(int threshold) {
        List<WebModel> list = new ArrayList<>();
        String sql = "SELECT TOP 5 * FROM Ao WHERE isHot = 0 AND soLuong < ? ORDER BY soLuong ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, threshold);

            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToWebModel(rs));
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi getSuggestedHotProducts: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, rs);
        }
        return list;
    }

    /**
     * Lọc sản phẩm theo nhiều tiêu chí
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

        sql.append(" ORDER BY id");

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql.toString());

            // Set parameters
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToWebModel(rs));
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi filter: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, rs);
        }
        return list;
    }

    /**
     * Tìm kiếm sản phẩm theo tên
     */
    public List<WebModel> searchByName(String keyword) {
        List<WebModel> list = new ArrayList<>();
        String sql = "SELECT * FROM Ao WHERE tenAo LIKE ? ORDER BY id";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");

            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToWebModel(rs));
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi searchByName: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, rs);
        }
        return list;
    }

    /**
     * Lấy sản phẩm theo khoảng giá
     */
    public List<WebModel> getByPriceRange(double minPrice, double maxPrice) {
        List<WebModel> list = new ArrayList<>();
        String sql = "SELECT * FROM Ao WHERE gia BETWEEN ? AND ? ORDER BY gia ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setDouble(1, minPrice);
            ps.setDouble(2, maxPrice);

            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToWebModel(rs));
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi getByPriceRange: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, rs);
        }
        return list;
    }

    /**
     * Cập nhật số lượng sản phẩm (dùng khi mua hàng)
     */
    public boolean updateQuantity(int id, int newQuantity) {
        String sql = "UPDATE Ao SET soLuong = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, newQuantity);
            ps.setInt(2, id);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                System.out.println("✅ Cập nhật số lượng cho sản phẩm ID: " + id + " = " + newQuantity);
                return true;
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi updateQuantity: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    /**
     * Kiểm tra số lượng tồn kho
     */
    public boolean checkStock(int id, int requestedQuantity) {
        WebModel ao = getById(id);
        return ao != null && ao.getSoLuong() >= requestedQuantity;
    }

    /**
     * Map ResultSet sang WebModel object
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

    /**
     * Đóng resources để tránh memory leak
     */
    private void closeResources(Connection conn, PreparedStatement ps, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi đóng resources: " + e.getMessage());
        }
    }
}