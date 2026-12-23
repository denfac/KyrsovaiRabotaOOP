package shop;

import java.time.LocalDateTime;

public class Payment {
    private long paymentId;
    private long orderId;
    private LocalDateTime paymentDate;
    private double amount;
    private String status; // Completed, Failed, Pending

    public Payment(long paymentId, long orderId, LocalDateTime paymentDate,
                   double amount, String status) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.paymentDate = paymentDate;
        this.amount = amount;
        this.status = status;
    }

    public long getPaymentId() { return paymentId; }
    public long getOrderId() { return orderId; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }

    @Override
    public String toString() {
        return "Payment{" + paymentId + ", order=" + orderId + ", " + amount + ", " + status + "}";
    }
}