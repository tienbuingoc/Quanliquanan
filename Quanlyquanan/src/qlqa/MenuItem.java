package qlqa;
public class MenuItem {
    private int id;
    private String tenmon;
    private String loaimon;
    private double gia;
    private String mota;
    public MenuItem(int id, String tenmon, String loaimon, double gia, String mota) {
        this.id = id;
        this.tenmon = tenmon;
        this.loaimon = loaimon;
        this.gia = gia;
        this.mota = mota;
    }
    public int getId() { return id; }
    public String getTenmon() { return tenmon; }
    public String getLoaimon() { return loaimon; }
    public double getGia() { return gia; }
    public String getMota() { return mota; }
}
