package qlqa;
import java.util.ArrayList;
import java.util.List;
public class Order {
    private List<OrderItem> items = new ArrayList<>();
    public void addItem(MenuItem item, int soluong) {
        if (soluong <= 0) {
            throw new IllegalArgumentException("Số lượng không hợp lệ!");
        }
        items.add(new OrderItem(item.getTenmon(), item.getGia(), soluong, item.getMota()));
    }
    public List<OrderItem> getItems() {
        return items;
    }
    public double getTotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }
    public boolean isEmpty() {
        return items.isEmpty();
    }
    public void clear() {
        items.clear();
    }
    public void removeItemAt(int row) {
        if (row >= 0 && row < items.size()) {
            items.remove(row);
        }
    }
}
