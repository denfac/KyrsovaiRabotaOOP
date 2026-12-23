package shop;

import shop.domain.Clothing;
import shop.domain.Electronics;
import shop.domain.Product;

import java.time.LocalDate;
import java.util.*;

/**
 * Лабораторная работа 5 (часть 1): Работа с коллекциями List, Set, Map.
 * Все операции реализованы БЕЗ использования Stream API.
 */
public class CollectionsDemo {

    public static String runDemo(List<Product> sourceProducts) {
        StringBuilder out = new StringBuilder();

        // ================= 1. LIST (ArrayList) =================
        out.append("========== 1. LIST (ArrayList) ==========\n");
        List<Product> list = new ArrayList<>(sourceProducts);

        // Добавление элементов
        Product added = new Electronics(100, "Планшет", 25000, 4, "Xiaomi");
        list.add(added);
        out.append("Добавлен товар: ").append(added).append("\n");

        // Вывод всех объектов
        out.append("\n--- Все объекты в List ---\n");
        for (Product p : list) {
            out.append(p).append(" [").append(p.getCategory()).append("]\n");
        }

        // Поиск по критерию (интерфейс Searchable.matches)
        String keyword = "Мол";
        out.append("\n--- Поиск по ключевому слову '").append(keyword).append("' ---\n");
        List<Product> found = new ArrayList<>();
        for (Product p : list) {
            if (p.matches(keyword)) {
                found.add(p);
            }
        }
        if (found.isEmpty()) {
            out.append("Ничего не найдено.\n");
        } else {
            for (Product p : found) {
                out.append("Найдено: ").append(p).append("\n");
            }
        }

        // Сортировка по полю (Comparable: цена, затем ID)
        out.append("\n--- Сортировка по цене (возрастание) ---\n");
        Collections.sort(list); // использует Product.compareTo
        for (Product p : list) {
            out.append(String.format("Цена: %.2f | %s\n", p.getPrice(), p));
        }

        // Сортировка по другому полю через Comparator (например, по количеству)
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

        // Подсчёт статистики (средняя цена, суммарная скидка, общая стоимость)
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
        out.append(String.format("Суммарная скидка по всем: %.2f\n", sumDiscount));
        out.append(String.format("Общее количество единиц: %d\n", totalQuantity));

        // Удаление по условию (через Iterator, без Stream)
        out.append("\n--- Удаление по условию (цена < 5000) ---\n");
        Iterator<Product> it = list.iterator();
        while (it.hasNext()) {
            Product p = it.next();
            if (p.getPrice() < 5000) {
                out.append("Удалён: ").append(p).append("\n");
                it.remove();
            }
        }
        out.append("Осталось в List: ").append(list.size()).append("\n");

        // ================= 2. SET (LinkedHashSet) =================
        out.append("\n========== 2. SET (LinkedHashSet) ==========\n");
        Set<Product> set = new LinkedHashSet<>();
        // Добавляем все товары (дубликаты не добавятся благодаря equals/hashCode)
        set.addAll(sourceProducts);
        // Попробуем добавить дубликат (тот же id и name)
        Product duplicate = new Electronics(1, "Ноутбук", 80000, 5, "Lenovo");
        boolean addedDup = set.add(duplicate);
        out.append("Попытка добавить дубликат (ID=1, 'Ноутбук'): ").append(addedDup ? "добавлен" : "НЕ добавлен (уже есть)").append("\n");
        out.append("Размер Set: ").append(set.size()).append("\n");
        for (Product p : set) {
            out.append("Set -> ").append(p).append("\n");
        }

        // ================= 3. MAP (LinkedHashMap) =================
        out.append("\n========== 3. MAP ==========\n");

        // 3.1 Map<Integer, Product> — по ID
        Map<Integer, Product> byId = new LinkedHashMap<>();
        for (Product p : sourceProducts) {
            byId.put(p.getId(), p);
        }
        out.append("--- Map<Integer, Product> по ID ---\n");
        for (Map.Entry<Integer, Product> entry : byId.entrySet()) {
            out.append("Ключ ID=").append(entry.getKey()).append(" -> ").append(entry.getValue()).append("\n");
        }

        // 3.2 Map<String, List<Product>> — группировка по категории
        Map<String, List<Product>> byCategory = new LinkedHashMap<>();
        for (Product p : sourceProducts) {
            String cat = p.getCategory();
            if (!byCategory.containsKey(cat)) {
                byCategory.put(cat, new ArrayList<Product>());
            }
            byCategory.get(cat).add(p);
        }
        out.append("\n--- Map<String, List<Product>> группировка по категории ---\n");
        for (Map.Entry<String, List<Product>> entry : byCategory.entrySet()) {
            out.append("Категория: ").append(entry.getKey())
                    .append(" (товаров: ").append(entry.getValue().size()).append(")\n");
            for (Product p : entry.getValue()) {
                out.append("   - ").append(p).append("\n");
            }
        }

        // 3.3 Map<String, Double> — средняя цена по категории
        Map<String, Double> avgPriceByCategory = new LinkedHashMap<>();
        for (Map.Entry<String, List<Product>> entry : byCategory.entrySet()) {
            double sum = 0;
            for (Product p : entry.getValue()) {
                sum += p.getPrice();
            }
            double avg = entry.getValue().isEmpty() ? 0 : sum / entry.getValue().size();
            avgPriceByCategory.put(entry.getKey(), avg);
        }
        out.append("\n--- Map<String, Double> средняя цена по категории ---\n");
        for (Map.Entry<String, Double> entry : avgPriceByCategory.entrySet()) {
            out.append(String.format("%s -> средняя цена: %.2f\n", entry.getKey(), entry.getValue()));
        }

        return out.toString();
    }

    // Отдельный запуск для консоли
    public static void main(String[] args) {
        List<Product> products = new ArrayList<>();
        products.add(new Electronics(1, "Ноутбук", 80000, 5, "Lenovo"));
        products.add(new Clothing(2, "Куртка", 5000, 10, "L"));
        products.add(new FoodProduct(3, "Молоко", 120, 20, LocalDate.now().plusDays(2)));
        products.add(new FoodProduct(4, "Хлеб", 60, 30, LocalDate.now().plusDays(10)));
        products.add(new Electronics(5, "Наушники", 3000, 15, "Sony"));

        System.out.println(runDemo(products));
    }
}