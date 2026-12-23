package shop.presentation;

import shop.application.*;
import shop.domain.*;
import shop.infrastructure.InMemoryProductRepository;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // 1. Демонстрация методов Object (как в Лабе 4)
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

        // 2. Composition root: собираем зависимости
        ProductRepository repository = new InMemoryProductRepository();

        ProductFactoryRegistry registry = new ProductFactoryRegistry();
        registry.register(new ElectronicsFactory());
        registry.register(new ClothingFactory());
        registry.register(new FoodProductFactory());

        ProductService service = new ProductService(repository);

        // 3. Начальные данные (через фабрики — без new конкретных товаров)
        service.addProduct(registry.create("Электроника", service.nextId(), "Ноутбук", 80000, 5, "Lenovo"));
        service.addProduct(registry.create("Одежда", service.nextId(), "Куртка", 5000, 10, "L"));
        service.addProduct(registry.create("Продукты питания", service.nextId(), "Молоко", 120, 20, "2"));
        service.addProduct(registry.create("Продукты питания", service.nextId(), "Хлеб", 60, 30, "10"));

        // 4. Запуск оконного приложения
        SwingUtilities.invokeLater(() -> new ShopApp(service, registry).setVisible(true));
    }
}