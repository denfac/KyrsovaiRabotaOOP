package shop;

import shop.domain.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class StreamDemo {

    public static String runDemo(List<Product> products,
                                 List<Customer> customers,
                                 List<Order> orders,
                                 List<Payment> payments,
                                 List<Review> reviews,
                                 List<Shipment> shipments,
                                 List<Cart> carts) {

        StringBuilder out = new StringBuilder();
        LocalDateTime now = LocalDateTime.now();

        // ---------- Задание 1 ----------
        out.append("=== Задание 1: Заказы покупателей за последний месяц ===\n");
        Map<Long, Long> ordersLastMonthByCustomer = orders.stream()
                .filter(o -> o.getOrderDate().isAfter(now.minusMonths(1)))
                .collect(Collectors.groupingBy(Order::getCustomerId, Collectors.counting()));

        if (!ordersLastMonthByCustomer.isEmpty()) {
            long maxOrders = Collections.max(ordersLastMonthByCustomer.values());
            ordersLastMonthByCustomer.entrySet().stream()
                    .filter(e -> e.getValue() == maxOrders)
                    .forEach(e -> {
                        Customer c = findCustomer(customers, e.getKey());
                        out.append("  Покупатель: ")
                                .append(c != null ? c.getFullName() : "ID=" + e.getKey())
                                .append(" — заказов за месяц: ").append(e.getValue()).append("\n");
                    });
        } else {
            out.append("  Нет заказов за последний месяц.\n");
        }

        // ---------- Задание 2 ----------
        out.append("\n=== Задание 2: Средняя цена продукта и рейтинг за 3 месяца ===\n");
        Map<Long, Double> avgPriceByProduct = orders.stream()
                .filter(o -> o.getOrderDate().isAfter(now.minusMonths(3)))
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(
                        OrderItem::getProductId,
                        Collectors.averagingDouble(OrderItem::getPrice)
                ));

        Map<Long, Double> avgRatingByProduct = reviews.stream()
                .filter(r -> r.getReviewDate().isAfter(now.minusMonths(3)))
                .collect(Collectors.groupingBy(
                        Review::getProductId,
                        Collectors.averagingDouble(Review::getRating)
                ));

        for (Product p : products) {
            Double avgPrice = avgPriceByProduct.get((long) p.getId());
            Double avgRating = avgRatingByProduct.get((long) p.getId());
            out.append(String.format("  %s: средняя цена в заказах (3 мес.) = %s, средний рейтинг = %s%n",
                    p.getName(),
                    avgPrice != null ? String.format("%.2f", avgPrice) : "нет данных",
                    avgRating != null ? String.format("%.2f", avgRating) : "нет данных"));
        }

        // ---------- Задание 3 ----------
        out.append("\n=== Задание 3: Заказы с наибольшим количеством товаров ===\n");
        Map<Long, Integer> itemsPerOrder = orders.stream()
                .collect(Collectors.toMap(
                        Order::getOrderId,
                        o -> o.getItems().stream().mapToInt(OrderItem::getQuantity).sum()
                ));
        if (!itemsPerOrder.isEmpty()) {
            int maxItems = Collections.max(itemsPerOrder.values());
            itemsPerOrder.entrySet().stream()
                    .filter(e -> e.getValue() == maxItems)
                    .forEach(e -> out.append("  Заказ #").append(e.getKey())
                            .append(" — товаров: ").append(e.getValue()).append("\n"));
        }

        // ---------- Задание 4 ----------
        out.append("\n=== Задание 4: Оплаченные заказы и сумма по покупателям ===\n");
        Set<Long> completedOrderIds = payments.stream()
                .filter(p -> "Completed".equalsIgnoreCase(p.getStatus()))
                .map(Payment::getOrderId)
                .collect(Collectors.toSet());

        Map<Long, List<Order>> paidOrdersByCustomer = orders.stream()
                .filter(o -> completedOrderIds.contains(o.getOrderId()))
                .collect(Collectors.groupingBy(Order::getCustomerId));

        paidOrdersByCustomer.forEach((cid, list) -> {
            double sum = list.stream().mapToDouble(Order::getTotalAmount).sum();
            Customer c = findCustomer(customers, cid);
            out.append(String.format("  %s: оплаченных заказов = %d, сумма = %.2f%n",
                    c != null ? c.getFullName() : "ID=" + cid,
                    list.size(), sum));
        });

        // ---------- Задание 5 ----------
        out.append("\n=== Задание 5: Продукты с наибольшим количеством положительных отзывов (>=4) ===\n");
        Map<Long, Long> positiveByProduct = reviews.stream()
                .filter(r -> r.getRating() >= 4.0)
                .collect(Collectors.groupingBy(Review::getProductId, Collectors.counting()));
        if (!positiveByProduct.isEmpty()) {
            long maxPositive = Collections.max(positiveByProduct.values());
            positiveByProduct.entrySet().stream()
                    .filter(e -> e.getValue() == maxPositive)
                    .forEach(e -> {
                        Product p = findProduct(products, e.getKey());
                        out.append("  ").append(p != null ? p.getName() : "productId=" + e.getKey())
                                .append(" — положительных отзывов: ").append(e.getValue()).append("\n");
                    });
        }

        // ---------- Задание 6 ----------
        out.append("\n=== Задание 6: Количество отзывов и средняя оценка по заказанным товарам ===\n");
        Set<Long> orderedProductIds = orders.stream()
                .flatMap(o -> o.getItems().stream())
                .map(OrderItem::getProductId)
                .collect(Collectors.toSet());

        Map<Long, List<Review>> reviewsByProduct = reviews.stream()
                .filter(r -> orderedProductIds.contains(r.getProductId()))
                .collect(Collectors.groupingBy(Review::getProductId));

        for (Long pid : orderedProductIds) {
            List<Review> list = reviewsByProduct.getOrDefault(pid, Collections.emptyList());
            double avg = list.stream().mapToDouble(Review::getRating).average().orElse(0.0);
            Product p = findProduct(products, pid);
            out.append(String.format("  %s: отзывов = %d, средняя оценка = %.2f%n",
                    p != null ? p.getName() : "productId=" + pid, list.size(), avg));
        }

        // ---------- Задание 7 ----------
        out.append("\n=== Задание 7: Заказы с отправками в разные дни (доставлено) ===\n");
        Map<Long, Long> distinctShipmentDaysByOrder = shipments.stream()
                .filter(s -> "Delivered".equalsIgnoreCase(s.getStatus()))
                .collect(Collectors.groupingBy(
                        Shipment::getOrderId,
                        Collectors.mapping(s -> s.getShipmentDate().toLocalDate(), Collectors.toSet())
                ))
                .entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> (long) e.getValue().size()));

        if (!distinctShipmentDaysByOrder.isEmpty()) {
            long maxDays = Collections.max(distinctShipmentDaysByOrder.values());
            distinctShipmentDaysByOrder.entrySet().stream()
                    .filter(e -> e.getValue() == maxDays)
                    .forEach(e -> out.append("  Заказ #").append(e.getKey())
                            .append(" — дней отправки: ").append(e.getValue()).append("\n"));
        }

        // ---------- Задание 8 ----------
        out.append("\n=== Задание 8: Среднее время ожидания (заказ → отправка) по покупателям ===\n");
        Map<Long, Order> orderById = orders.stream()
                .collect(Collectors.toMap(Order::getOrderId, o -> o));

        Map<Long, Double> avgWaitByCustomer = shipments.stream()
                .filter(s -> orderById.containsKey(s.getOrderId()))
                .collect(Collectors.groupingBy(
                        s -> orderById.get(s.getOrderId()).getCustomerId(),
                        Collectors.averagingDouble(s -> {
                            Order o = orderById.get(s.getOrderId());
                            return ChronoUnit.DAYS.between(
                                    o.getOrderDate().toLocalDate(),
                                    s.getShipmentDate().toLocalDate());
                        })
                ));

        avgWaitByCustomer.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .forEach(e -> {
                    Customer c = findCustomer(customers, e.getKey());
                    out.append(String.format("  %s: среднее ожидание = %.2f дн.%n",
                            c != null ? c.getFullName() : "ID=" + e.getKey(), e.getValue()));
                });

        // ---------- Задание 9 ----------
        out.append("\n=== Задание 9: Товары, добавленные в корзину, но не купленные ===\n");
        Set<Long> boughtProductIds = orders.stream()
                .filter(o -> completedOrderIds.contains(o.getOrderId()))
                .flatMap(o -> o.getItems().stream())
                .map(OrderItem::getProductId)
                .collect(Collectors.toSet());

        Map<Long, Long> abandonedByProduct = carts.stream()
                .flatMap(c -> c.getItems().stream())
                .filter(ci -> !boughtProductIds.contains(ci.getProductId()))
                .collect(Collectors.groupingBy(CartItem::getProductId, Collectors.counting()));

        if (!abandonedByProduct.isEmpty()) {
            long maxAbandoned = Collections.max(abandonedByProduct.values());
            abandonedByProduct.entrySet().stream()
                    .filter(e -> e.getValue() == maxAbandoned)
                    .forEach(e -> {
                        Product p = findProduct(products, e.getKey());
                        out.append("  ").append(p != null ? p.getName() : "productId=" + e.getKey())
                                .append(" — раз добавлен и не куплен: ").append(e.getValue()).append("\n");
                    });
        }

        // ---------- Задание 10 ----------
        out.append("\n=== Задание 10: Брошенные корзины покупателей за последний месяц ===\n");
        LocalDateTime monthAgo = now.minusMonths(1);
        Map<Long, Long> abandonedByCustomerLastMonth = carts.stream()
                .flatMap(c -> c.getItems().stream().map(ci -> new AbstractMap.SimpleEntry<>(c.getCustomerId(), ci)))
                .filter(e -> !boughtProductIds.contains(e.getValue().getProductId()))
                .collect(Collectors.groupingBy(Map.Entry::getKey, Collectors.counting()));

        if (!abandonedByCustomerLastMonth.isEmpty()) {
            long maxAb = Collections.max(abandonedByCustomerLastMonth.values());
            abandonedByCustomerLastMonth.entrySet().stream()
                    .filter(e -> e.getValue() == maxAb)
                    .forEach(e -> {
                        Customer c = findCustomer(customers, e.getKey());
                        out.append("  ").append(c != null ? c.getFullName() : "ID=" + e.getKey())
                                .append(" — брошенных позиций: ").append(e.getValue()).append("\n");
                    });
        }

        return out.toString();
    }

    private static Customer findCustomer(List<Customer> list, long id) {
        return list.stream().filter(c -> c.getCustomerId() == id).findFirst().orElse(null);
    }

    private static Product findProduct(List<Product> list, long id) {
        return list.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
    }

    // Готовит тестовые данные и запускает демонстрацию, возвращая текст
    public static String runDemoWithSampleData() {
        LocalDateTime now = LocalDateTime.now();

        List<Product> products = List.of(
                new Electronics(1, "Ноутбук", 80000, 5, "Lenovo"),
                new Clothing(2, "Куртка", 5000, 10, "L"),
                new FoodProduct(3, "Молоко", 120, 20, LocalDate.now().plusDays(2)),
                new FoodProduct(4, "Хлеб", 60, 30, LocalDate.now().plusDays(10))
        );

        List<Customer> customers = List.of(
                new Customer(1, "Иван", "Иванов", "ivan@mail.ru", "+7900...", "Оренбург", LocalDate.now().minusMonths(6)),
                new Customer(2, "Мария", "Петрова", "maria@mail.ru", "+7901...", "Москва", LocalDate.now().minusMonths(3)),
                new Customer(3, "Алексей", "Сидоров", "alex@mail.ru", "+7902...", "СПб", LocalDate.now().minusMonths(1))
        );

        List<Order> orders = List.of(
                new Order(1, 1, now.minusDays(10), "Delivered", 80500,
                        List.of(new OrderItem(1, 1, 80000), new OrderItem(2, 1, 5000))),
                new Order(2, 1, now.minusDays(5), "Delivered", 120,
                        List.of(new OrderItem(3, 1, 120))),
                new Order(3, 2, now.minusDays(20), "Delivered", 5000,
                        List.of(new OrderItem(2, 1, 5000))),
                new Order(4, 3, now.minusDays(2), "Pending", 60,
                        List.of(new OrderItem(4, 1, 60)))
        );

        List<Payment> payments = List.of(
                new Payment(1, 1, now.minusDays(10), 80500, "Completed"),
                new Payment(2, 2, now.minusDays(5), 120, "Completed"),
                new Payment(3, 3, now.minusDays(20), 5000, "Completed"),
                new Payment(4, 4, now.minusDays(2), 60, "Pending")
        );

        List<Review> reviews = List.of(
                new Review(1, 1, 1, 5.0, "Отличный ноутбук", now.minusDays(8)),
                new Review(2, 2, 1, 4.5, "Хорошая куртка", now.minusDays(4)),
                new Review(3, 2, 2, 3.0, "Нормально", now.minusDays(15)),
                new Review(4, 3, 1, 5.0, "Свежее молоко", now.minusDays(3))
        );

        List<Shipment> shipments = List.of(
                new Shipment(1, 1, now.minusDays(9), "Delivered", "TRK1"),
                new Shipment(2, 2, now.minusDays(4), "Delivered", "TRK2"),
                new Shipment(3, 3, now.minusDays(18), "Delivered", "TRK3"),
                new Shipment(4, 1, now.minusDays(7), "Delivered", "TRK4")
        );

        List<Cart> carts = List.of(
                new Cart(1, 1, List.of(new CartItem(4, 2, 60))),
                new Cart(2, 2, List.of(new CartItem(1, 1, 80000), new CartItem(3, 3, 120))),
                new Cart(3, 3, List.of(new CartItem(2, 1, 5000), new CartItem(4, 1, 60)))
        );

        return runDemo(products, customers, orders, payments, reviews, shipments, carts);
    }

    // Консольный запуск (для проверки)
    public static void main(String[] args) {
        System.out.println(runDemoWithSampleData());
    }
}