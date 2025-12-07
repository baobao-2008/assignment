package Repository;

import JDBC.dbConnector;
import Model.Banner;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BannerRepository {

    // Lấy tất cả banner (cho Admin)
    public List<Banner> getAll() {
        List<Banner> list = new ArrayList<>();
        String sql = "SELECT * FROM Banners ORDER BY displayOrder ASC";
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Banner(
                        rs.getInt("id"),
                        rs.getString("imagePath"),
                        rs.getString("title"),
                        rs.getInt("displayOrder"),
                        rs.getBoolean("isVisible")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // Lấy banner đang hiện (cho trang chủ)
    public List<Banner> getActiveBanners() {
        List<Banner> list = new ArrayList<>();
        String sql = "SELECT * FROM Banners WHERE isVisible = 1 ORDER BY displayOrder ASC";
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Banner(
                        rs.getInt("id"),
                        rs.getString("imagePath"),
                        rs.getString("title"),
                        rs.getInt("displayOrder"),
                        rs.getBoolean("isVisible")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // Thêm banner
    public boolean add(Banner banner) {
        String sql = "INSERT INTO Banners (imagePath, title, displayOrder, isVisible) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, banner.getImagePath());
            ps.setString(2, banner.getTitle());
            ps.setInt(3, 1); // Mặc định thứ tự 1
            ps.setBoolean(4, true); // Mặc định hiện
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // Xóa banner
    public boolean delete(int id) {
        String sql = "DELETE FROM Banners WHERE id = ?";
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // Ẩn/Hiện banner
    public boolean toggleVisibility(int id) {
        String sql = "UPDATE Banners SET isVisible = CASE WHEN isVisible = 1 THEN 0 ELSE 1 END WHERE id = ?";
        try (Connection conn = dbConnector.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
}