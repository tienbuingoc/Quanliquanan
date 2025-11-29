package qlqa;
import java.util.Date;
public class Invoice {
    private int id;
    private Date ngayLap;
    private double tongTien;
    public Invoice(int id, Date ngayLap, double tongTien) {
        this.id = id;
        this.ngayLap = ngayLap;
        this.tongTien = tongTien;
    }
    public int getId() {
        return id;
    }
    public Date getNgayLap() {
        return ngayLap;
    }
    public double getTongTien() {
        return tongTien;
    }
}
