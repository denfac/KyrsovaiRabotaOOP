package shop.presentation;

import shop.application.CollectionsDemo;
import shop.application.ProductService;
import shop.application.StreamDemo;
import shop.domain.Product;
import shop.domain.ProductFactoryRegistry;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ShopApp extends JFrame {
    private final ProductService productService;
    private final ProductFactoryRegistry factoryRegistry;

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private JTextArea reportArea;

    // ВАЖНО: конструктор с 2 параметрами (без параметров больше нет!)
    public ShopApp(ProductService productService, ProductFactoryRegistry factoryRegistry) {
        this.productService = productService;
        this.factoryRegistry = factoryRegistry;

        setTitle("Виртуальный магазин — Лаба 5.3");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        String[] columns = {"ID", "Название", "Цена", "Кол-во", "Категория", "Инфо"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);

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

        List<String> filterItems = new ArrayList<>();
        filterItems.add("Все категории");
        filterItems.addAll(factoryRegistry.getCategoryNames());
        categoryFilter = new JComboBox<>(filterItems.toArray(new String[0]));
        categoryFilter.addActionListener(e -> applyFilters());
        filterPanel.add(categoryFilter);

        JButton addBtn = new JButton("+ Добавить товар");
        addBtn.addActionListener(e -> openAddProductDialog());
        filterPanel.add(addBtn);

        topPanel.add(searchPanel, BorderLayout.CENTER);
        topPanel.add(filterPanel, BorderLayout.EAST);

        JScrollPane scrollPane = new JScrollPane(table);

        reportArea = new JTextArea(8, 30);
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane reportScroll = new JScrollPane(reportArea);

        JPanel bottomButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton reportBtn = new JButton("Сформировать отчёт");
        reportBtn.addActionListener(e -> reportArea.setText(productService.generateAllReports()));

        JButton totalBtn = new JButton("Общая сумма со скидками");
        totalBtn.addActionListener(e -> reportArea.setText(
                String.format("Общая сумма со скидками: %.2f руб.\n",
                        productService.calculateTotalWithDiscount())));

        JButton resetBtn = new JButton("Сбросить фильтр");
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            categoryFilter.setSelectedIndex(0);
            applyFilters();
        });

        JButton collectionsBtn = new JButton("Коллекции (Лаба 5)");
        collectionsBtn.addActionListener(e -> {
            String res = CollectionsDemo.runDemo(productService.getAllProducts());
            reportArea.setText(res);
            System.out.println(res);
        });

        JButton streamBtn = new JButton("Stream API (Лаба 5 ч.2)");
        streamBtn.addActionListener(e -> {
            String res = StreamDemo.runDemoWithSampleData(productService.getAllProducts());
            reportArea.setText(res);
            System.out.println(res);
        });

        bottomButtons.add(reportBtn);
        bottomButtons.add(totalBtn);
        bottomButtons.add(resetBtn);
        bottomButtons.add(collectionsBtn);
        bottomButtons.add(streamBtn);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(bottomButtons, BorderLayout.NORTH);
        bottomPanel.add(reportScroll, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        applyFilters();
    }

    private void applyFilters() {
        String keyword = searchField.getText().trim();
        String category = (String) categoryFilter.getSelectedItem();
        List<Product> filtered = productService.findProducts(keyword, category);
        fillTable(filtered);
    }

    private void fillTable(List<Product> list) {
        tableModel.setRowCount(0);
        for (Product p : list) {
            tableModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getPrice(), p.getQuantity(),
                    p.getCategory(), p.toString()
            });
        }
    }

    private void openAddProductDialog() {
        ProductDialog dialog = new ProductDialog(this, factoryRegistry, productService.nextId());
        dialog.setVisible(true);
        Product p = dialog.getCreatedProduct();
        if (p != null) {
            productService.addProduct(p);
            applyFilters();
            reportArea.setText("Добавлен товар: " + p.getInfo()
                    + "\nКатегория: " + p.getCategory());
        }
    }
}