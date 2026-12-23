package shop.infrastructure;

import shop.domain.Product;
import shop.domain.ProductRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class InMemoryProductRepository implements ProductRepository {
    private final List<Product> products = new ArrayList<>();

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(products);
    }

    @Override
    public Optional<Product> findById(int id) {
        for (Product p : products) {
            if (p.getId() == id) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    @Override
    public void add(Product product) {
        products.add(product);
    }

    @Override
    public void removeIf(Predicate<Product> condition) {
        products.removeIf(condition);
    }

    @Override
    public int nextId() {
        int max = 0;
        for (Product p : products) {
            if (p.getId() > max) max = p.getId();
        }
        return max + 1;
    }
}