package shop.domain;

public class Electronics extends Product {
    private String brand;

    public Electronics(int id, String name, double price, int quantity, String brand) {
        super(id, name, price, quantity);
        this.brand = brand;
    }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    @Override
    public double calculateDiscount() {
        return getPrice() * 0.10;
    }

    @Override
    public String getCategory() {
        return "Электроника";
    }

    @Override
    public String getInfo() {
        return super.getInfo() + " | Бренд: " + brand;
    }

    @Override
    public String generateReport() {
        return super.generateReport() + " | Тип: Электроника";
    }
}