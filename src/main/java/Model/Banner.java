package Model;

public class Banner {
    private int id;
    private String imagePath;
    private String title;
    private int displayOrder;
    private boolean isVisible;

    // 1. Constructor không tham số (Bắt buộc)
    public Banner() {
    }

    // 2. Constructor đầy đủ tham số
    public Banner(int id, String imagePath, String title, int displayOrder, boolean isVisible) {
        this.id = id;
        this.imagePath = imagePath;
        this.title = title;
        this.displayOrder = displayOrder;
        this.isVisible = isVisible;
    }

    // ================= GETTERS (Lấy dữ liệu) =================
    public int getId() {
        return id;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getTitle() {
        return title;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public boolean isVisible() {
        return isVisible;
    }

    // ================= SETTERS (BỔ SUNG PHẦN THIẾU) =================
    public void setId(int id) {
        this.id = id;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public void setTitle(String title) { // <--- Hàm này sẽ sửa lỗi đỏ ở Servlet
        this.title = title;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public void setVisible(boolean visible) {
        isVisible = visible;
    }
}