package shop.domain;

public class OrderItem {
    private long productId;
    private int quantity;
    private double price;

    public OrderItem(long productId, int quantity, double price) {
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
    }

    public long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }

    @Override
    public String toString() {
        return "OrderItem{productId=" + productId + ", qty=" + quantity + ", price=" + price + "}";
    }
}