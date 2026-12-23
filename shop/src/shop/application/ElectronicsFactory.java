package shop.application;

import shop.domain.Electronics;
import shop.domain.Product;
import shop.domain.ProductFactory;

public class ElectronicsFactory implements ProductFactory {
    @Override
    public String getCategoryName() {
        return "Электроника";
    }

    @Override
    public String getExtraFieldLabel() {
        return "Бренд:";
    }

    @Override
    public String getDefaultExtraValue() {
        return "";
    }

    @Override
    public Product create(int id, String name, double price, int quantity, String extraValue) {
        String brand = (extraValue == null || extraValue.isEmpty()) ? "Не указан" : extraValue;
        return new Electronics(id, name, price, quantity, brand);
    }
}