package qlqa;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
public class InvoiceGUI extends JFrame {
    private AccessDatabase db = new AccessDatabase();
    public InvoiceGUI() {
        setTitle("Quản lý hóa đơn");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        String[] cols = {"ID", "Ngày lập", "Số lượng", "Tên món", "Tổng tiền"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        List<InvoiceView> invoices = db.getInvoicesWithItems();
        for (InvoiceView inv : invoices) {
            model.addRow(new Object[]{
                    inv.getId(),
                    inv.getNgayLap(),
                    inv.getSoLuong(),
                    inv.getTenMon(),
                    inv.getTongTien()
            });
        }
        JTable table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder("Danh sách hóa đơn"));
        add(sp, BorderLayout.CENTER);
        setVisible(true);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(InvoiceGUI::new);
    }
}
