package shop.presentation;

import shop.application.CartService;
import shop.application.ProductService;
import shop.domain.ProductFactoryRegistry;

import javax.swing.*;
import java.awt.*;

public class ShopApp extends JFrame {
    public ShopApp(ProductService productService,
                   CartService cartService,
                   ProductFactoryRegistry factoryRegistry) {
        setTitle("Виртуальный магазин — Лаба 5.3");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        CartPanel cartPanel = new CartPanel(cartService, productService);
        StorePanel storePanel = new StorePanel(productService, cartService, cartPanel::refresh);
        AdminPanel adminPanel = new AdminPanel(productService, factoryRegistry);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Магазин", storePanel);
        tabs.addTab("Корзина", cartPanel);
        tabs.addTab("Админ-панель", adminPanel);

        tabs.addChangeListener(e -> {
            int index = tabs.getSelectedIndex();
            if (index == 0) storePanel.refresh();
            else if (index == 1) cartPanel.refresh();
            else if (index == 2) adminPanel.refresh();
        });

        add(tabs, BorderLayout.CENTER);
    }
}