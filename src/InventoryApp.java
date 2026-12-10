// FRONTEND: Java Swing GUI (sidebar layout, multi-colour theme)
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryApp extends JFrame {

    // ---------- Theme ----------
    private static final Color SIDEBAR = new Color(70, 160, 230);   // light blue
    private static final Color SIDEBAR_HOVER = new Color(100, 180, 240);
    private static final Color TEAL = new Color(34, 170, 100)       /* green */;
    private static final Color AMBER = new Color(236, 100, 160)     /* pink */;
    private static final Color ROSE = new Color(220, 38, 38)        /* red */;
    private static final Color INDIGO = new Color(14, 165, 233)     /* sky blue */;
    private static final Color PAGE_BG = new Color(240, 249, 255);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Font BASE = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BOLD = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font TITLE = new Font("Segoe UI", Font.BOLD, 24);

    // ---------- Backend ----------
    private final InventoryManager manager = new InventoryManager("inventory.csv");

    // ---------- Layout ----------
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final List<JButton> navButtons = new ArrayList<>();
    private final JLabel statusLabel = new JLabel(" ");

    // Dashboard
    private final JLabel totalProductsVal = new JLabel("0");
    private final JLabel totalUnitsVal = new JLabel("0");
    private final JLabel lowVal = new JLabel("0");
    private final JLabel outVal = new JLabel("0");
    private final DefaultTableModel attentionModel = newModel(new String[]{"ID", "Name", "Quantity", "Status"});

    // Add page
    private final JTextField idField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField categoryField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JTextField qtyField = new JTextField();

    // Update page
    private final JComboBox<String> idCombo = new JComboBox<>();
    private final JLabel currentInfo = new JLabel("Select a product");
    private final JComboBox<String> opCombo =
            new JComboBox<>(new String[]{"Set quantity to", "Add to stock", "Remove from stock"});
    private final JTextField amountField = new JTextField();
    private boolean comboUpdating = false;

    // Inventory page
    private final DefaultTableModel invModel =
            newModel(new String[]{"ID", "Name", "Category", "Price (Rs.)", "Quantity", "Status"});
    private final JTable invTable = new JTable(invModel);
    private final JTextField searchField = new JTextField();
    private final JComboBox<String> filterBox =
            new JComboBox<>(new String[]{"All Products", "Available Stock Only"});

    public InventoryApp() {
        super("Product Inventory Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);

        content.setBackground(PAGE_BG);
        content.add(buildDashboardPage(), "dashboard");
        content.add(buildAddPage(), "add");
        content.add(buildUpdatePage(), "update");
        content.add(buildInventoryPage(), "inventory");

        JPanel right = new JPanel(new BorderLayout());
        right.add(content, BorderLayout.CENTER);
        statusLabel.setFont(BASE);
        statusLabel.setForeground(TEXT_MUTED);
        statusLabel.setBorder(new EmptyBorder(8, 20, 8, 20));
        statusLabel.setBackground(Color.WHITE);
        statusLabel.setOpaque(true);
        right.add(statusLabel, BorderLayout.SOUTH);
        add(right, BorderLayout.CENTER);

        refreshAll();
        show("dashboard", 0);
        setSize(1100, 650);
        setMinimumSize(new Dimension(950, 560));
        setLocationRelativeTo(null);
    }

    // =============== SIDEBAR ===============

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(SIDEBAR);
        side.setPreferredSize(new Dimension(220, 0));
        side.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel brand = new JLabel("  STOCKROOM");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brand.setForeground(Color.WHITE);
        brand.setBorder(new EmptyBorder(0, 14, 4, 0));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = new JLabel("  Inventory Manager");
        sub.setFont(BASE);
        sub.setForeground(new Color(225, 240, 255));
        sub.setBorder(new EmptyBorder(0, 14, 24, 0));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(brand);
        side.add(sub);

        String[][] items = {
                {"Dashboard", "dashboard"},
                {"Add Product", "add"},
                {"Update Stock", "update"},
                {"View Inventory", "inventory"}};
        for (int i = 0; i < items.length; i++) {
            final int index = i;
            final String key = items[i][1];
            JButton b = new JButton(items[i][0]);
            b.setFont(new Font("Segoe UI", Font.BOLD, 15));
            b.setForeground(Color.WHITE);
            b.setBackground(SIDEBAR);
            b.setOpaque(true);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setBorder(new EmptyBorder(0, 24, 0, 10));
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(e -> show(key, index));
            navButtons.add(b);
            side.add(b);
        }
        side.add(Box.createVerticalGlue());
        return side;
    }

    private void show(String key, int index) {
        for (int i = 0; i < navButtons.size(); i++)
            navButtons.get(i).setBackground(i == index ? AMBER : SIDEBAR);
        if (key.equals("update")) refreshCombo();
        cards.show(content, key);
    }

    // =============== PAGES ===============

    private JPanel pageShell(String title, String subtitle) {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(PAGE_BG);
        page.setBorder(new EmptyBorder(22, 26, 16, 26));
        JPanel head = new JPanel(new GridLayout(2, 1));
        head.setBackground(PAGE_BG);
        JLabel t = new JLabel(title);
        t.setFont(TITLE);
        t.setForeground(SIDEBAR);
        JLabel s = new JLabel(subtitle);
        s.setFont(BASE);
        s.setForeground(TEXT_MUTED);
        head.add(t);
        head.add(s);
        page.add(head, BorderLayout.NORTH);
        return page;
    }

    // ----- Dashboard -----
    private JPanel buildDashboardPage() {
        JPanel page = pageShell("Dashboard", "Overview of your current stock");

        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setBackground(PAGE_BG);
        stats.add(statCard("Total Products", totalProductsVal, INDIGO));
        stats.add(statCard("Units in Stock", totalUnitsVal, TEAL));
        stats.add(statCard("Low Stock", lowVal, AMBER));
        stats.add(statCard("Out of Stock", outVal, ROSE));

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setBackground(PAGE_BG);
        body.add(stats, BorderLayout.NORTH);

        JPanel box = new JPanel(new BorderLayout(0, 8));
        box.setBackground(Color.WHITE);
        box.setBorder(new EmptyBorder(14, 16, 14, 16));
        JLabel h = new JLabel("Needs attention (low or out of stock)");
        h.setFont(new Font("Segoe UI", Font.BOLD, 16));
        h.setForeground(SIDEBAR);
        box.add(h, BorderLayout.NORTH);
        JTable t = new JTable(attentionModel);
        styleTable(t);
        box.add(new JScrollPane(t), BorderLayout.CENTER);
        body.add(box, BorderLayout.CENTER);

        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel statCard(String label, JLabel value, Color accent) {
        JPanel c = new JPanel(new BorderLayout());
        c.setBackground(accent);
        c.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel l = new JLabel(label);
        l.setFont(BOLD);
        l.setForeground(new Color(255, 255, 255, 220));
        value.setFont(new Font("Segoe UI", Font.BOLD, 34));
        value.setForeground(Color.WHITE);
        c.add(l, BorderLayout.NORTH);
        c.add(value, BorderLayout.CENTER);
        return c;
    }

    // ----- Add page -----
    private JPanel buildAddPage() {
        JPanel page = pageShell("Add Product", "Enter the details of a new product");
        JPanel card = formCard();
        int row = 0;
        row = addRow(card, row, "Product ID", idField);
        row = addRow(card, row, "Product Name", nameField);
        row = addRow(card, row, "Category", categoryField);
        row = addRow(card, row, "Price (Rs.)", priceField);
        row = addRow(card, row, "Initial Quantity", qtyField);

        JButton add = makeButton("Add Product", TEAL);
        JButton clear = makeButton("Clear", AMBER);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.setBackground(Color.WHITE);
        btns.add(add);
        btns.add(clear);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(18, 0, 0, 0);
        card.add(btns, gc);

        add.addActionListener(e -> addProduct());
        clear.addActionListener(e -> clearAddForm());
        page.add(wrapLeft(card), BorderLayout.CENTER);
        return page;
    }

    // ----- Update page -----
    private JPanel buildUpdatePage() {
        JPanel page = pageShell("Update Stock", "Change the quantity of an existing product");
        JPanel card = formCard();
        idCombo.setFont(BASE);
        opCombo.setFont(BASE);
        currentInfo.setFont(BOLD);
        currentInfo.setForeground(TEAL);
        styleField(amountField);

        int row = 0;
        row = addRow(card, row, "Select Product ID", idCombo);
        row = addRow(card, row, "Current Stock", currentInfo);
        row = addRow(card, row, "Operation", opCombo);
        row = addRow(card, row, "Quantity", amountField);

        JButton update = makeButton("Update Stock", INDIGO);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(18, 0, 0, 0);
        card.add(update, gc);

        idCombo.addActionListener(e -> { if (!comboUpdating) showCurrent(); });
        update.addActionListener(e -> updateStock());
        page.add(wrapLeft(card), BorderLayout.CENTER);
        return page;
    }

    // ----- Inventory page -----
    private JPanel buildInventoryPage() {
        JPanel page = pageShell("Inventory", "All products currently in the system");

        JPanel box = new JPanel(new BorderLayout(0, 10));
        box.setBackground(Color.WHITE);
        box.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setBackground(Color.WHITE);
        JLabel s = new JLabel("Search:");
        s.setFont(BOLD);
        styleField(searchField);
        searchField.setPreferredSize(new Dimension(200, 32));
        filterBox.setFont(BASE);
        filterBox.setBackground(Color.WHITE);
        JButton delete = makeButton("Delete Selected", ROSE);
        delete.setPreferredSize(new Dimension(150, 34));
        bar.add(s);
        bar.add(searchField);
        bar.add(filterBox);
        bar.add(delete);
        box.add(bar, BorderLayout.NORTH);

        styleTable(invTable);
        box.add(new JScrollPane(invTable), BorderLayout.CENTER);
        page.add(box, BorderLayout.CENTER);

        filterBox.addActionListener(e -> refreshInventory());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshInventory(); }
            public void removeUpdate(DocumentEvent e) { refreshInventory(); }
            public void changedUpdate(DocumentEvent e) { refreshInventory(); }
        });
        delete.addActionListener(e -> deleteSelected());
        return page;
    }

    // =============== UI HELPERS ===============

    private static DefaultTableModel newModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JPanel formCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(24, 28, 24, 28));
        card.setPreferredSize(new Dimension(520, 380));
        return card;
    }

    private JPanel wrapLeft(JPanel card) {
        JPanel w = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        w.setBackground(PAGE_BG);
        w.add(card);
        return w;
    }

    private int addRow(JPanel card, int row, String label, JComponent field) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = row;
        gc.insets = new Insets(7, 0, 7, 14);
        gc.anchor = GridBagConstraints.WEST;
        gc.gridx = 0;
        JLabel l = new JLabel(label);
        l.setFont(BOLD);
        l.setForeground(TEXT_MUTED);
        l.setPreferredSize(new Dimension(130, 28));
        card.add(l, gc);
        gc.gridx = 1;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(7, 0, 7, 0);
        if (field instanceof JTextField) styleField((JTextField) field);
        field.setPreferredSize(new Dimension(260, 32));
        card.add(field, gc);
        return row + 1;
    }

    private void styleField(JTextField f) {
        f.setFont(BASE);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(4, 8, 4, 8)));
    }

    private JButton makeButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(BOLD);
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(140, 38));
        return b;
    }

    private void styleTable(JTable t) {
        t.setFont(BASE);
        t.setRowHeight(30);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(226, 232, 240));
        t.setSelectionBackground(new Color(255, 224, 238));
        t.setSelectionForeground(Color.BLACK);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setFont(BOLD);
        t.getTableHeader().setBackground(SIDEBAR);
        t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(0, 34));
        t.setDefaultRenderer(Object.class, new RowRenderer());
    }

    private static class RowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, sel, focus, row, col);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            setFont(BASE);
            if (!sel) {
                setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 250, 255));
                setForeground(Color.BLACK);
            }
            String s = String.valueOf(value);
            if (s.equals("In Stock") || s.equals("Low Stock") || s.equals("Out of Stock")) {
                setFont(BOLD);
                setForeground(s.equals("In Stock") ? TEAL : s.equals("Low Stock") ? AMBER : ROSE);
            }
            return this;
        }
    }

    // =============== ACTIONS ===============

    private void addProduct() {
        try {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String cat = categoryField.getText().trim();
            if (id.isEmpty() || name.isEmpty() || cat.isEmpty())
                throw new IllegalArgumentException("ID, Name and Category are required.");
            double price = Double.parseDouble(priceField.getText().trim());
            int qty = Integer.parseInt(qtyField.getText().trim());
            if (price < 0 || qty < 0)
                throw new IllegalArgumentException("Price and Quantity cannot be negative.");
            manager.addProduct(new Product(id, name, cat, price, qty));
            clearAddForm();
            refreshAll();
            setStatus("Product '" + name + "' added successfully.");
        } catch (NumberFormatException ex) {
            showError("Enter a valid number for Price and a whole number for Quantity.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateStock() {
        try {
            String id = (String) idCombo.getSelectedItem();
            if (id == null) throw new IllegalArgumentException("No product selected.");
            Product p = manager.find(id);
            if (p == null) throw new IllegalArgumentException("Product not found.");
            int amount = Integer.parseInt(amountField.getText().trim());
            if (amount < 0) throw new IllegalArgumentException("Quantity cannot be negative.");
            int newQty;
            switch (opCombo.getSelectedIndex()) {
                case 1:  newQty = p.getQuantity() + amount; break;
                case 2:  newQty = p.getQuantity() - amount; break;
                default: newQty = amount;
            }
            if (newQty < 0) throw new IllegalArgumentException("Not enough stock. Current stock is " + p.getQuantity() + ".");
            manager.updateStock(id, newQty);
            amountField.setText("");
            refreshAll();
            idCombo.setSelectedItem(id);
            showCurrent();
            setStatus("Stock updated for " + id + ". New quantity: " + newQty + ".");
        } catch (NumberFormatException ex) {
            showError("Enter a valid whole number for Quantity.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = invTable.getSelectedRow();
        if (row < 0) { showError("Select a product in the table first."); return; }
        String id = invModel.getValueAt(row, 0).toString();
        int ok = JOptionPane.showConfirmDialog(this, "Delete product " + id + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        manager.deleteProduct(id);
        refreshAll();
        setStatus("Product " + id + " deleted.");
    }

    // =============== REFRESH ===============

    private void refreshAll() {
        refreshInventory();
        refreshDashboard();
        refreshCombo();
    }

    private String statusOf(Product p) {
        if (p.getQuantity() == 0) return "Out of Stock";
        if (p.getQuantity() < 5) return "Low Stock";
        return "In Stock";
    }

    private void refreshInventory() {
        invModel.setRowCount(0);
        boolean availableOnly = filterBox.getSelectedIndex() == 1;
        String q = searchField.getText().trim().toLowerCase();
        List<Product> list = availableOnly ? manager.getAvailable() : manager.getAll();
        int shown = 0;
        for (Product p : list) {
            if (!q.isEmpty() && !(p.getId().toLowerCase().contains(q)
                    || p.getName().toLowerCase().contains(q)
                    || p.getCategory().toLowerCase().contains(q))) continue;
            invModel.addRow(new Object[]{p.getId(), p.getName(), p.getCategory(),
                    p.getPrice(), p.getQuantity(), statusOf(p)});
            shown++;
        }
        setStatus("Showing " + shown + " product(s).");
    }

    private void refreshDashboard() {
        int total = 0, units = 0, low = 0, out = 0;
        attentionModel.setRowCount(0);
        for (Product p : manager.getAll()) {
            total++;
            units += p.getQuantity();
            if (p.getQuantity() < 5) {
                if (p.getQuantity() == 0) out++; else low++;
                attentionModel.addRow(new Object[]{p.getId(), p.getName(), p.getQuantity(), statusOf(p)});
            }
        }
        totalProductsVal.setText(String.valueOf(total));
        totalUnitsVal.setText(String.valueOf(units));
        lowVal.setText(String.valueOf(low));
        outVal.setText(String.valueOf(out));
    }

    private void refreshCombo() {
        comboUpdating = true;
        Object selected = idCombo.getSelectedItem();
        idCombo.removeAllItems();
        for (Product p : manager.getAll()) idCombo.addItem(p.getId());
        if (selected != null) idCombo.setSelectedItem(selected);
        comboUpdating = false;
        showCurrent();
    }

    private void showCurrent() {
        String id = (String) idCombo.getSelectedItem();
        Product p = id == null ? null : manager.find(id);
        currentInfo.setText(p == null ? "No products available"
                : p.getName() + "  -  " + p.getQuantity() + " units");
    }

    private void clearAddForm() {
        idField.setText(""); nameField.setText(""); categoryField.setText("");
        priceField.setText(""); qtyField.setText("");
    }

    private void setStatus(String msg) { statusLabel.setText(msg); }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new InventoryApp().setVisible(true));
    }
}