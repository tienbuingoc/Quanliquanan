package qlqa;
import java.sql.Date;
public class InvoiceView {
    private int id;
    private Date ngayLap;
    private int soLuong;
    private String tenMon;
    private double tongTien;
    public InvoiceView(int id, Date ngayLap, int soLuong, String tenMon, double tongTien) {
        this.id = id;
        this.ngayLap = ngayLap;
        this.soLuong = soLuong;
        this.tenMon = tenMon;
        this.tongTien = tongTien;
    }
    public int getId() { return id; }
    public Date getNgayLap() { return ngayLap; }
    public int getSoLuong() { return soLuong; }
    public String getTenMon() { return tenMon; }
    public double getTongTien() { return tongTien; }
}
