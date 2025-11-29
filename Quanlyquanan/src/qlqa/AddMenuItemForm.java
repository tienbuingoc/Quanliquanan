package qlqa;
import javax.swing.*;
import java.awt.*;
public class AddMenuItemForm extends JFrame {
    private AccessDatabase db = new AccessDatabase();
    public AddMenuItemForm() {
        setTitle("Thêm món mới");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(5, 2, 5, 5));
        JLabel nameLabel = new JLabel("Tên món:");
        JTextField nameField = new JTextField();
        JLabel categoryLabel = new JLabel("Loại:");
        JTextField categoryField = new JTextField();
        JLabel priceLabel = new JLabel("Giá:");
        JTextField priceField = new JTextField();
        JLabel descLabel = new JLabel("Mô tả:");
        JTextField descField = new JTextField();
        JButton addButton = new JButton("Thêm món");
        addButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String category = categoryField.getText().trim();
                String priceText = priceField.getText().trim();
                String desc = descField.getText().trim();
                if (name.isEmpty() || priceText.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Tên món và giá không được để trống");
                    return;
                }
                double price = Double.parseDouble(priceText);
                if (price <= 0) {
                    JOptionPane.showMessageDialog(this, "Giá phải > 0");
                    return;
                }
                if (category.isEmpty()) category = "Khác";
                db.addMenuItem(name, category, price, desc);
                JOptionPane.showMessageDialog(this, "Thêm món thành công!");
                dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Giá phải là số hợp lệ");
            }
        });
        add(nameLabel); add(nameField);
        add(categoryLabel); add(categoryField);
        add(priceLabel); add(priceField);
        add(descLabel); add(descField);
        add(new JLabel());
        add(addButton);
        setVisible(true);
    }
}
