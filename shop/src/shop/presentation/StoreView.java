package shop.presentation;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import shop.application.CartService;
import shop.application.ProductService;
import shop.domain.Product;

import java.util.List;

public class StoreView extends BorderPane {
    private final ProductService productService;
    private final CartService cartService;
    private final Runnable onCartUpdated;

    private final TableView<Product> table = new TableView<>();
    private final ObservableList<Product> items = FXCollections.observableArrayList();
    private List<Product> products;

    public StoreView(ProductService productService, CartService cartService, Runnable onCartUpdated) {
        this.productService = productService;
        this.cartService = cartService;
        this.onCartUpdated = onCartUpdated;

        setPadding(new Insets(10));

        TableColumn<Product, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));

        TableColumn<Product, String> nameCol = new TableColumn<>("Название");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

        TableColumn<Product, String> priceCol = new TableColumn<>("Цена");
        priceCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%.2f", c.getValue().getPrice())));

        TableColumn<Product, String> qtyCol = new TableColumn<>("Кол-во на складе");
        qtyCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(c.getValue().getQuantity())));

        TableColumn<Product, String> catCol = new TableColumn<>("Категория");
        catCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory()));

        TableColumn<Product, String> discCol = new TableColumn<>("Цена со скидкой");
        discCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%.2f", c.getValue().getPrice() - c.getValue().calculateDiscount())));

        table.getColumns().addAll(idCol, nameCol, priceCol, qtyCol, catCol, discCol);
        table.setItems(items);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        setCenter(table);

        Button addToCartBtn = new Button("Добавить в корзину");
        addToCartBtn.setOnAction(e -> addSelectedToCart());

        FlowPane bottom = new FlowPane(10, 10, addToCartBtn);
        bottom.setPadding(new Insets(10, 0, 0, 0));
        setBottom(bottom);
    }

    public void refresh() {
        products = productService.getAllProducts();
        items.setAll(products);
    }

    private void addSelectedToCart() {
        Product p = table.getSelectionModel().getSelectedItem();
        if (p == null) {
            showAlert(Alert.AlertType.WARNING, "Выберите товар в таблице.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Количество");
        dialog.setHeaderText("Товар: " + p.getName());
        dialog.setContentText("Количество:");
        dialog.showAndWait().ifPresent(qtyStr -> {
            try {
                int qty = Integer.parseInt(qtyStr.trim());
                if (qty <= 0) {
                    showAlert(Alert.AlertType.WARNING, "Количество должно быть > 0.");
                    return;
                }
                if (qty > p.getQuantity()) {
                    showAlert(Alert.AlertType.WARNING,
                            "На складе недостаточно товара. Доступно: " + p.getQuantity());
                    return;
                }
                cartService.addProduct(p, qty);
                if (onCartUpdated != null) onCartUpdated.run();
                showAlert(Alert.AlertType.INFORMATION, "Товар добавлен в корзину.");
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Некорректное количество.");
            }
        });
    }

    private void showAlert(Alert.AlertType type, String text) {
        new Alert(type, text, ButtonType.OK).showAndWait();
    }
}