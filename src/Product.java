// BACKEND: data model
class Product {
    private final String id;
    private String name;
    private String category;
    private double price;
    private int quantity;

    Product(String id, String name, String category, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }

    String getId() { return id; }
    String getName() { return name; }
    String getCategory() { return category; }
    double getPrice() { return price; }
    int getQuantity() { return quantity; }
    void setQuantity(int quantity) { this.quantity = quantity; }

    String toCsv() {
        return id + "," + name.replace(",", " ") + "," + category.replace(",", " ") + "," + price + "," + quantity;
    }
}