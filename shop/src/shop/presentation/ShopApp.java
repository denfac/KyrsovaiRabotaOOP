package shop.presentation;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import shop.application.CartService;
import shop.application.ProductService;
import shop.domain.ProductFactoryRegistry;

public class ShopApp extends Application {

    private static ProductService productService;
    private static CartService cartService;
    private static ProductFactoryRegistry factoryRegistry;

    public static void launchApp(ProductService ps, CartService cs, ProductFactoryRegistry reg) {
        productService = ps;
        cartService = cs;
        factoryRegistry = reg;
        launch(ShopApp.class);
    }

    @Override
    public void start(Stage primaryStage) {
        CartView cartView = new CartView(cartService, productService);
        StoreView storeView = new StoreView(productService, cartService, cartView::refresh);
        AdminView adminView = new AdminView(productService, factoryRegistry);

        TabPane tabPane = new TabPane();

        Tab storeTab = new Tab("Магазин", storeView);
        Tab cartTab = new Tab("Корзина", cartView);
        Tab adminTab = new Tab("Админ-панель", adminView);

        storeTab.setClosable(false);
        cartTab.setClosable(false);
        adminTab.setClosable(false);

        tabPane.getTabs().addAll(storeTab, cartTab, adminTab);

        tabPane.getSelectionModel().selectedIndexProperty().addListener((obs, oldVal, newVal) -> {
            int idx = newVal.intValue();
            if (idx == 0) storeView.refresh();
            else if (idx == 1) cartView.refresh();
            else if (idx == 2) adminView.refresh();
        });

        Scene scene = new Scene(tabPane, 1000, 700);
        primaryStage.setTitle("Виртуальный магазин — Лаба 5.3 (JavaFX)");
        primaryStage.setScene(scene);
        primaryStage.show();

        storeView.refresh();
        cartView.refresh();
        adminView.refresh();
    }
}