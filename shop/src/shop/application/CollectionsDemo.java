package shop.application;

import shop.domain.*;

import java.time.LocalDate;
import java.util.*;

public class CollectionsDemo {

    public static String runDemo(List<Product> sourceProducts) {
        StringBuilder out = new StringBuilder();

        out.append("========== 1. LIST (ArrayList) ==========\n");
        List<Product> list = new ArrayList<>(sourceProducts);

        Product added = new Electronics(100, "Планшет", 25000, 4, "Xiaomi");
        list.add(added);
        out.append("Добавлен товар: ").append(added).append("\n");

        out.append("\n--- Все объекты в List ---\n");
        for (Product p : list) {
            out.append(p).append(" [").append(p.getCategory()).append("]\n");
        }

        String keyword = "Мол";
        out.append("\n--- Поиск по ключевому слову '").append(keyword).append("' ---\n");
        for (Product p : list) {
            if (p.matches(keyword)) {
                out.append("Найдено: ").append(p).append("\n");
            }
        }

        out.append("\n--- Сортировка по цене (возрастание) ---\n");
        Collections.sort(list);
        for (Product p : list) {
            out.append(String.format("Цена: %.2f | %s\n", p.getPrice(), p));
        }

        out.append("\n--- Сортировка по количеству (убывание) ---\n");
        list.sort(new Comparator<Product>() {
            @Override
            public int compare(Product o1, Product o2) {
                return Integer.compare(o2.getQuantity(), o1.getQuantity());
            }
        });
        for (Product p : list) {
            out.append("Кол-во: ").append(p.getQuantity()).append(" | ").append(p).append("\n");
        }

        double sumPrice = 0;
        double sumDiscount = 0;
        int totalQuantity = 0;
        for (Product p : list) {
            sumPrice += p.getPrice();
            sumDiscount += p.calculateDiscount();
            totalQuantity += p.getQuantity();
        }
        double avgPrice = list.isEmpty() ? 0 : sumPrice / list.size();
        out.append("\n--- Статистика по List ---\n");
        out.append(String.format("Количество позиций: %d\n", list.size()));
        out.append(String.format("Средняя цена: %.2f\n", avgPrice));
        out.append(String.format("Суммарная скидка: %.2f\n", sumDiscount));
        out.append(String.format("Общее количество единиц: %d\n", totalQuantity));

        out.append("\n--- Удаление по условию (цена < 5000) ---\n");
        Iterator<Product> it = list.iterator();
        while (it.hasNext()) {
            Product p = it.next();
            if (p.getPrice() < 5000) {
                out.append("Удалён: ").append(p).append("\n");
                it.remove();
            }
        }

        out.append("\n========== 2. SET (LinkedHashSet) ==========\n");
        Set<Product> set = new LinkedHashSet<>(sourceProducts);
        Product duplicate = new Electronics(1, "Ноутбук", 80000, 5, "Lenovo");
        boolean addedDup = set.add(duplicate);
        out.append("Дубликат добавлен? ").append(addedDup ? "да" : "нет").append("\n");
        for (Product p : set) {
            out.append("Set -> ").append(p).append("\n");
        }

        out.append("\n========== 3. MAP ==========\n");
        Map<Integer, Product> byId = new LinkedHashMap<>();
        for (Product p : sourceProducts) byId.put(p.getId(), p);
        for (Map.Entry<Integer, Product> e : byId.entrySet()) {
            out.append("ID=").append(e.getKey()).append(" -> ").append(e.getValue()).append("\n");
        }

        Map<String, List<Product>> byCategory = new LinkedHashMap<>();
        for (Product p : sourceProducts) {
            byCategory.computeIfAbsent(p.getCategory(), k -> new ArrayList<>()).add(p);
        }
        out.append("\n--- Группировка по категории ---\n");
        for (Map.Entry<String, List<Product>> e : byCategory.entrySet()) {
            out.append(e.getKey()).append(": ").append(e.getValue().size()).append("\n");
        }

        Map<String, Double> avgByCategory = new LinkedHashMap<>();
        for (Map.Entry<String, List<Product>> e : byCategory.entrySet()) {
            double sum = 0;
            for (Product p : e.getValue()) sum += p.getPrice();
            avgByCategory.put(e.getKey(), e.getValue().isEmpty() ? 0 : sum / e.getValue().size());
        }
        out.append("\n--- Средняя цена по категории ---\n");
        for (Map.Entry<String, Double> e : avgByCategory.entrySet()) {
            out.append(String.format("%s -> %.2f\n", e.getKey(), e.getValue()));
        }

        return out.toString();
    }
}