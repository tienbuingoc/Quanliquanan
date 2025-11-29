package qlqa;
public class Main {
    public static void main(String[] args) {
        AccessDatabase db = new AccessDatabase();
        db.getMenuItems();
        db.addMenuItem("Bún chả Hà Nội", "Món chính", 45.0, "Bún chả nướng với nước mắm tỏi ớt.");
    }
}
