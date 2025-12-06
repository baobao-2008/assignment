package Model;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String orderCode;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String shippingAddress;
    private List<OrderItem> items;
    private double totalAmount;
    private String paymentMethod;
    private String status;
    private Date orderDate;
    private String note;

    public Order() {
        this.orderDate = new Date();
        this.status = "PENDING";
    }

    // Inner class OrderItem
    public static class OrderItem implements Serializable {
        private static final long serialVersionUID = 1L;
        private WebModel product;
        private int quantity;
        private double price;
        private double subtotal;

        public OrderItem() {}

        public OrderItem(WebModel product, int quantity) {
            this.product = product;
            this.quantity = quantity;
            this.price = product.getGia();
            this.subtotal = price * quantity;
        }

        public WebModel getProduct() { return product; }
        public void setProduct(WebModel product) { this.product = product; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) {
            this.quantity = quantity;
            this.subtotal = this.price * quantity;
        }
        public double getPrice() { return price; }
        public void setPrice(double price) {
            this.price = price;
            this.subtotal = this.quantity * price;
        }
        public double getSubtotal() { return subtotal; }
        public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getOrderDate() { return orderDate; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}