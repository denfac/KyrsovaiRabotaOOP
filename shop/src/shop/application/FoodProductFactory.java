package shop.application;

import shop.domain.FoodProduct;
import shop.domain.Product;
import shop.domain.ProductFactory;

import java.time.LocalDate;

public class FoodProductFactory implements ProductFactory {
    @Override
    public String getCategoryName() {
        return "Продукты питания";
    }

    @Override
    public String getExtraFieldLabel() {
        return "Срок годности (дней):";
    }

    @Override
    public String getDefaultExtraValue() {
        return "7";
    }

    @Override
    public Product create(int id, String name, double price, int quantity, String extraValue) {
        int days;
        try {
            days = Integer.parseInt(extraValue.trim());
        } catch (Exception e) {
            days = 7;
        }
        return new FoodProduct(id, name, price, quantity, LocalDate.now().plusDays(days));
    }
}