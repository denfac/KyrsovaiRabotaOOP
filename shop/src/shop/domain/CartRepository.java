package shop.domain;

public interface CartRepository {
    Cart getCart();
    void saveCart(Cart cart);
}