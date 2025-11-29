package qlqa;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class AccessDatabase {
    private static final String DB_URL =
            "jdbc:ucanaccess://E:/CS311S/Quanlyquanan/Quanlyquanan.accdb";
    public Connection connect() {
        try {
            return DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            System.out.println("Lỗi kết nối: " + e.getMessage());
            return null;
        }
    }
    // LẤY DANH SÁCH MÓN ĂN
    public List<MenuItem> getMenuItems() {
        List<MenuItem> menu = new ArrayList<>();
        String sql = "SELECT id, tenmon, loai, gia, mota FROM menu_items";
        try (Connection conn = connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                menu.add(new MenuItem(
                        rs.getInt("id"),
                        rs.getString("tenmon"),
                        rs.getString("loai"),
                        rs.getDouble("gia"),
                        rs.getString("mota")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Lỗi truy vấn menu_items: " + e.getMessage());
        }
        return menu;
    }
    // THÊM MÓN ĂN
    public void addMenuItem(String tenmon, String loai, double gia, String mota) {
        String sql = "INSERT INTO menu_items(tenmon, loai, gia, mota) VALUES (?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenmon);
            ps.setString(2, loai);
            ps.setDouble(3, gia);
            ps.setString(4, mota);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Lỗi thêm món: " + e.getMessage());
        }
    }
    // THÊM HÓA ĐƠN + CHI TIẾT
    public void addInvoice(Order order) {
        if (order == null || order.isEmpty()) return;
        String sqlInvoice = "INSERT INTO HoaDon(ngay_lap, tong_tien) VALUES(?, ?)";
        String sqlDetail = "INSERT INTO ChiTietHoaDon(hoa_don_id, ten_mon, so_luong, don_gia, thanh_tien) VALUES(?, ?, ?, ?, ?)";
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            int invoiceId;
            // 1. Thêm hóa đơn
            try (PreparedStatement ps = conn.prepareStatement(sqlInvoice, Statement.RETURN_GENERATED_KEYS)) {
                ps.setDate(1, new java.sql.Date(System.currentTimeMillis()));
                ps.setDouble(2, order.getTotal());
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    invoiceId = rs.getInt(1);
                } else {
                    conn.rollback();
                    System.out.println("Không lấy được ID hóa đơn.");
                    return;
                }
            }
            // 2. Thêm chi tiết hóa đơn
            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail)) {
                for (OrderItem item : order.getItems()) {
                    psDetail.setInt(1, invoiceId);
                    psDetail.setString(2, item.getTenmon());
                    psDetail.setInt(3, item.getSoluong());
                    psDetail.setDouble(4, item.getGia());
                    psDetail.setDouble(5, item.getSubtotal());
                    psDetail.addBatch();
                }
                psDetail.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) {
            System.out.println("Lỗi lưu hóa đơn: " + e.getMessage());
        }
    }
    // LẤY HÓA ĐƠN + TÊN MÓN + SỐ LƯỢNG
    public List<InvoiceView> getInvoicesWithItems() {
        List<InvoiceView> list = new ArrayList<>();
        String sql =
                "SELECT HoaDon.ID, HoaDon.ngay_lap, ChiTietHoaDon.so_luong, " +
                "ChiTietHoaDon.ten_mon, HoaDon.tong_tien " +
                "FROM HoaDon " +
                "LEFT JOIN ChiTietHoaDon ON HoaDon.ID = ChiTietHoaDon.hoa_don_id";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new InvoiceView(
                        rs.getInt("ID"),
                        rs.getDate("ngay_lap"),
                        rs.getInt("so_luong"),
                        rs.getString("ten_mon"),
                        rs.getDouble("tong_tien")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Lỗi truy vấn hóa đơn: " + e.getMessage());
        }
        return list;
    }
}
