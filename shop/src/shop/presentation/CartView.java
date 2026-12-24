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
import shop.domain.Cart;
import shop.domain.CartItem;
import shop.domain.Order;
import shop.domain.Product;

public class CartView extends BorderPane {

    public record CartRow(long productId, String name, String price, int quantity, String sum) {}

    private final CartService cartService;
    private final ProductService productService;

    private final TableView<CartRow> table = new TableView<>();
    private final ObservableList<CartRow> items = FXCollections.observableArrayList();
    private final Label totalLabel = new Label("Итого: 0.00");

    public CartView(CartService cartService, ProductService productService) {
        this.cartService = cartService;
        this.productService = productService;

        setPadding(new Insets(10));

        TableColumn<CartRow, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().productId())));

        TableColumn<CartRow, String> nameCol = new TableColumn<>("Название");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));

        TableColumn<CartRow, String> priceCol = new TableColumn<>("Цена со скидкой");
        priceCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().price()));

        TableColumn<CartRow, String> qtyCol = new TableColumn<>("Количество");
        qtyCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().quantity())));

        TableColumn<CartRow, String> sumCol = new TableColumn<>("Сумма");
        sumCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().sum()));

        table.getColumns().addAll(idCol, nameCol, priceCol, qtyCol, sumCol);
        table.setItems(items);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        setCenter(table);

        Button incBtn = new Button("+1");
        incBtn.setOnAction(e -> changeQty(1));

        Button decBtn = new Button("-1");
        decBtn.setOnAction(e -> changeQty(-1));

        Button removeBtn = new Button("Удалить");
        removeBtn.setOnAction(e -> removeSelected());

        Button clearBtn = new Button("Очистить корзину");
        clearBtn.setOnAction(e -> {
            cartService.clear();
            refresh();
        });

        Button checkoutBtn = new Button("Оформить заказ");
        checkoutBtn.setOnAction(e -> checkout());

        FlowPane buttons = new FlowPane(10, 10, incBtn, decBtn, removeBtn, clearBtn, checkoutBtn);
        buttons.setPadding(new Insets(10, 0, 0, 0));

        BorderPane bottom = new BorderPane();
        bottom.setLeft(buttons);
        bottom.setRight(totalLabel);
        setBottom(bottom);
    }

    public void refresh() {
        Cart cart = cartService.getCart();
        items.clear();
        for (CartItem ci : cart.getItems()) {
            Product p = productService.findById((int) ci.getProductId());
            String name = p != null ? p.getName() : "Товар ID=" + ci.getProductId();
            double priceWithDiscount = p != null ? p.getPrice() - p.calculateDiscount() : ci.getPrice();
            double sum = priceWithDiscount * ci.getQuantity();
            items.add(new CartRow(ci.getProductId(), name,
                    String.format("%.2f", priceWithDiscount),
                    ci.getQuantity(),
                    String.format("%.2f", sum)));
        }
        totalLabel.setText(String.format("Итого: %.2f", cartService.getTotalWithDiscount()));
    }

    private void changeQty(int delta) {
        CartRow row = table.getSelectionModel().getSelectedItem();
        if (row == null) return;
        cartService.changeQuantity((int) row.productId(), delta);
        refresh();
    }

    private void removeSelected() {
        CartRow row = table.getSelectionModel().getSelectedItem();
        if (row == null) return;
        cartService.removeProduct((int) row.productId());
        refresh();
    }

    private void checkout() {
        if (cartService.getCart().getItems().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Корзина пуста.", ButtonType.OK).showAndWait();
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Оформить заказ?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                Order order = cartService.checkout();
                if (order != null) {
                    new Alert(Alert.AlertType.INFORMATION,
                            String.format("Заказ оформлен! ID: %d%nСумма: %.2f",
                                    order.getOrderId(), order.getTotalAmount()),
                            ButtonType.OK).showAndWait();
                    refresh();
                }
            }
        });
    }
}