package shop.domain;

import java.util.List;

public class Cart {
    private long cartId;
    private long customerId;
    private List<CartItem> items;

    public Cart(long cartId, long customerId, List<CartItem> items) {
        this.cartId = cartId;
        this.customerId = customerId;
        this.items = items;
    }

    public long getCartId() { return cartId; }
    public long getCustomerId() { return customerId; }
    public List<CartItem> getItems() { return items; }

    @Override
    public String toString() {
        return "Cart{" + cartId + ", customer=" + customerId + ", items=" + items.size() + "}";
    }
}