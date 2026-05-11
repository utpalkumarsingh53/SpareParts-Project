package com.autoparts.ui.admin;

import com.autoparts.dao.ProductDAO;
import com.autoparts.db.DatabaseConnection;
import com.autoparts.model.Product;
import com.autoparts.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.util.List;

public class AdminProductsPanel extends JPanel {
    private ProductDAO productDAO = new ProductDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private Map<Integer, String> categories = new LinkedHashMap<>();

    public AdminProductsPanel() {
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        loadCategories();
        initUI();
    }

    private void loadCategories() {
        try (Connection c = DatabaseConnection.getConnection();
             ResultSet rs = c.createStatement().executeQuery("SELECT id, name FROM categories ORDER BY name")) {
            while (rs.next()) categories.put(rs.getInt("id"), rs.getString("name"));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void initUI() {
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_PANEL);
        bar.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel title = UITheme.createLabel("📦  Product Management", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        searchField = UITheme.createTextField("");
        searchField.setPreferredSize(new Dimension(240, 38));

        JButton searchBtn = UITheme.createSecondaryButton("Search");
        searchBtn.setPreferredSize(new Dimension(90, 38));
        searchBtn.addActionListener(e -> loadProducts(productDAO.searchProducts(searchField.getText().trim())));
        searchField.addActionListener(e -> loadProducts(productDAO.searchProducts(searchField.getText().trim())));

        JButton addBtn = UITheme.createPrimaryButton("➕  Add Product");
        addBtn.setPreferredSize(new Dimension(150, 38));
        addBtn.addActionListener(e -> showProductDialog(null));

        JButton refreshBtn = UITheme.createSecondaryButton("↻");
        refreshBtn.setPreferredSize(new Dimension(46, 38));
        refreshBtn.addActionListener(e -> { searchField.setText(""); loadProducts(productDAO.getAllProducts()); });

        right.add(searchField); right.add(searchBtn);
        right.add(Box.createHorizontalStrut(12));
        right.add(addBtn); right.add(refreshBtn);

        bar.add(title, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JScrollPane buildTable() {
        String[] cols = {"ID", "SKU", "Name", "Category", "Brand", "Price", "Stock", "Threshold", "Status", "Actions"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 9; }
        };
        table = UITheme.createStyledTable(cols);
        table.setModel(tableModel);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setMaxWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(60);
        table.getColumnModel().getColumn(8).setPreferredWidth(90);
        table.getColumnModel().getColumn(9).setPreferredWidth(160);

        table.getColumnModel().getColumn(8).setCellRenderer(new StockStatusRenderer());
        table.getColumnModel().getColumn(9).setCellRenderer(new ActionRenderer());
        table.getColumnModel().getColumn(9).setCellEditor(new ActionEditor(new JCheckBox()));

        loadProducts(productDAO.getAllProducts());

        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleScrollPane(scroll);
        scroll.setBorder(new EmptyBorder(16, 24, 16, 24));
        return scroll;
    }

    private void loadProducts(List<Product> products) {
        tableModel.setRowCount(0);
        for (Product p : products) {
            tableModel.addRow(new Object[]{
                    p.getId(), p.getSku(), p.getName(),
                    p.getCategoryName() != null ? p.getCategoryName() : "—",
                    p.getBrand() != null ? p.getBrand() : "—",
                    "₹" + String.format("%.2f", p.getPrice()),
                    p.getStock(), p.getLowStockThreshold(),
                    p.isLowStock() ? (p.getStock() == 0 ? "OUT" : "LOW") : "OK",
                    "edit|stock|delete"
            });
        }
    }

    void showProductDialog(Product existing) {
        boolean isEdit = existing != null;
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_PANEL);
        form.setPreferredSize(new Dimension(480, 460));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(6,8,6,8); gbc.gridx = 0; gbc.weightx = 1;

        JTextField nameF     = UITheme.createTextField(""); nameF.setPreferredSize(new Dimension(460, 38));
        JTextField skuF      = UITheme.createTextField("");
        JTextField brandF    = UITheme.createTextField("");
        JTextField priceF    = UITheme.createTextField("");
        JTextField stockF    = UITheme.createTextField("");
        JTextField threshF   = UITheme.createTextField("");
        JTextField compatF   = UITheme.createTextField("");
        JTextArea descArea   = new JTextArea(3, 30);
        descArea.setFont(UITheme.FONT_BODY); descArea.setForeground(UITheme.TEXT_PRIMARY);
        descArea.setBackground(UITheme.BG_CARD); descArea.setBorder(new EmptyBorder(8,10,8,10)); descArea.setLineWrap(true);

        JComboBox<String> catCombo = new JComboBox<>(categories.values().toArray(new String[0]));
        catCombo.setFont(UITheme.FONT_BODY); catCombo.setBackground(UITheme.BG_CARD); catCombo.setForeground(UITheme.TEXT_PRIMARY);

        if (isEdit) {
            nameF.setText(existing.getName()); skuF.setText(existing.getSku());
            brandF.setText(existing.getBrand() != null ? existing.getBrand() : "");
            priceF.setText(String.valueOf(existing.getPrice()));
            stockF.setText(String.valueOf(existing.getStock()));
            threshF.setText(String.valueOf(existing.getLowStockThreshold()));
            compatF.setText(existing.getCompatibility() != null ? existing.getCompatibility() : "");
            descArea.setText(existing.getDescription() != null ? existing.getDescription() : "");
            List<String> catNames = new ArrayList<>(categories.values());
            int idx = catNames.indexOf(existing.getCategoryName());
            if (idx >= 0) catCombo.setSelectedIndex(idx);
        }

        Object[][] fields = {
                {"Product Name *", nameF}, {"SKU", skuF}, {"Category", catCombo},
                {"Brand", brandF}, {"Price (₹) *", priceF}, {"Stock Qty *", stockF},
                {"Low Stock Threshold", threshF}, {"Compatibility", compatF}
        };

        for (int i = 0; i < fields.length; i++) {
            gbc.gridy = i * 2;
            form.add(UITheme.createLabel((String)fields[i][0], UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), gbc);
            gbc.gridy = i * 2 + 1;
            form.add((Component)fields[i][1], gbc);
        }
        gbc.gridy = fields.length * 2;
        form.add(UITheme.createLabel("Description", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), gbc);
        gbc.gridy = fields.length * 2 + 1;
        form.add(new JScrollPane(descArea), gbc);

        int result = JOptionPane.showConfirmDialog(this, new JScrollPane(form),
                isEdit ? "Edit Product" : "Add New Product", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameF.getText().trim();
                if (name.isEmpty()) throw new Exception("Product name is required.");
                double price = Double.parseDouble(priceF.getText().trim());
                int stock = Integer.parseInt(stockF.getText().trim());
                int thresh = threshF.getText().trim().isEmpty() ? 10 : Integer.parseInt(threshF.getText().trim());

                Product p = isEdit ? existing : new Product();
                p.setName(name); p.setSku(skuF.getText().trim());
                p.setBrand(brandF.getText().trim()); p.setPrice(price);
                p.setStock(stock); p.setLowStockThreshold(thresh);
                p.setCompatibility(compatF.getText().trim());
                p.setDescription(descArea.getText().trim());

                // Get category id
                List<Integer> catIds = new ArrayList<>(categories.keySet());
                p.setCategoryId(catIds.get(catCombo.getSelectedIndex()));

                boolean ok = isEdit ? productDAO.updateProduct(p) : productDAO.addProduct(p);
                if (ok) {
                    UITheme.showMessage(this, (isEdit ? "Product updated!" : "Product added!"), "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadProducts(productDAO.getAllProducts());
                } else {
                    UITheme.showMessage(this, "Operation failed. Check SKU uniqueness.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                UITheme.showMessage(this, "Invalid number in price/stock/threshold.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                UITheme.showMessage(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    void showStockDialog(int row) {
        List<Product> all = productDAO.getAllProducts();
        if (row >= all.size()) return;

        // Find actual product from table row
        int productId = (Integer) tableModel.getValueAt(row, 0);
        Product p = productDAO.getProductById(productId);
        if (p == null) return;

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_PANEL);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(8,8,8,8); gbc.gridx = 0;

        JTextField newStockF = UITheme.createTextField("");
        newStockF.setText(String.valueOf(p.getStock()));
        newStockF.setPreferredSize(new Dimension(280, 40));

        gbc.gridy = 0; form.add(UITheme.createLabel("Product: " + p.getName(), UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY), gbc);
        gbc.gridy = 1; form.add(UITheme.createLabel("Current Stock: " + p.getStock(), UITheme.FONT_BODY, UITheme.TEXT_SECONDARY), gbc);
        gbc.gridy = 2; form.add(UITheme.createLabel("New Stock Quantity:", UITheme.FONT_SMALL, UITheme.TEXT_MUTED), gbc);
        gbc.gridy = 3; form.add(newStockF, gbc);

        int result = JOptionPane.showConfirmDialog(this, form, "Update Stock", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                int newStock = Integer.parseInt(newStockF.getText().trim());
                if (newStock < 0) throw new Exception("Stock cannot be negative.");
                if (productDAO.updateStock(p.getId(), newStock)) {
                    UITheme.showMessage(this, "Stock updated to " + newStock + " units.", "Updated", JOptionPane.INFORMATION_MESSAGE);
                    loadProducts(productDAO.getAllProducts());
                }
            } catch (NumberFormatException ex) {
                UITheme.showMessage(this, "Please enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                UITheme.showMessage(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    void deleteProduct(int row) {
        int productId = (Integer) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 2);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete product: " + name + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (productDAO.deleteProduct(productId)) {
                loadProducts(productDAO.getAllProducts());
                UITheme.showMessage(this, "Product deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    // Renderers
    static class StockStatusRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JLabel lbl = new JLabel(v != null ? v.toString() : "");
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11)); lbl.setOpaque(true); lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setBorder(new EmptyBorder(4,8,4,8));
            switch (v != null ? v.toString() : "") {
                case "OK"  -> { lbl.setBackground(new Color(39,174,96,40));  lbl.setForeground(UITheme.SUCCESS); }
                case "LOW" -> { lbl.setBackground(new Color(230,126,34,40)); lbl.setForeground(UITheme.WARNING); }
                case "OUT" -> { lbl.setBackground(new Color(192,57,43,40));  lbl.setForeground(UITheme.DANGER); }
                default    -> { lbl.setBackground(UITheme.BG_CARD); lbl.setForeground(UITheme.TEXT_MUTED); }
            }
            if (sel) lbl.setBackground(new Color(255,165,0,30));
            return lbl;
        }
    }

    class ActionRenderer extends JPanel implements TableCellRenderer {
        private JButton editBtn, stockBtn, delBtn;
        public ActionRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 4, 4)); setOpaque(true); setBackground(UITheme.BG_CARD);
            editBtn  = makeBtn("Edit",    UITheme.ACCENT_BLUE);
            stockBtn = makeBtn("Stock",   UITheme.ACCENT_AMBER);
            delBtn   = makeBtn("Delete",  UITheme.DANGER);
            add(editBtn); add(stockBtn); add(delBtn);
        }
        private JButton makeBtn(String txt, Color col) {
            JButton b = new JButton(txt); b.setFont(UITheme.FONT_SMALL); b.setForeground(col);
            b.setBackground(UITheme.BG_PANEL); b.setBorder(BorderFactory.createLineBorder(col, 1));
            b.setPreferredSize(new Dimension(52, 26)); b.setFocusPainted(false); return b;
        }
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            setBackground(sel ? new Color(255,165,0,20) : UITheme.BG_CARD); return this;
        }
    }

    class ActionEditor extends DefaultCellEditor {
        private JPanel panel; private JButton editBtn, stockBtn, delBtn;
        private int editRow;
        public ActionEditor(JCheckBox cb) {
            super(cb);
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4)); panel.setBackground(UITheme.BG_CARD);
            editBtn  = makeBtn("Edit",   UITheme.ACCENT_BLUE);
            stockBtn = makeBtn("Stock",  UITheme.ACCENT_AMBER);
            delBtn   = makeBtn("Delete", UITheme.DANGER);
            editBtn.addActionListener(e  -> { fireEditingStopped(); showEditDialog(editRow); });
            stockBtn.addActionListener(e -> { fireEditingStopped(); showStockDialog(editRow); });
            delBtn.addActionListener(e   -> { fireEditingStopped(); deleteProduct(editRow); });
            panel.add(editBtn); panel.add(stockBtn); panel.add(delBtn);
        }
        private JButton makeBtn(String txt, Color col) {
            JButton b = new JButton(txt); b.setFont(UITheme.FONT_SMALL); b.setForeground(col);
            b.setBackground(UITheme.BG_PANEL); b.setBorder(BorderFactory.createLineBorder(col, 1));
            b.setPreferredSize(new Dimension(52, 26)); b.setFocusPainted(false); return b;
        }
        private void showEditDialog(int row) {
            int productId = (Integer) tableModel.getValueAt(row, 0);
            Product p = productDAO.getProductById(productId);
            if (p != null) showProductDialog(p);
        }
        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int r, int c) { editRow = r; return panel; }
        public Object getCellEditorValue() { return ""; }
    }
}