package qlqa;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
public class MenuGUI {
    private AccessDatabase db = new AccessDatabase();
    private Order currentOrder = new Order();
    private JTable menuTable;
    private JTable cartTable;
    private DefaultTableModel cartTableModel;
    private JTextField txtTenMon;
    private JTextField txtDonGia;
    private JTextField txtSoLuong;
    private JLabel lblTongTien;
    public MenuGUI() {
        initUI();
    }
    private void initUI() {
        JFrame frame = new JFrame("Quản lý bán hàng - Gọi món");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 600);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));
        // ====== BẢNG MENU (TRÁI) ======
        String[] menuCols = {"ID", "Tên món", "Loại", "Giá"};
        List<MenuItem> menuList = db.getMenuItems();
        Object[][] menuData = new Object[menuList.size()][4];
        for (int i = 0; i < menuList.size(); i++) {
            MenuItem m = menuList.get(i);
            menuData[i][0] = m.getId();
            menuData[i][1] = m.getTenmon();
            menuData[i][2] = m.getLoaimon();
            menuData[i][3] = m.getGia();
        }
        menuTable = new JTable(menuData, menuCols);
        JScrollPane spMenu = new JScrollPane(menuTable);
        spMenu.setBorder(BorderFactory.createTitledBorder("Danh sách món ăn & đồ uống"));
        frame.add(spMenu, BorderLayout.WEST);
        spMenu.setPreferredSize(new Dimension(450, 600));
        // Khi click vào menuTable → tự động fill tên món & đơn giá
        menuTable.getSelectionModel().addListSelectionListener(e -> {
            int row = menuTable.getSelectedRow();
            if (row >= 0) {
                String ten = menuTable.getValueAt(row, 1).toString();
                String gia = menuTable.getValueAt(row, 3).toString();
                txtTenMon.setText(ten);
                txtDonGia.setText(gia);
            }
        });
        // ====== PANEL BÊN PHẢI: FORM + GIỎ HÀNG + TỔNG ======
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        frame.add(rightPanel, BorderLayout.CENTER);
        // --- FORM CHỌN MÓN ---
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông tin món chọn"));
        txtTenMon = new JTextField();
        txtTenMon.setEditable(false);
        txtDonGia = new JTextField();
        txtDonGia.setEditable(false);
        txtSoLuong = new JTextField();
        formPanel.add(new JLabel("Tên món:"));
        formPanel.add(txtTenMon);
        formPanel.add(new JLabel("Đơn giá:"));
        formPanel.add(txtDonGia);
        formPanel.add(new JLabel("Số lượng:"));
        formPanel.add(txtSoLuong);
        rightPanel.add(formPanel, BorderLayout.NORTH);
        // --- BẢNG GIỎ HÀNG ---
        String[] cartCols = {"Tên món", "Số lượng", "Đơn giá", "Thành tiền"};
        cartTableModel = new DefaultTableModel(cartCols, 0);
        cartTable = new JTable(cartTableModel);
        JScrollPane spCart = new JScrollPane(cartTable);
        spCart.setBorder(BorderFactory.createTitledBorder("Giỏ hàng / Đơn hiện tại"));
        rightPanel.add(spCart, BorderLayout.CENTER);
        // --- PANEL DƯỚI: TỔNG TIỀN + NÚT ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        lblTongTien = new JLabel("Tổng: 0", SwingConstants.RIGHT);
        lblTongTien.setFont(lblTongTien.getFont().deriveFont(Font.BOLD, 16f));
        bottomPanel.add(lblTongTien, BorderLayout.NORTH);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnThemGio = new JButton("Thêm vào giỏ");
        JButton btnXoaMon = new JButton("Xóa món đang chọn");
        JButton btnThanhToan = new JButton("Thanh toán");
        JButton btnThemMonMoi = new JButton("Thêm món mới");
        buttonPanel.add(btnThemMonMoi);
        buttonPanel.add(btnThemGio);
        buttonPanel.add(btnXoaMon);
        buttonPanel.add(btnThanhToan);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
        rightPanel.add(bottomPanel, BorderLayout.SOUTH);
        // ====== XỬ LÝ SỰ KIỆN ======
        // Thêm món mới vào CSDL
        btnThemMonMoi.addActionListener(e -> new AddMenuItemForm());
        // Thêm vào giỏ
        btnThemGio.addActionListener(e -> addToCart(menuList));
        // Xóa món trong giỏ
        btnXoaMon.addActionListener(e -> removeSelectedCartItem());
        // Thanh toán
        btnThanhToan.addActionListener(e -> checkout());
        frame.setVisible(true);
    }
    private void addToCart(List<MenuItem> menuList) {
        String tenMon = txtTenMon.getText().trim();
        String soLuongText = txtSoLuong.getText().trim();
        String donGiaText = txtDonGia.getText().trim();
        if (tenMon.isEmpty() || soLuongText.isEmpty() || donGiaText.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Vui lòng chọn món và nhập số lượng");
            return;
        }
        int soLuong;
        try {
            soLuong = Integer.parseInt(soLuongText);
            if (soLuong <= 0) {
                JOptionPane.showMessageDialog(null, "Số lượng phải > 0");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "Số lượng phải là số nguyên");
            return;
        }
        // Tìm MenuItem tương ứng
        MenuItem selected = null;
        for (MenuItem m : menuList) {
            if (m.getTenmon().equals(tenMon)) {
                selected = m;
                break;
            }
        }
        if (selected == null) {
            JOptionPane.showMessageDialog(null, "Không tìm thấy món trong danh sách");
            return;
        }
        // Thêm vào Order
        currentOrder.addItem(selected, soLuong);
        refreshCartTable();
    }

    private void refreshCartTable() {
        cartTableModel.setRowCount(0);
        for (OrderItem oi : currentOrder.getItems()) {
            cartTableModel.addRow(new Object[]{
                    oi.getTenmon(),
                    oi.getSoluong(),
                    oi.getGia(),
                    oi.getSubtotal()
            });
        }
        lblTongTien.setText("Tổng: " + currentOrder.getTotal());
    }
    private void removeSelectedCartItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(null, "Vui lòng chọn món trong giỏ để xóa");
            return;
        }
        currentOrder.removeItemAt(row);
        refreshCartTable();
    }
    private void checkout() {
        if (currentOrder.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Giỏ hàng đang trống");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                null,
                "Xác nhận thanh toán?\nTổng tiền: " + currentOrder.getTotal(),
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;
        new AccessDatabase().addInvoice(currentOrder);
        JOptionPane.showMessageDialog(null, "Thanh toán thành công! Hóa đơn đã được lưu.");
        currentOrder.clear();
        refreshCartTable();
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MenuGUI::new);
    }
}
