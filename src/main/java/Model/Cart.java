package Model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Cart implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<CartItem> items;

    public Cart() {
        this.items = new ArrayList<>();
    }

    /**
     * Lấy danh sách sản phẩm trong giỏ
     */
    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items;
    }

    /**
     * Thêm sản phẩm vào giỏ hàng
     * @param product: Thông tin sản phẩm
     * @param quantity: Số lượng thêm
     * @param size: Size khách chọn
     */
    public void addItem(WebModel product, int quantity, String size) {
        if (size == null) size = ""; // Xử lý nếu size null

        for (CartItem item : items) {
            // Nếu sản phẩm đã tồn tại (Cùng ID và Cùng Size) -> Tăng số lượng
            if (item.getProduct().getId() == product.getId() &&
                    item.getSelectedSize().equals(size)) {
                item.increaseQuantity(quantity);
                return;
            }
        }

        // Nếu chưa có -> Thêm mới
        CartItem newItem = new CartItem(product, quantity, size);
        items.add(newItem);
    }

    /**
     * Cập nhật số lượng sản phẩm
     * @param productId: ID sản phẩm
     * @param size: Size cần cập nhật
     * @param quantity: Số lượng mới
     */
    public void updateQuantity(int productId, String size, int quantity) {
        if (size == null) size = "";

        for (CartItem item : items) {
            if (item.getProduct().getId() == productId &&
                    item.getSelectedSize().equals(size)) {

                if (quantity > 0) {
                    item.setQuantity(quantity);
                } else {
                    // Nếu số lượng <= 0 thì xóa luôn
                    removeItem(productId, size);
                }
                return;
            }
        }
    }

    /**
     * Xóa sản phẩm khỏi giỏ
     */
    public void removeItem(int productId, String size) {
        if (size == null) size = "";

        Iterator<CartItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            CartItem item = iterator.next();
            if (item.getProduct().getId() == productId &&
                    item.getSelectedSize().equals(size)) {
                iterator.remove();
                return;
            }
        }
    }

    /**
     * Xóa toàn bộ giỏ hàng
     */
    public void clear() {
        items.clear();
    }

    /**
     * Kiểm tra giỏ hàng có trống không
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Tính tổng số lượng sản phẩm trong giỏ
     */
    public int getTotalQuantity() {
        int total = 0;
        for (CartItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    /**
     * Tính tổng tiền giỏ hàng
     */
    public double getTotalPrice() {
        double total = 0;
        for (CartItem item : items) {
            total += item.getTotalPrice();
        }
        return total;
    }

    /**
     * Tính tổng số loại sản phẩm (dòng)
     */
    public int getTotalItems() {
        return items.size();
    }
}