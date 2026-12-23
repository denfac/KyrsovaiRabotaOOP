package shop;

import shop.application.CollectionsDemo;
import shop.domain.Clothing;
import shop.domain.Electronics;
import shop.domain.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ShopApp extends JFrame {

    private List<Product> products = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private JTextArea reportArea;

    public ShopApp() {
        setTitle("Виртуальный магазин — Лаба 4");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initProducts();

        // Таблица
        String[] columns = {"ID", "Название", "Цена", "Кол-во", "Категория (тип)", "Инфо"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);

        // Верхняя панель: поиск + фильтр по категории + кнопка добавления
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.add(new JLabel("Поиск по названию:"), BorderLayout.WEST);
        searchField = new JTextField();
        searchPanel.add(searchField, BorderLayout.CENTER);
        JButton searchBtn = new JButton("Найти");
        searchBtn.addActionListener(e -> applyFilters());
        searchPanel.add(searchBtn, BorderLayout.EAST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        filterPanel.add(new JLabel("Категория:"));
        categoryFilter = new JComboBox<>(new String[]{
                "Все категории",
                "Электроника",
                "Одежда",
                "Продукты питания"
        });
        categoryFilter.addActionListener(e -> applyFilters());
        filterPanel.add(categoryFilter);

        JButton addBtn = new JButton("+ Добавить товар");
        addBtn.addActionListener(e -> openAddProductDialog());
        filterPanel.add(addBtn);



        topPanel.add(searchPanel, BorderLayout.CENTER);
        topPanel.add(filterPanel, BorderLayout.EAST);

        // Центр: таблица
        JScrollPane scrollPane = new JScrollPane(table);

        // Нижняя панель: кнопки и отчёт
        reportArea = new JTextArea(8, 30);
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane reportScroll = new JScrollPane(reportArea);

        JPanel bottomButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton reportBtn = new JButton("Сформировать отчёт");
        reportBtn.addActionListener(e -> generateAllReports());
        JButton totalBtn = new JButton("Общая сумма со скидками");
        totalBtn.addActionListener(e -> showTotalWithDiscount());
        JButton resetBtn = new JButton("Сбросить фильтр");
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            categoryFilter.setSelectedIndex(0);
            applyFilters();
        });
        bottomButtons.add(reportBtn);
        bottomButtons.add(totalBtn);
        bottomButtons.add(resetBtn);

        JButton collectionsBtn = new JButton("Коллекции (Лаба 5)");
        collectionsBtn.addActionListener(e -> {
            String result = CollectionsDemo.runDemo(products);
            reportArea.setText(result);
            System.out.println(result); // дублируем в консоль
        });
        bottomButtons.add(collectionsBtn);


        JButton streamBtn = new JButton("Stream API (Лаба 5 ч.2)");
        streamBtn.addActionListener(e -> {
            // Используем тестовые данные из StreamDemo.main через отдельный метод или напрямую:
            String result = StreamDemo.runDemoWithSampleData();
            reportArea.setText(result);
            System.out.println(result);
        });
        bottomButtons.add(streamBtn);


        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(bottomButtons, BorderLayout.NORTH);
        bottomPanel.add(reportScroll, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        applyFilters(); // первичное заполнение таблицы
    }

    private void initProducts() {
        products.add(new Electronics(1, "Ноутбук", 80000, 5, "Lenovo"));
        products.add(new Clothing(2, "Куртка", 5000, 10, "L"));
        products.add(new FoodProduct(3, "Молоко", 120, 20, LocalDate.now().plusDays(2)));
        products.add(new FoodProduct(4, "Хлеб", 60, 30, LocalDate.now().plusDays(10)));
    }

    // Фильтрация одновременно по ключевому слову (интерфейс Searchable) и категории
    private void applyFilters() {
        String keyword = searchField.getText().trim();
        String category = (String) categoryFilter.getSelectedItem();

        List<Product> filtered = new ArrayList<>();
        for (Product p : products) {
            boolean matchesKeyword = keyword.isEmpty() || p.matches(keyword);
            boolean matchesCategory = matchesCategory(p, category);
            if (matchesKeyword && matchesCategory) {
                filtered.add(p);
            }
        }
        fillTable(filtered);
    }

    private boolean matchesCategory(Product p, String category) {
        if ("Все категории".equals(category)) return true;
        if ("Электроника".equals(category)) return p instanceof Electronics;
        if ("Одежда".equals(category)) return p instanceof Clothing;
        if ("Продукты питания".equals(category)) return p instanceof FoodProduct;
        return true;
    }

    private void fillTable(List<Product> list) {
        tableModel.setRowCount(0);
        for (Product p : list) {
            tableModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getPrice(), p.getQuantity(),
                    p.getClass().getSimpleName(), p.toString()
            });
        }
    }

    // Диалог добавления нового товара с выбором категории
    private void openAddProductDialog() {
        JDialog dialog = new JDialog(this, "Добавить товар", true);
        dialog.setSize(420, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(7, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JComboBox<String> categoryBox = new JComboBox<>(new String[]{
                "Электроника", "Одежда", "Продукты питания"
        });

        JTextField idField = new JTextField(String.valueOf(nextId()));
        idField.setEditable(false);
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField quantityField = new JTextField();

        JLabel extraLabel = new JLabel("Бренд:");
        JTextField extraField = new JTextField();

        categoryBox.addActionListener(e -> {
            String cat = (String) categoryBox.getSelectedItem();
            if ("Электроника".equals(cat)) {
                extraLabel.setText("Бренд:");
                extraField.setText("");
            } else if ("Одежда".equals(cat)) {
                extraLabel.setText("Размер:");
                extraField.setText("");
            } else {
                extraLabel.setText("Срок годности (дней):");
                extraField.setText("7");
            }
        });

        form.add(new JLabel("Категория:"));
        form.add(categoryBox);
        form.add(new JLabel("ID:"));
        form.add(idField);
        form.add(new JLabel("Название:"));
        form.add(nameField);
        form.add(new JLabel("Цена:"));
        form.add(priceField);
        form.add(new JLabel("Количество:"));
        form.add(quantityField);
        form.add(extraLabel);
        form.add(extraField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okBtn = new JButton("Добавить");
        JButton cancelBtn = new JButton("Отмена");

        cancelBtn.addActionListener(e -> dialog.dispose());

        okBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Введите название товара!");
                    return;
                }
                double price = Double.parseDouble(priceField.getText().trim());
                int quantity = Integer.parseInt(quantityField.getText().trim());
                if (price < 0 || quantity < 0) {
                    JOptionPane.showMessageDialog(dialog, "Цена и количество не могут быть отрицательными!");
                    return;
                }

                String category = (String) categoryBox.getSelectedItem();
                String extra = extraField.getText().trim();
                Product newProduct;

                if ("Электроника".equals(category)) {
                    if (extra.isEmpty()) extra = "Не указан";
                    newProduct = new Electronics(id, name, price, quantity, extra);
                } else if ("Одежда".equals(category)) {
                    if (extra.isEmpty()) extra = "Не указан";
                    newProduct = new Clothing(id, name, price, quantity, extra);
                } else {
                    int days;
                    try {
                        days = Integer.parseInt(extra);
                    } catch (NumberFormatException ex) {
                        days = 7;
                    }
                    newProduct = new FoodProduct(id, name, price, quantity, LocalDate.now().plusDays(days));
                }

                products.add(newProduct);
                applyFilters();

                reportArea.setText("Добавлен товар: " + newProduct.getInfo()
                        + "\nКатегория: " + category);
                dialog.dispose();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Проверьте числа: ID (целое), Цена (число), Количество (целое).",
                        "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
            }
        });

        buttons.add(okBtn);
        buttons.add(cancelBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private int nextId() {
        int max = 0;
        for (Product p : products) {
            if (p.getId() > max) max = p.getId();
        }
        return max + 1;
    }

    private void generateAllReports() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ОТЧЁТ ПО ТОВАРАМ ===\n\n");
        for (Product p : products) {
            sb.append(p.generateReport()).append("\n\n");
        }
        reportArea.setText(sb.toString());
    }

    private void showTotalWithDiscount() {
        double total = 0;
        for (Product p : products) {
            total += p.getPrice() - p.calculateDiscount();
        }
        reportArea.setText(String.format("Общая сумма со скидками: %.2f руб.\n", total));
        reportArea.append("Демонстрация полиморфизма: метод calculateDiscount() вызван\n");
        reportArea.append("для каждого объекта через ссылку базового типа Product.\n");
    }

    public static void main(String[] args) {
        try {
            System.out.println("=== Демонстрация методов Object ===");
            Product p1 = new Electronics(1, "Телевизор", 30000, 3, "Samsung");
            Product p2 = new Electronics(1, "Телевизор", 30000, 3, "Samsung");
            Product p3 = new Clothing(2, "Джинсы", 4000, 5, "M");

            System.out.println("toString(): " + p1);
            System.out.println("equals(): " + p1.equals(p2) + " (ожидается true)");
            System.out.println("equals(): " + p1.equals(p3) + " (ожидается false)");
            System.out.println("hashCode() p1: " + p1.hashCode());
            System.out.println("hashCode() p2: " + p2.hashCode());
            Product p1Clone = (Product) p1.clone();
            System.out.println("clone(): " + p1Clone);
            System.out.println("p1.equals(p1Clone): " + p1.equals(p1Clone));
        } catch (CloneNotSupportedException ex) {
            ex.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new ShopApp().setVisible(true));
    }
}