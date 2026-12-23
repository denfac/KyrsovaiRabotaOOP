package shop.application;

import shop.domain.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DemoData {

    public static List<Customer> customers() {
        return List.of(
                new Customer(1, "Иван", "Иванов", "ivan@mail.ru", "+7900...", "Оренбург", LocalDate.now().minusMonths(6)),
                new Customer(2, "Мария", "Петрова", "maria@mail.ru", "+7901...", "Москва", LocalDate.now().minusMonths(3)),
                new Customer(3, "Алексей", "Сидоров", "alex@mail.ru", "+7902...", "СПб", LocalDate.now().minusMonths(1))
        );
    }

    public static List<Order> orders() {
        LocalDateTime now = LocalDateTime.now();
        return List.of(
                new Order(1, 1, now.minusDays(10), "Delivered", 80500,
                        List.of(new OrderItem(1, 1, 80000), new OrderItem(2, 1, 5000))),
                new Order(2, 1, now.minusDays(5), "Delivered", 120,
                        List.of(new OrderItem(3, 1, 120))),
                new Order(3, 2, now.minusDays(20), "Delivered", 5000,
                        List.of(new OrderItem(2, 1, 5000))),
                new Order(4, 3, now.minusDays(2), "Pending", 60,
                        List.of(new OrderItem(4, 1, 60)))
        );
    }

    public static List<Payment> payments() {
        LocalDateTime now = LocalDateTime.now();
        return List.of(
                new Payment(1, 1, now.minusDays(10), 80500, "Completed"),
                new Payment(2, 2, now.minusDays(5), 120, "Completed"),
                new Payment(3, 3, now.minusDays(20), 5000, "Completed"),
                new Payment(4, 4, now.minusDays(2), 60, "Pending")
        );
    }

    public static List<Review> reviews() {
        LocalDateTime now = LocalDateTime.now();
        return List.of(
                new Review(1, 1, 1, 5.0, "Отличный ноутбук", now.minusDays(8)),
                new Review(2, 2, 1, 4.5, "Хорошая куртка", now.minusDays(4)),
                new Review(3, 2, 2, 3.0, "Нормально", now.minusDays(15)),
                new Review(4, 3, 1, 5.0, "Свежее молоко", now.minusDays(3))
        );
    }

    public static List<Shipment> shipments() {
        LocalDateTime now = LocalDateTime.now();
        return List.of(
                new Shipment(1, 1, now.minusDays(9), "Delivered", "TRK1"),
                new Shipment(2, 2, now.minusDays(4), "Delivered", "TRK2"),
                new Shipment(3, 3, now.minusDays(18), "Delivered", "TRK3"),
                new Shipment(4, 1, now.minusDays(7), "Delivered", "TRK4")
        );
    }

    public static List<Cart> carts() {
        return List.of(
                new Cart(1, 1, List.of(new CartItem(4, 2, 60))),
                new Cart(2, 2, List.of(new CartItem(1, 1, 80000), new CartItem(3, 3, 120))),
                new Cart(3, 3, List.of(new CartItem(2, 1, 5000), new CartItem(4, 1, 60)))
        );
    }

    public static List<Product> sampleProducts() {
        List<Product> list = new ArrayList<>();
        list.add(new Electronics(1, "Ноутбук", 80000, 5, "Lenovo"));
        list.add(new Clothing(2, "Куртка", 5000, 10, "L"));
        list.add(new FoodProduct(3, "Молоко", 120, 20, LocalDate.now().plusDays(2)));
        list.add(new FoodProduct(4, "Хлеб", 60, 30, LocalDate.now().plusDays(10)));
        return list;
    }
}