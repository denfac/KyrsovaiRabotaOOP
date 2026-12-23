package shop.domain;

public class Clothing extends Product {
    private String size;

    public Clothing(int id, String name, double price, int quantity, String size) {
        super(id, name, price, quantity);
        this.size = size;
    }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    @Override
    public double calculateDiscount() {
        return getPrice() * 0.15;
    }

    @Override
    public String getCategory() {
        return "Одежда";
    }

    @Override
    public String getInfo() {
        return super.getInfo() + " | Размер: " + size;
    }

    @Override
    public String generateReport() {
        return super.generateReport() + " | Тип: Одежда";
    }
}