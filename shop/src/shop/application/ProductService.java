package shop.application;

import shop.domain.Product;
import shop.domain.ProductRepository;

import java.util.ArrayList;
import java.util.List;

public class ProductService {
    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public Product findById(int id) {
        return repository.findById(id).orElse(null);
    }

    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    public void addProduct(Product product) {
        repository.add(product);
    }

    public int nextId() {
        return repository.nextId();
    }

    public void removeProductsCheaperThan(double minPrice) {
        repository.removeIf(p -> p.getPrice() < minPrice);
    }

    public List<Product> findProducts(String keyword, String category) {
        List<Product> result = new ArrayList<>();
        String kw = keyword == null ? "" : keyword.trim();
        String cat = category == null ? "Все категории" : category;

        for (Product p : repository.findAll()) {
            boolean matchesKeyword = kw.isEmpty() || p.matches(kw);
            boolean matchesCategory = "Все категории".equals(cat)
                    || p.getCategory().equals(cat);
            if (matchesKeyword && matchesCategory) {
                result.add(p);
            }
        }
        return result;
    }

    public double calculateTotalWithDiscount() {
        double total = 0;
        for (Product p : repository.findAll()) {
            total += p.getPrice() - p.calculateDiscount();
        }
        return total;
    }

    public String generateAllReports() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ОТЧЁТ ПО ТОВАРАМ ===\n\n");
        for (Product p : repository.findAll()) {
            sb.append(p.generateReport()).append("\n\n");
        }
        return sb.toString();
    }
}