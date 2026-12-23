package shop;

import java.time.LocalDateTime;

public class Shipment {
    private long shipmentId;
    private long orderId;
    private LocalDateTime shipmentDate;
    private String status; // Shipped, InTransit, Delivered
    private String trackingNumber;

    public Shipment(long shipmentId, long orderId, LocalDateTime shipmentDate,
                    String status, String trackingNumber) {
        this.shipmentId = shipmentId;
        this.orderId = orderId;
        this.shipmentDate = shipmentDate;
        this.status = status;
        this.trackingNumber = trackingNumber;
    }

    public long getShipmentId() { return shipmentId; }
    public long getOrderId() { return orderId; }
    public LocalDateTime getShipmentDate() { return shipmentDate; }
    public String getStatus() { return status; }
    public String getTrackingNumber() { return trackingNumber; }

    @Override
    public String toString() {
        return "Shipment{" + shipmentId + ", order=" + orderId + ", " + shipmentDate + ", " + status + "}";
    }
}