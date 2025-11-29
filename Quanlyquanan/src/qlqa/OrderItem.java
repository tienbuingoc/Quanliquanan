package qlqa;
public class OrderItem {
    private String tenmon;
    private double gia;    
    private int soluong;    
    private String mota;
    public OrderItem(String tenmon, double gia, int soluong, String mota) {
        this.tenmon = tenmon;
        this.gia = gia;
        this.soluong = soluong;
        this.mota = mota;
    }
    public OrderItem(String tenmon, double gia, int soluong) {
        this(tenmon, gia, soluong, null);
    }
    public String getTenmon() { return tenmon; }
    public double getGia() { return gia; }
    public int getSoluong() { return soluong; }
    public String getMota() { return mota; }
    // Tính thành tiền (giá * số lượng)
    public double getSubtotal() {
        return gia * soluong;
    }
}
