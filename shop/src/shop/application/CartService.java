package shop.application;

import shop.domain.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CartService {
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final long currentCustomerId;
    private long nextOrderId = 1;

    public CartService(ProductRepository productRepository,
                       CartRepository cartRepository,
                       OrderRepository orderRepository,
                       long currentCustomerId) {
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.currentCustomerId = currentCustomerId;
    }

    public Cart getCart() {
        return cartRepository.getCart();
    }

    public void addProduct(Product product, int quantity) {
        Cart cart = cartRepository.getCart();
        for (int i = 0; i < cart.getItems().size(); i++) {
            CartItem item = cart.getItems().get(i);
            if (item.getProductId() == product.getId()) {
                int newQty = item.getQuantity() + quantity;
                cart.getItems().set(i, new CartItem(product.getId(), newQty, product.getPrice()));
                cartRepository.saveCart(cart);
                return;
            }
        }
        cart.getItems().add(new CartItem(product.getId(), quantity, product.getPrice()));
        cartRepository.saveCart(cart);
    }

    public void removeProduct(int productId) {
        Cart cart = cartRepository.getCart();
        Iterator<CartItem> it = cart.getItems().iterator();
        while (it.hasNext()) {
            if (it.next().getProductId() == productId) {
                it.remove();
                break;
            }
        }
        cartRepository.saveCart(cart);
    }

    public void changeQuantity(int productId, int delta) {
        Cart cart = cartRepository.getCart();
        for (int i = 0; i < cart.getItems().size(); i++) {
            CartItem item = cart.getItems().get(i);
            if (item.getProductId() == productId) {
                int newQty = item.getQuantity() + delta;
                if (newQty <= 0) {
                    cart.getItems().remove(i);
                } else {
                    cart.getItems().set(i, new CartItem(productId, newQty, item.getPrice()));
                }
                break;
            }
        }
        cartRepository.saveCart(cart);
    }

    public void clear() {
        Cart cart = cartRepository.getCart();
        cart.getItems().clear();
        cartRepository.saveCart(cart);
    }

    public double getTotalWithDiscount() {
        Cart cart = cartRepository.getCart();
        double total = 0;
        for (CartItem item : cart.getItems()) {
            Product p = productRepository.findById((int) item.getProductId()).orElse(null);
            if (p != null) {
                double priceWithDiscount = p.getPrice() - p.calculateDiscount();
                total += priceWithDiscount * item.getQuantity();
            } else {
                total += item.getPrice() * item.getQuantity();
            }
        }
        return total;
    }

    public Order checkout() {
        Cart cart = cartRepository.getCart();
        if (cart.getItems().isEmpty()) {
            return null;
        }
        List<OrderItem> orderItems = new ArrayList<>();
        double total = 0;
        for (CartItem ci : cart.getItems()) {
            Product p = productRepository.findById((int) ci.getProductId()).orElse(null);
            double priceWithDiscount = p != null ? p.getPrice() - p.calculateDiscount() : ci.getPrice();
            orderItems.add(new OrderItem(ci.getProductId(), ci.getQuantity(), priceWithDiscount));
            total += priceWithDiscount * ci.getQuantity();
        }
        long orderId = nextOrderId++;
        Order order = new Order(orderId, currentCustomerId, LocalDateTime.now(),
                "Pending", total, orderItems);
        orderRepository.add(order);
        cart.getItems().clear();
        cartRepository.saveCart(cart);
        return order;
    }
}