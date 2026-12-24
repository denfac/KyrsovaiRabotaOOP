package shop.presentation;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import shop.domain.Product;
import shop.domain.ProductFactory;
import shop.domain.ProductFactoryRegistry;

import java.util.function.Consumer;

public class ProductDialogFX {

    public static void show(Window owner, ProductFactoryRegistry registry,
                            int nextId, Consumer<Product> onCreated) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(owner);
        stage.setTitle("Добавить товар");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(15));
        grid.setHgap(10);
        grid.setVgap(10);

        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll(registry.getCategoryNames());
        categoryBox.getSelectionModel().selectFirst();

        TextField idField = new TextField(String.valueOf(nextId));
        idField.setDisable(true);
        TextField nameField = new TextField();
        TextField priceField = new TextField();
        TextField qtyField = new TextField();

        Label extraLabel = new Label();
        TextField extraField = new TextField();

        Runnable updateExtra = () -> {
            ProductFactory f = registry.findByCategory(categoryBox.getValue());
            if (f != null) {
                extraLabel.setText(f.getExtraFieldLabel());
                extraField.setText(f.getDefaultExtraValue());
            }
        };
        categoryBox.setOnAction(e -> updateExtra.run());
        updateExtra.run();

        grid.add(new Label("Категория:"), 0, 0);
        grid.add(categoryBox, 1, 0);
        grid.add(new Label("ID:"), 0, 1);
        grid.add(idField, 1, 1);
        grid.add(new Label("Название:"), 0, 2);
        grid.add(nameField, 1, 2);
        grid.add(new Label("Цена:"), 0, 3);
        grid.add(priceField, 1, 3);
        grid.add(new Label("Количество:"), 0, 4);
        grid.add(qtyField, 1, 4);
        grid.add(extraLabel, 0, 5);
        grid.add(extraField, 1, 5);

        Button okBtn = new Button("Добавить");
        Button cancelBtn = new Button("Отмена");
        cancelBtn.setOnAction(e -> stage.close());

        okBtn.setOnAction(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    new Alert(Alert.AlertType.WARNING, "Введите название!", ButtonType.OK).showAndWait();
                    return;
                }
                double price = Double.parseDouble(priceField.getText().trim());
                int qty = Integer.parseInt(qtyField.getText().trim());
                if (price < 0 || qty < 0) {
                    new Alert(Alert.AlertType.WARNING,
                            "Цена и кол-во не могут быть отрицательными!", ButtonType.OK).showAndWait();
                    return;
                }
                String category = categoryBox.getValue();
                String extra = extraField.getText().trim();
                Product created = registry.create(category, id, name, price, qty, extra);
                onCreated.accept(created);
                stage.close();
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR,
                        "Проверьте числа: ID, Цена, Количество.", ButtonType.OK).showAndWait();
            }
        });

        grid.add(okBtn, 1, 6);
        grid.add(cancelBtn, 1, 7);

        Scene scene = new Scene(grid, 400, 380);
        stage.setScene(scene);
        stage.showAndWait();
    }
}