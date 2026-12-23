package shop.presentation;

import shop.application.CartService;
import shop.application.ProductService;
import shop.domain.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StorePanel extends JPanel {
    private final ProductService productService;
    private final CartService cartService;
    private final Runnable onCartUpdated;

    private DefaultTableModel tableModel;
    private JTable table;
    private List<Product> products;

    public StorePanel(ProductService productService, CartService cartService, Runnable onCartUpdated) {
        this.productService = productService;
        this.cartService = cartService;
        this.onCartUpdated = onCartUpdated;

        setLayout(new BorderLayout(10, 10));

        String[] columns = {"ID", "Название", "Цена", "Кол-во на складе", "Категория", "Цена со скидкой"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addToCartBtn = new JButton("Добавить в корзину");
        addToCartBtn.addActionListener(e -> addSelectedToCart());
        bottom.add(addToCartBtn);
        add(bottom, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        products = productService.getAllProducts();
        tableModel.setRowCount(0);
        for (Product p : products) {
            double priceWithDiscount = p.getPrice() - p.calculateDiscount();
            tableModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getPrice(), p.getQuantity(),
                    p.getCategory(), String.format("%.2f", priceWithDiscount)
            });
        }
    }

    private void addSelectedToCart() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите товар в таблице.");
            return;
        }
        Product p = products.get(row);
        String qtyStr = JOptionPane.showInputDialog(this, "Количество:", "1");
        if (qtyStr == null) return;
        try {
            int qty = Integer.parseInt(qtyStr.trim());
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Количество должно быть > 0.");
                return;
            }
            if (qty > p.getQuantity()) {
                JOptionPane.showMessageDialog(this, "На складе недостаточно товара. Доступно: " + p.getQuantity());
                return;
            }
            cartService.addProduct(p, qty);
            if (onCartUpdated != null) onCartUpdated.run();
            JOptionPane.showMessageDialog(this, "Товар добавлен в корзину.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Некорректное количество.");
        }
    }
}