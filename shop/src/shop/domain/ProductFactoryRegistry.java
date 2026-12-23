package shop.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProductFactoryRegistry {
    private final List<ProductFactory> factories = new ArrayList<>();

    public void register(ProductFactory factory) {
        factories.add(factory);
    }

    public List<String> getCategoryNames() {
        List<String> names = new ArrayList<>();
        for (ProductFactory f : factories) {
            names.add(f.getCategoryName());
        }
        return names;
    }

    public ProductFactory findByCategory(String categoryName) {
        for (ProductFactory f : factories) {
            if (f.getCategoryName().equals(categoryName)) {
                return f;
            }
        }
        return null;
    }

    public Product create(String categoryName, int id, String name,
                          double price, int quantity, String extraValue) {
        ProductFactory f = findByCategory(categoryName);
        if (f == null) {
            throw new IllegalArgumentException("Неизвестная категория: " + categoryName);
        }
        return f.create(id, name, price, quantity, extraValue);
    }

    public List<ProductFactory> getFactories() {
        return Collections.unmodifiableList(factories);
    }
}