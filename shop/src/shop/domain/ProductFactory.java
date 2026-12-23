package shop.domain;

public interface ProductFactory {
    String getCategoryName();
    String getExtraFieldLabel();
    String getDefaultExtraValue();
    Product create(int id, String name, double price, int quantity, String extraValue);
}