package shop.presentation;

import shop.application.*;
import shop.domain.*;
import shop.infrastructure.*;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("=== Демонстрация методов Object ===");
            Product p1 = new Electronics(1, "Телевизор", 30000, 3, "Samsung");
            Product p2 = new Electronics(1, "Телевизор", 30000, 3, "Samsung");
            Product p3 = new Clothing(2, "Джинсы", 4000, 5, "M");

            System.out.println("toString(): " + p1);
            System.out.println("equals(): " + p1.equals(p2));
            System.out.println("equals(): " + p1.equals(p3));
            System.out.println("hashCode p1: " + p1.hashCode());
            System.out.println("hashCode p2: " + p2.hashCode());
            Product clone = (Product) p1.clone();
            System.out.println("clone(): " + clone);
        } catch (CloneNotSupportedException ex) {
            ex.printStackTrace();
        }

        ProductRepository productRepository = new InMemoryProductRepository();
        CartRepository cartRepository = new InMemoryCartRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();

        ProductFactoryRegistry registry = new ProductFactoryRegistry();
        registry.register(new ElectronicsFactory());
        registry.register(new ClothingFactory());
        registry.register(new FoodProductFactory());

        ProductService productService = new ProductService(productRepository);
        CartService cartService = new CartService(productRepository, cartRepository, orderRepository, 1);

        productService.addProduct(registry.create("Электроника", productService.nextId(), "Ноутбук", 80000, 5, "Lenovo"));
        productService.addProduct(registry.create("Одежда", productService.nextId(), "Куртка", 5000, 10, "L"));
        productService.addProduct(registry.create("Продукты питания", productService.nextId(), "Молоко", 120, 20, "2"));
        productService.addProduct(registry.create("Продукты питания", productService.nextId(), "Хлеб", 60, 30, "10"));

        SwingUtilities.invokeLater(() ->
                new ShopApp(productService, cartService, registry).setVisible(true));
    }
}