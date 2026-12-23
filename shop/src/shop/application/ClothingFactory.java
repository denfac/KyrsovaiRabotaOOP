package shop.application;

import shop.domain.Clothing;
import shop.domain.Product;
import shop.domain.ProductFactory;

public class ClothingFactory implements ProductFactory {
    @Override
    public String getCategoryName() {
        return "Одежда";
    }

    @Override
    public String getExtraFieldLabel() {
        return "Размер:";
    }

    @Override
    public String getDefaultExtraValue() {
        return "";
    }

    @Override
    public Product create(int id, String name, double price, int quantity, String extraValue) {
        String size = (extraValue == null || extraValue.isEmpty()) ? "Не указан" : extraValue;
        return new Clothing(id, name, price, quantity, size);
    }
}