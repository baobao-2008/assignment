package Model;

import java.io.Serializable;

public class CartItem implements Serializable {
    private static  final long serialVersionUID=1L;
    private WebModel product; // Sản phẩm
    private int quantity;// Số lượng

    public CartItem() {
    }

    public CartItem(WebModel product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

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
    //Tính tổng tiền của item này
    public double getTotalPrice(){
        return product.getGia()*quantity;
    }
    //Tăng số lượng
    public void increaseQuantity(int amount){
        this.quantity+=amount;
    }
    //Giảm số lượng
    public void decreaseQuantity(int amount){
        this.quantity-=amount;
        if(this.quantity<0){
            this.quantity=0;
        }
    }
}
