package Model;

import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String username;
    private String password;
    private String fullName;
    private UserRole role;

    public enum UserRole {
        ADMIN("admin", "Quản trị viên"),
        STAFF_PRODUCT("staffsanpham", "Nhân viên quản lý sản phẩm"),
        STAFF_ORDER("staffhoadon", "Nhân viên xử lý đơn hàng"),
        VIEWER("viewer", "Người xem");

        private final String code;
        private final String displayName;

        UserRole(String code, String displayName) {
            this.code = code;
            this.displayName = displayName;
        }

        public String getCode() {
            return code;
        }

        public String getDisplayName() {
            return displayName;
        }

        public static UserRole fromCode(String code) {
            if (code == null || code.trim().isEmpty()) {
                System.err.println("⚠️ Role code is null or empty, defaulting to VIEWER");
                return VIEWER;
            }

            String normalizedCode = code.trim().toLowerCase();
            System.out.println("🔍 Converting role code: '" + code + "' -> '" + normalizedCode + "'");

            // Xử lý các trường hợp UPPERCASE từ database
            switch (normalizedCode) {
                case "admin":
                    return ADMIN;
                case "staff_product":
                case "staffsanpham":
                    return STAFF_PRODUCT;
                case "staff_order":
                case "staffhoadon":
                    return STAFF_ORDER;
                case "viewer":
                    return VIEWER;
                default:
                    System.err.println("⚠️ Unknown role code: '" + code + "', defaulting to VIEWER");
                    return VIEWER;
            }
        }
    }

    public User() {
    }

    public User(int id, String username, String password, String fullName, UserRole role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    // Permission checking methods
    public boolean canManageProducts() {
        return role == UserRole.ADMIN || role == UserRole.STAFF_PRODUCT;
    }

    public boolean canManageOrders() {
        return role == UserRole.ADMIN || role == UserRole.STAFF_ORDER;
    }

    public boolean canManageUsers() {
        return role == UserRole.ADMIN;
    }

    public boolean canManageSettings() {
        return role == UserRole.ADMIN;
    }

    public boolean isViewer() {
        return role == UserRole.VIEWER;
    }
}