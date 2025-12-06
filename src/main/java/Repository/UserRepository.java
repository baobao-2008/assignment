package Repository;

import JDBC.dbConnector;
import Model.User;
import Model.User.UserRole;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {

    /**
     * Xác thực đăng nhập
     */
    public User authenticate(String username, String password) {
        String sql = "SELECT * FROM Users WHERE username = ? AND password = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);

            rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi authenticate: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, rs);
        }
        return null;
    }

    /**
     * Tìm user theo username
     */
    public User findByUsername(String username) {
        String sql = "SELECT * FROM Users WHERE username = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);

            rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi findByUsername: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, rs);
        }
        return null;
    }

    /**
     * Lấy tất cả users
     */
    public List<User> getAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM Users";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi getAll: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, rs);
        }
        return users;
    }

    /**
     * Lấy user theo ID
     */
    public User getById(int id) {
        String sql = "SELECT * FROM Users WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToUser(rs);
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
     * Thêm user mới
     */
    public boolean add(User user) {
        String sql = "INSERT INTO Users (username, password, fullName, role) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getRole().getCode());

            int affected = ps.executeUpdate();

            if (affected > 0) {
                rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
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
     * Cập nhật user
     */
    public boolean update(User user) {
        String sql = "UPDATE Users SET username = ?, password = ?, fullName = ?, role = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getRole().getCode());
            ps.setInt(5, user.getId());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("❌ Lỗi update: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    /**
     * Xóa user
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM Users WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;

        try {
            conn = dbConnector.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("❌ Lỗi delete: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(conn, ps, null);
        }
        return false;
    }

    /**
     * Đổi mật khẩu
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user != null && user.getPassword().equals(oldPassword)) {
            String sql = "UPDATE Users SET password = ? WHERE id = ?";
            Connection conn = null;
            PreparedStatement ps = null;

            try {
                conn = dbConnector.getConnection();
                ps = conn.prepareStatement(sql);
                ps.setString(1, newPassword);
                ps.setInt(2, userId);

                return ps.executeUpdate() > 0;
            } catch (Exception e) {
                System.err.println("❌ Lỗi changePassword: " + e.getMessage());
                e.printStackTrace();
            } finally {
                closeResources(conn, ps, null);
            }
        }
        return false;
    }

    /**
     * Map ResultSet sang User object
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("fullName"));
        user.setRole(UserRole.fromCode(rs.getString("role")));
        return user;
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