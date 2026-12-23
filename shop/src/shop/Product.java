package shop;

public abstract class Product implements Searchable, Reportable, Cloneable, Comparable<Product> {
    private int id;
    private String name;
    private double price;
    private int quantity;

    public Product(int id, String name, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public abstract double calculateDiscount();

    // НОВОЕ для Лабы 5: категория товара (для Map и фильтрации)
    public abstract String getCategory();

    public String getInfo() {
        return String.format("ID: %d | %s | Цена: %.2f | Кол-во: %d",
                id, name, price, quantity);
    }

    @Override
    public boolean matches(String keyword) {
        return name.toLowerCase().contains(keyword.toLowerCase());
    }

    @Override
    public String generateReport() {
        return getInfo() + String.format(" | Скидка: %.2f | Итого: %.2f",
                calculateDiscount(), price - calculateDiscount());
    }

    @Override
    public String toString() {
        return getInfo();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Product other = (Product) obj;
        return id == other.id && name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return 31 * id + (name != null ? name.hashCode() : 0);
    }

    @Override
    protected Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    // НОВОЕ для Лабы 5: сортировка по цене, затем по ID
    @Override
    public int compareTo(Product other) {
        int cmp = Double.compare(this.price, other.price);
        if (cmp != 0) return cmp;
        return Integer.compare(this.id, other.id);
    }
}