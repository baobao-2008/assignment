package Model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Cart implements Serializable {
    private static final long serialVerionUID = 1L;
    private List<CartItem> items;

    public Cart() {
        this.items = new ArrayList<>();
    }

    public Cart(List<CartItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    //Thêm sản phẩm vào giỏ hàng
    public void addItem (WebModel product, int quantity){
        for (CartItem item : items) {
            if (item.getProduct().getId() == product.getId()) {
                item.increaseQuantity(quantity);
                return;
            }
        }

        // Nếu chưa có thì thêm mới
        CartItem newItem = new CartItem(product, quantity);
        items.add(newItem);
    }

    // Xóa sản phẩm khỏi giỏ hàng
    public void removeItem(int productId){
        items.removeIf(item -> item.getProduct().getId() == productId);
    }

    // Cập nhật số lượng sản phẩm
    public void updateQuantity(int productId, int newQuantity) {
        for (CartItem item : items){
            if (item.getProduct().getId() == productId) {
                if (newQuantity <= 0) {
                    removeItem(productId);
                } else {
                    item.setQuantity(newQuantity);
                }
                return;
            }
        }
    }

    //Xóa toàn bộ sản phẩm
    public void clear(){
        items.clear();
    }

    public List<CartItem> getItems(){
        return items;
    }

    public int getTotalItems(){
        return items.size();
    }

    public int getTotalQuantity(){
        int total = 0;
        for (CartItem item : items){
            total += item.getQuantity();
        }
        return total;
    }

    public double getTotalPrice(){
        double total = 0;
        for (CartItem item : items){
            total += item.getTotalPrice();
        }
        return total;
    }

    public boolean isEmpty(){
        return items.isEmpty();
    }
}
