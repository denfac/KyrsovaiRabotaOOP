package shop.presentation;

import shop.application.CartService;
import shop.application.ProductService;
import shop.domain.Cart;
import shop.domain.CartItem;
import shop.domain.Order;
import shop.domain.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CartPanel extends JPanel {
    private final CartService cartService;
    private final ProductService productService;

    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel totalLabel;

    public CartPanel(CartService cartService, ProductService productService) {
        this.cartService = cartService;
        this.productService = productService;

        setLayout(new BorderLayout(10, 10));

        String[] columns = {"ID", "Название", "Цена со скидкой", "Количество", "Сумма"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton incBtn = new JButton("+1");
        incBtn.addActionListener(e -> changeQty(1));
        JButton decBtn = new JButton("-1");
        decBtn.addActionListener(e -> changeQty(-1));
        JButton removeBtn = new JButton("Удалить");
        removeBtn.addActionListener(e -> removeSelected());
        JButton clearBtn = new JButton("Очистить корзину");
        clearBtn.addActionListener(e -> {
            cartService.clear();
            refresh();
        });
        JButton checkoutBtn = new JButton("Оформить заказ");
        checkoutBtn.addActionListener(e -> checkout());

        buttons.add(incBtn);
        buttons.add(decBtn);
        buttons.add(removeBtn);
        buttons.add(clearBtn);
        buttons.add(checkoutBtn);

        totalLabel = new JLabel("Итого: 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));

        bottom.add(buttons, BorderLayout.WEST);
        bottom.add(totalLabel, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        Cart cart = cartService.getCart();
        tableModel.setRowCount(0);
        for (CartItem ci : cart.getItems()) {
            Product p = productService.findById((int) ci.getProductId());
            String name = p != null ? p.getName() : "Товар ID=" + ci.getProductId();
            double priceWithDiscount = p != null ? p.getPrice() - p.calculateDiscount() : ci.getPrice();
            double sum = priceWithDiscount * ci.getQuantity();
            tableModel.addRow(new Object[]{
                    ci.getProductId(), name, String.format("%.2f", priceWithDiscount),
                    ci.getQuantity(), String.format("%.2f", sum)
            });
        }
        totalLabel.setText(String.format("Итого: %.2f", cartService.getTotalWithDiscount()));
    }

    private void changeQty(int delta) {
        int row = table.getSelectedRow();
        if (row < 0) return;
        long productId = (Long) tableModel.getValueAt(row, 0);
        cartService.changeQuantity((int) productId, delta);
        refresh();
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        long productId = (Long) tableModel.getValueAt(row, 0);
        cartService.removeProduct((int) productId);
        refresh();
    }

    private void checkout() {
        Cart cart = cartService.getCart();
        if (cart.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Корзина пуста.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Оформить заказ?", "Подтверждение",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        Order order = cartService.checkout();
        if (order != null) {
            JOptionPane.showMessageDialog(this, "Заказ оформлен! ID: " + order.getOrderId()
                    + "\nСумма: " + String.format("%.2f", order.getTotalAmount()));
            refresh();
        }
    }
}