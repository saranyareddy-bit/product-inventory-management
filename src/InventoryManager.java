// BACKEND: business logic and file storage
import java.io.*;
import java.util.ArrayList;
import java.util.List;

class InventoryManager {
    private final List<Product> products = new ArrayList<>();
    private final String dataFile;

    InventoryManager(String dataFile) {
        this.dataFile = dataFile;
        load();
    }

    List<Product> getAll() { return new ArrayList<>(products); }

    List<Product> getAvailable() {
        List<Product> list = new ArrayList<>();
        for (Product p : products) if (p.getQuantity() > 0) list.add(p);
        return list;
    }

    Product find(String id) {
        for (Product p : products) if (p.getId().equalsIgnoreCase(id)) return p;
        return null;
    }

    void addProduct(Product p) {
        if (find(p.getId()) != null)
            throw new IllegalArgumentException("Product ID already exists.");
        products.add(p);
        save();
    }

    void updateStock(String id, int newQty) {
        Product p = find(id);
        if (p == null) throw new IllegalArgumentException("Product not found.");
        if (newQty < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
        p.setQuantity(newQty);
        save();
    }

    void deleteProduct(String id) {
        Product p = find(id);
        if (p == null) throw new IllegalArgumentException("Product not found.");
        products.remove(p);
        save();
    }

    private void save() {
        try (PrintWriter w = new PrintWriter(new FileWriter(dataFile))) {
            for (Product p : products) w.println(p.toCsv());
        } catch (IOException e) {
            System.err.println("Could not save: " + e.getMessage());
        }
    }

    private void load() {
        File f = new File(dataFile);
        if (!f.exists()) return;
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] t = line.split(",");
                if (t.length == 5)
                    products.add(new Product(t[0], t[1], t[2],
                            Double.parseDouble(t[3]), Integer.parseInt(t[4])));
            }
        } catch (Exception e) {
            System.err.println("Could not load: " + e.getMessage());
        }
    }
}