package shop.domain;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public interface ProductRepository {
    List<Product> findAll();
    Optional<Product> findById(int id);
    void add(Product product);
    void removeIf(Predicate<Product> condition);
    int nextId();
}