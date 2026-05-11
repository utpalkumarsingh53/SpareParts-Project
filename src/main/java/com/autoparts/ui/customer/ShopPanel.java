package com.autoparts.ui.customer;

import com.autoparts.dao.ProductDAO;
import com.autoparts.model.Product;
import com.autoparts.util.SessionManager;
import com.autoparts.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class ShopPanel extends JPanel {
    private ProductDAO productDAO;
    private CustomerDashboard dashboard;
    private JPanel productGrid;
    private JTextField searchField;
    private JLabel cartCountLbl;

    public ShopPanel(ProductDAO productDAO, CustomerDashboard dashboard) {
        this.productDAO = productDAO;
        this.dashboard = dashboard;
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        add(buildTopBar(), BorderLayout.NORTH);
        productGrid = new JPanel(new GridLayout(0, 3, 16, 16));
        productGrid.setBackground(UITheme.BG_DARK);
        productGrid.setBorder(new EmptyBorder(0, 24, 24, 24));
        JScrollPane scroll = new JScrollPane(productGrid);
        UITheme.styleScrollPane(scroll);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        loadProducts(productDAO.getAllProducts());
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_PANEL);
        bar.setBorder(new EmptyBorder(16, 24, 16, 24));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        JLabel title = UITheme.createLabel("🛍️  Shop Parts", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        left.add(title);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        searchField = UITheme.createTextField("Search parts...");
        searchField.setPreferredSize(new Dimension(280, 38));
        JButton searchBtn = UITheme.createPrimaryButton("Search");
        searchBtn.setPreferredSize(new Dimension(100, 38));
        searchBtn.addActionListener(e -> doSearch());
        searchField.addActionListener(e -> doSearch());

        JButton cartBtn = UITheme.createSecondaryButton("🛒 Cart");
        cartBtn.setPreferredSize(new Dimension(110, 38));
        cartBtn.addActionListener(e -> dashboard.navigateTo("cart"));
        cartCountLbl = UITheme.createLabel("  " + SessionManager.getCartCount() + " items", UITheme.FONT_SMALL, UITheme.ACCENT_AMBER);

        right.add(searchField); right.add(searchBtn);
        right.add(Box.createHorizontalStrut(16));
        right.add(cartBtn); right.add(cartCountLbl);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        // Separator
        JPanel sep = new JPanel();
        sep.setBackground(UITheme.BORDER_COLOR);
        sep.setPreferredSize(new Dimension(0, 1));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(bar, BorderLayout.CENTER);
        wrapper.add(sep, BorderLayout.SOUTH);
        return wrapper;
    }

    private void doSearch() {
        String q = searchField.getText().trim();
        List<Product> results = q.isEmpty() ? productDAO.getAllProducts() : productDAO.searchProducts(q);
        loadProducts(results);
    }

    private void loadProducts(List<Product> products) {
        productGrid.removeAll();
        if (products.isEmpty()) {
            JLabel noResults = UITheme.createLabel("No products found.", UITheme.FONT_HEADING, UITheme.TEXT_MUTED);
            noResults.setHorizontalAlignment(SwingConstants.CENTER);
            productGrid.setLayout(new BorderLayout());
            productGrid.add(noResults, BorderLayout.CENTER);
        } else {
            productGrid.setLayout(new GridLayout(0, 3, 16, 16));
            for (Product p : products) productGrid.add(buildProductCard(p));
        }
        productGrid.revalidate();
        productGrid.repaint();
    }

    private JPanel buildProductCard(Product p) {
        JPanel card = new JPanel() {
            private boolean hover = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover ? UITheme.BG_CARD_HOVER : UITheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(hover ? UITheme.ACCENT_AMBER : UITheme.BORDER_COLOR);
                g2.setStroke(new BasicStroke(hover ? 2f : 1f));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 14, 14);
                g2.dispose(); super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(18, 18, 18, 18));
        card.setPreferredSize(new Dimension(0, 240));

        // Top section
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel catRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        catRow.setOpaque(false);
        JLabel catLbl = new JLabel(p.getCategoryName() != null ? p.getCategoryName() : "Part");
        catLbl.setFont(UITheme.FONT_SMALL); catLbl.setForeground(UITheme.ACCENT_AMBER);
        catLbl.setOpaque(true); catLbl.setBackground(new Color(255, 165, 0, 20));
        catLbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255,165,0,50)), new EmptyBorder(2,6,2,6)));
        catRow.add(catLbl);

        JLabel nameLbl = new JLabel("<html><b>" + p.getName() + "</b></html>");
        nameLbl.setFont(UITheme.FONT_HEADING); nameLbl.setForeground(UITheme.TEXT_PRIMARY);

        JLabel brandLbl = UITheme.createLabel("Brand: " + (p.getBrand() != null ? p.getBrand() : "—"), UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        JLabel skuLbl = UITheme.createLabel("SKU: " + (p.getSku() != null ? p.getSku() : "—"), UITheme.FONT_SMALL, UITheme.TEXT_MUTED);

        JTextArea descArea = new JTextArea(p.getDescription() != null ? p.getDescription() : "");
        descArea.setFont(UITheme.FONT_SMALL); descArea.setForeground(UITheme.TEXT_SECONDARY);
        descArea.setOpaque(false); descArea.setEditable(false); descArea.setLineWrap(true); descArea.setWrapStyleWord(true);
        descArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        top.add(catRow); top.add(Box.createVerticalStrut(8));
        top.add(nameLbl); top.add(Box.createVerticalStrut(4));
        top.add(brandLbl); top.add(Box.createVerticalStrut(2)); top.add(skuLbl);
        top.add(Box.createVerticalStrut(6)); top.add(descArea);

        // Bottom section
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel priceLbl = UITheme.createLabel("₹" + String.format("%.0f", p.getPrice()), UITheme.FONT_TITLE, UITheme.ACCENT_AMBER);

        boolean inStock = p.getStock() > 0;
        Color stockColor = p.isLowStock() ? UITheme.WARNING : UITheme.SUCCESS;
        JLabel stockLbl = UITheme.createLabel(
                inStock ? "● In Stock (" + p.getStock() + ")" : "● Out of Stock",
                UITheme.FONT_SMALL, inStock ? stockColor : UITheme.DANGER);

        JPanel priceStock = new JPanel(new GridLayout(2,1,0,2));
        priceStock.setOpaque(false);
        priceStock.add(priceLbl); priceStock.add(stockLbl);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btnPanel.setOpaque(false);

        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, Math.max(1, p.getStock()), 1));
        qtySpinner.setPreferredSize(new Dimension(55, 34));
        qtySpinner.setBackground(UITheme.BG_CARD);
        qtySpinner.setForeground(UITheme.TEXT_PRIMARY);

        JButton addBtn = UITheme.createPrimaryButton("Add to Cart");
        addBtn.setPreferredSize(new Dimension(120, 36));
        addBtn.setEnabled(inStock);
        if (!inStock) addBtn.setForeground(UITheme.TEXT_MUTED);

        addBtn.addActionListener(e -> {
            int qty = (Integer) qtySpinner.getValue();
            SessionManager.addToCart(p, qty);
            cartCountLbl.setText("  " + SessionManager.getCartCount() + " items");
            showAddedFeedback(addBtn);
        });

        btnPanel.add(qtySpinner); btnPanel.add(addBtn);

        bottom.add(priceStock, BorderLayout.WEST);
        bottom.add(btnPanel, BorderLayout.EAST);

        card.add(top, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void showAddedFeedback(JButton btn) {
        String orig = btn.getText();
        btn.setText("✓ Added!");
        btn.setEnabled(false);
        Timer t = new Timer(1200, e -> { btn.setText(orig); btn.setEnabled(true); });
        t.setRepeats(false); t.start();
    }
}