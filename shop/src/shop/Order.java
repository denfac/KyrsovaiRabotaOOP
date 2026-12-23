package shop;

import java.time.LocalDateTime;
import java.util.List;

public class Order {
    private long orderId;
    private long customerId;
    private LocalDateTime orderDate;
    private String status; // Pending, Shipped, Delivered, Cancelled
    private double totalAmount;
    private List<OrderItem> items;

    public Order(long orderId, long customerId, LocalDateTime orderDate,
                 String status, double totalAmount, List<OrderItem> items) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.orderDate = orderDate;
        this.status = status;
        this.totalAmount = totalAmount;
        this.items = items;
    }

    public long getOrderId() { return orderId; }
    public long getCustomerId() { return customerId; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public String getStatus() { return status; }
    public double getTotalAmount() { return totalAmount; }
    public List<OrderItem> getItems() { return items; }

    @Override
    public String toString() {
        return "Order{" + orderId + ", customer=" + customerId + ", " + status + ", " + orderDate + "}";
    }
}