package shop.infrastructure;

import shop.domain.Cart;
import shop.domain.CartItem;
import shop.domain.CartRepository;

import java.util.ArrayList;

public class InMemoryCartRepository implements CartRepository {
    private Cart cart;

    public InMemoryCartRepository() {
        this.cart = new Cart(1, 1, new ArrayList<CartItem>());
    }

    @Override
    public Cart getCart() {
        return cart;
    }

    @Override
    public void saveCart(Cart cart) {
        this.cart = cart;
    }
}