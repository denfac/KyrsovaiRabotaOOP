package shop.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class FoodProduct extends Product {
    private LocalDate expirationDate;

    public FoodProduct(int id, String name, double price, int quantity, LocalDate expirationDate) {
        super(id, name, price, quantity);
        this.expirationDate = expirationDate;
    }

    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) { this.expirationDate = expirationDate; }

    @Override
    public double calculateDiscount() {
        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), expirationDate);
        if (daysLeft < 0) return getPrice();
        if (daysLeft <= 3) return getPrice() * 0.50;
        if (daysLeft <= 7) return getPrice() * 0.30;
        if (daysLeft <= 14) return getPrice() * 0.15;
        return 0;
    }

    @Override
    public String getCategory() {
        return "Продукты питания";
    }

    @Override
    public String getInfo() {
        return super.getInfo() + " | Годен до: " + expirationDate;
    }

    @Override
    public String generateReport() {
        return super.generateReport() + " | Тип: Продукт питания";
    }
}