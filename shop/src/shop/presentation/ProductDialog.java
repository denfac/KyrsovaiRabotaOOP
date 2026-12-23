package shop.presentation;

import shop.domain.Product;
import shop.domain.ProductFactory;
import shop.domain.ProductFactoryRegistry;

import javax.swing.*;
import java.awt.*;

public class ProductDialog extends JDialog {
    private Product createdProduct;

    public ProductDialog(Frame owner, ProductFactoryRegistry registry, int nextId) {
        super(owner, "Добавить товар", true);
        setSize(420, 360);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(7, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] categoryNames = registry.getCategoryNames().toArray(new String[0]);
        JComboBox<String> categoryBox = new JComboBox<>(categoryNames);

        JTextField idField = new JTextField(String.valueOf(nextId));
        idField.setEditable(false);
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField quantityField = new JTextField();

        JLabel extraLabel = new JLabel();
        JTextField extraField = new JTextField();

        // Динамически берём подпись и значение по умолчанию из фабрики — без if/switch
        Runnable updateExtra = () -> {
            String cat = (String) categoryBox.getSelectedItem();
            ProductFactory factory = registry.findByCategory(cat);
            if (factory != null) {
                extraLabel.setText(factory.getExtraFieldLabel());
                extraField.setText(factory.getDefaultExtraValue());
            }
        };
        categoryBox.addActionListener(e -> updateExtra.run());
        updateExtra.run();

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
        cancelBtn.addActionListener(e -> dispose());

        okBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Введите название!");
                    return;
                }
                double price = Double.parseDouble(priceField.getText().trim());
                int quantity = Integer.parseInt(quantityField.getText().trim());
                if (price < 0 || quantity < 0) {
                    JOptionPane.showMessageDialog(this, "Цена и кол-во не могут быть отрицательными!");
                    return;
                }

                String category = (String) categoryBox.getSelectedItem();
                String extra = extraField.getText().trim();

                createdProduct = registry.create(category, id, name, price, quantity, extra);
                dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Проверьте числа: ID, Цена, Количество.",
                        "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
            }
        });

        buttons.add(okBtn);
        buttons.add(cancelBtn);
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    public Product getCreatedProduct() {
        return createdProduct;
    }
}