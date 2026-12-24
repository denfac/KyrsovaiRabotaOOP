package shop.presentation;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import shop.application.CollectionsDemo;
import shop.application.ProductService;
import shop.application.StreamDemo;
import shop.domain.Product;
import shop.domain.ProductFactoryRegistry;

import java.util.ArrayList;
import java.util.List;

public class AdminView extends BorderPane {
    private final ProductService productService;
    private final ProductFactoryRegistry factoryRegistry;

    private final TextField searchField = new TextField();
    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final TableView<Product> table = new TableView<>();
    private final ObservableList<Product> items = FXCollections.observableArrayList();
    private final TextArea reportArea = new TextArea();

    public AdminView(ProductService productService, ProductFactoryRegistry factoryRegistry) {
        this.productService = productService;
        this.factoryRegistry = factoryRegistry;

        setPadding(new Insets(10));

        // верхняя панель
        FlowPane top = new FlowPane(10, 10);
        top.getChildren().add(new Label("Поиск:"));
        searchField.setPrefWidth(200);
        Button searchBtn = new Button("Найти");
        searchBtn.setOnAction(e -> applyFilters());
        top.getChildren().addAll(searchField, searchBtn);

        top.getChildren().add(new Label("Категория:"));
        List<String> cats = new ArrayList<>();
        cats.add("Все категории");
        cats.addAll(factoryRegistry.getCategoryNames());
        categoryFilter.getItems().addAll(cats);
        categoryFilter.getSelectionModel().selectFirst();
        categoryFilter.setOnAction(e -> applyFilters());
        top.getChildren().add(categoryFilter);

        Button addBtn = new Button("+ Добавить товар");
        addBtn.setOnAction(e -> openAddProductDialog());
        top.getChildren().add(addBtn);

        // таблица
        TableColumn<Product, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        TableColumn<Product, String> nameCol = new TableColumn<>("Название");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        TableColumn<Product, String> priceCol = new TableColumn<>("Цена");
        priceCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%.2f", c.getValue().getPrice())));
        TableColumn<Product, String> qtyCol = new TableColumn<>("Кол-во");
        qtyCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(c.getValue().getQuantity())));
        TableColumn<Product, String> catCol = new TableColumn<>("Категория");
        catCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory()));
        TableColumn<Product, String> infoCol = new TableColumn<>("Инфо");
        infoCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().toString()));

        table.getColumns().addAll(idCol, nameCol, priceCol, qtyCol, catCol, infoCol);
        table.setItems(items);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // кнопки
        Button reportBtn = new Button("Сформировать отчёт");
        reportBtn.setOnAction(e -> reportArea.setText(productService.generateAllReports()));

        Button totalBtn = new Button("Общая сумма со скидками");
        totalBtn.setOnAction(e -> reportArea.setText(
                String.format("Общая сумма со скидками: %.2f руб.%n",
                        productService.calculateTotalWithDiscount())));

        Button resetBtn = new Button("Сбросить фильтр");
        resetBtn.setOnAction(e -> {
            searchField.setText("");
            categoryFilter.getSelectionModel().selectFirst();
            applyFilters();
        });

        Button collectionsBtn = new Button("Коллекции (Лаба 5)");
        collectionsBtn.setOnAction(e -> {
            String res = CollectionsDemo.runDemo(productService.getAllProducts());
            reportArea.setText(res);
            System.out.println(res);
        });

        Button streamBtn = new Button("Stream API (Лаба 5 ч.2)");
        streamBtn.setOnAction(e -> {
            String res = StreamDemo.runDemoWithSampleData(productService.getAllProducts());
            reportArea.setText(res);
            System.out.println(res);
        });

        FlowPane buttons = new FlowPane(10, 10,
                reportBtn, totalBtn, resetBtn, collectionsBtn, streamBtn);

        reportArea.setPrefRowCount(8);

        VBox topBox = new VBox(10, top, table, buttons, reportArea);
        VBox.setVgrow(table, Priority.ALWAYS);
        setCenter(topBox);

        applyFilters();
    }

    public void refresh() {
        applyFilters();
    }

    private void applyFilters() {
        String keyword = searchField.getText() == null ? "" : searchField.getText().trim();
        String category = categoryFilter.getSelectionModel().getSelectedItem();
        if (category == null) category = "Все категории";
        List<Product> filtered = productService.findProducts(keyword, category);
        items.setAll(filtered);
    }

    private void openAddProductDialog() {
        ProductDialogFX.show(getScene().getWindow(), factoryRegistry, productService.nextId(), p -> {
            productService.addProduct(p);
            applyFilters();
            reportArea.setText("Добавлен товар: " + p.getInfo()
                    + "\nКатегория: " + p.getCategory());
        });
    }
}