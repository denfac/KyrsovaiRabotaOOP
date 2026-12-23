package shop.application;

import shop.domain.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class StreamDemo {

    public static String runDemoWithSampleData(List<Product> products) {
        return runDemo(products,
                DemoData.customers(),
                DemoData.orders(),
                DemoData.payments(),
                DemoData.reviews(),
                DemoData.shipments(),
                DemoData.carts());
    }

    public static String runDemo(List<Product> products,
                                 List<Customer> customers,
                                 List<Order> orders,
                                 List<Payment> payments,
                                 List<Review> reviews,
                                 List<Shipment> shipments,
                                 List<Cart> carts) {

        StringBuilder out = new StringBuilder();
        LocalDateTime now = LocalDateTime.now();

        // 1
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
                        out.append("  ").append(c != null ? c.getFullName() : "ID=" + e.getKey())
                                .append(" — заказов: ").append(e.getValue()).append("\n");
                    });
        } else out.append("  Нет данных.\n");

        // 2
        out.append("\n=== Задание 2: Средняя цена (3 мес.) и рейтинг ===\n");
        Map<Long, Double> avgPriceByProduct = orders.stream()
                .filter(o -> o.getOrderDate().isAfter(now.minusMonths(3)))
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(OrderItem::getProductId,
                        Collectors.averagingDouble(OrderItem::getPrice)));
        Map<Long, Double> avgRatingByProduct = reviews.stream()
                .filter(r -> r.getReviewDate().isAfter(now.minusMonths(3)))
                .collect(Collectors.groupingBy(Review::getProductId,
                        Collectors.averagingDouble(Review::getRating)));
        for (Product p : products) {
            Double avgPrice = avgPriceByProduct.get((long) p.getId());
            Double avgRating = avgRatingByProduct.get((long) p.getId());
            out.append(String.format("  %s: цена=%s, рейтинг=%s%n", p.getName(),
                    avgPrice != null ? String.format("%.2f", avgPrice) : "нет",
                    avgRating != null ? String.format("%.2f", avgRating) : "нет"));
        }

        // 3
        out.append("\n=== Задание 3: Заказы с наибольшим количеством товаров ===\n");
        Map<Long, Integer> itemsPerOrder = orders.stream()
                .collect(Collectors.toMap(Order::getOrderId,
                        o -> o.getItems().stream().mapToInt(OrderItem::getQuantity).sum()));
        if (!itemsPerOrder.isEmpty()) {
            int maxItems = Collections.max(itemsPerOrder.values());
            itemsPerOrder.entrySet().stream()
                    .filter(e -> e.getValue() == maxItems)
                    .forEach(e -> out.append("  Заказ #").append(e.getKey())
                            .append(" — товаров: ").append(e.getValue()).append("\n"));
        }

        // 4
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
            out.append(String.format("  %s: заказов=%d, сумма=%.2f%n",
                    c != null ? c.getFullName() : "ID=" + cid, list.size(), sum));
        });

        // 5
        out.append("\n=== Задание 5: Продукты с наибольшим числом отзывов >=4 ===\n");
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
                                .append(" — отзывов: ").append(e.getValue()).append("\n");
                    });
        }

        // 6
        out.append("\n=== Задание 6: Отзывы и средняя оценка по заказанным товарам ===\n");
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
            out.append(String.format("  %s: отзывов=%d, средняя=%.2f%n",
                    p != null ? p.getName() : "productId=" + pid, list.size(), avg));
        }

        // 7
        out.append("\n=== Задание 7: Заказы с отправками в разные дни ===\n");
        Map<Long, Long> distinctShipmentDaysByOrder = shipments.stream()
                .filter(s -> "Delivered".equalsIgnoreCase(s.getStatus()))
                .collect(Collectors.groupingBy(Shipment::getOrderId,
                        Collectors.mapping(s -> s.getShipmentDate().toLocalDate(), Collectors.toSet())))
                .entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> (long) e.getValue().size()));
        if (!distinctShipmentDaysByOrder.isEmpty()) {
            long maxDays = Collections.max(distinctShipmentDaysByOrder.values());
            distinctShipmentDaysByOrder.entrySet().stream()
                    .filter(e -> e.getValue() == maxDays)
                    .forEach(e -> out.append("  Заказ #").append(e.getKey())
                            .append(" — дней: ").append(e.getValue()).append("\n"));
        }

        // 8
        out.append("\n=== Задание 8: Среднее время ожидания (заказ -> отправка) ===\n");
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
                        })));
        avgWaitByCustomer.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .forEach(e -> {
                    Customer c = findCustomer(customers, e.getKey());
                    out.append(String.format("  %s: %.2f дн.%n",
                            c != null ? c.getFullName() : "ID=" + e.getKey(), e.getValue()));
                });

        // 9
        out.append("\n=== Задание 9: В корзине, но не куплено ===\n");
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
                                .append(" — раз: ").append(e.getValue()).append("\n");
                    });
        }

        // 10
        out.append("\n=== Задание 10: Брошенные корзины за месяц ===\n");
        Map<Long, Long> abandonedByCustomer = carts.stream()
                .flatMap(c -> c.getItems().stream()
                        .map(ci -> new AbstractMap.SimpleEntry<>(c.getCustomerId(), ci)))
                .filter(e -> !boughtProductIds.contains(e.getValue().getProductId()))
                .collect(Collectors.groupingBy(Map.Entry::getKey, Collectors.counting()));
        if (!abandonedByCustomer.isEmpty()) {
            long maxAb = Collections.max(abandonedByCustomer.values());
            abandonedByCustomer.entrySet().stream()
                    .filter(e -> e.getValue() == maxAb)
                    .forEach(e -> {
                        Customer c = findCustomer(customers, e.getKey());
                        out.append("  ").append(c != null ? c.getFullName() : "ID=" + e.getKey())
                                .append(" — позиций: ").append(e.getValue()).append("\n");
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
}