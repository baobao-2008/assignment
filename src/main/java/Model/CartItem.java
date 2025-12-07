package Model;

import java.io.Serializable;
import java.util.Objects;

public class CartItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private WebModel product;     // Thông tin sản phẩm
    private int quantity;         // Số lượng mua
    private String selectedSize;  // Size khách chọn (Ví dụ: "M", "L", "XL")

    // Constructor mặc định
    public CartItem() {
    }

    // Constructor đầy đủ tham số
    public CartItem(WebModel product, int quantity, String selectedSize) {
        this.product = product;
        this.quantity = quantity;
        this.selectedSize = selectedSize;
    }

    // ================= GETTER & SETTER =================

    public WebModel getProduct() {
        return product;
    }

    public void setProduct(WebModel product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getSelectedSize() {
        return selectedSize;
    }

    public void setSelectedSize(String selectedSize) {
        this.selectedSize = selectedSize;
    }

    // ================= LOGIC NGHIỆP VỤ =================

    /**
     * Tính tổng tiền của item này (Giá x Số lượng)
     */
    public double getTotalPrice() {
        if (product != null) {
            return product.getGia() * quantity;
        }
        return 0.0;
    }

    /**
     * Tăng số lượng sản phẩm
     */
    public void increaseQuantity(int amount) {
        if (amount > 0) {
            this.quantity += amount;
        }
    }

    /**
     * Giảm số lượng sản phẩm
     */
    public void decreaseQuantity(int amount) {
        if (amount > 0) {
            this.quantity -= amount;
            if (this.quantity < 0) {
                this.quantity = 0;
            }
        }
    }

    // ================= EQUALS & HASHCODE =================
    // Cần thiết để phân biệt: Áo A size M sẽ KHÁC với Áo A size L

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartItem cartItem = (CartItem) o;

        // 2 Item được coi là giống nhau nếu cùng ID sản phẩm VÀ cùng Size
        return product.getId() == cartItem.product.getId() &&
                Objects.equals(selectedSize, cartItem.selectedSize);
    }

    @Override
    public int hashCode() {
        // Tạo mã hash dựa trên ID và Size
        return Objects.hash(product.getId(), selectedSize);
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "product=" + (product != null ? product.getTenAo() : "null") +
                ", quantity=" + quantity +
                ", size='" + selectedSize + '\'' +
                '}';
    }
}