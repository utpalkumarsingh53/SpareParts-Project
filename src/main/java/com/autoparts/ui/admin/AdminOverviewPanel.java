package com.autoparts.ui.admin;

import com.autoparts.dao.*;
import com.autoparts.model.*;
import com.autoparts.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class AdminOverviewPanel extends JPanel {
    private ProductDAO productDAO = new ProductDAO();
    private OrderDAO orderDAO = new OrderDAO();
    private UserDAO userDAO = new UserDAO();
    private NotificationDAO notifDAO = new NotificationDAO();

    public AdminOverviewPanel() {
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_PANEL);
        header.setBorder(new EmptyBorder(18, 24, 18, 24));
        header.add(UITheme.createLabel("📊  Dashboard Overview", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY), BorderLayout.WEST);
        JLabel timeLbl = UITheme.createLabel(java.time.LocalDateTime.now().toString().substring(0, 16).replace("T", "  "), UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        header.add(timeLbl, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(buildBody());
        UITheme.styleScrollPane(scroll);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildBody() {
        JPanel body = new JPanel();
        body.setBackground(UITheme.BG_DARK);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Stats row
        List<Product> allProducts = productDAO.getAllProducts();
        List<Order> allOrders = orderDAO.getAllOrders();
        List<User> customers = userDAO.getAllCustomers();
        List<Product> lowStock = productDAO.getLowStockProducts();
        int unread = notifDAO.getUnreadCount();

        double totalRevenue = allOrders.stream().mapToDouble(Order::getTotalAmount).sum();
        long pendingOrders = allOrders.stream().filter(o -> o.getStatus() == Order.Status.PENDING).count();

        JPanel statsRow = new JPanel(new GridLayout(1, 5, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        statsRow.add(buildStatCard("📦", "Total Products", String.valueOf(allProducts.size()), UITheme.ACCENT_AMBER));
        statsRow.add(buildStatCard("🛒", "Total Orders", String.valueOf(allOrders.size()), UITheme.ACCENT_BLUE));
        statsRow.add(buildStatCard("👥", "Customers", String.valueOf(customers.size()), UITheme.SUCCESS));
        statsRow.add(buildStatCard("⚠️", "Low Stock", String.valueOf(lowStock.size()), lowStock.isEmpty() ? UITheme.SUCCESS : UITheme.WARNING));
        statsRow.add(buildStatCard("💰", "Revenue", "₹" + String.format("%.0f", totalRevenue), UITheme.ACCENT_GOLD));

        body.add(statsRow);
        body.add(Box.createVerticalStrut(24));

        // Two-column section
        JPanel midRow = new JPanel(new GridLayout(1, 2, 20, 0));
        midRow.setOpaque(false);
        midRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        // Recent orders
        midRow.add(buildRecentOrdersCard(allOrders));

        // Low stock alerts
        midRow.add(buildLowStockCard(lowStock));

        body.add(midRow);
        body.add(Box.createVerticalStrut(24));

        // Quick actions
        body.add(buildQuickActionsCard());

        return body;
    }

    private JPanel buildStatCard(String icon, String label, String value, Color color) {
        JPanel card = UITheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(0, 100));

        JLabel ic = new JLabel(icon); ic.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24)); ic.setAlignmentX(0f);
        JLabel val = new JLabel(value); val.setFont(new Font("Segoe UI", Font.BOLD, 28)); val.setForeground(color); val.setAlignmentX(0f);
        JLabel lbl = UITheme.createLabel(label, UITheme.FONT_SMALL, UITheme.TEXT_MUTED); lbl.setAlignmentX(0f);

        // Top bar
        JPanel colorBar = new JPanel();
        colorBar.setBackground(color); colorBar.setOpaque(true);
        colorBar.setPreferredSize(new Dimension(0, 3)); colorBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 3));

        JPanel inner = new JPanel();
        inner.setOpaque(false); inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.add(ic); inner.add(Box.createVerticalStrut(6)); inner.add(val); inner.add(Box.createVerticalStrut(4)); inner.add(lbl);
        inner.setAlignmentX(0f);

        card.removeAll();
        card.setLayout(new BorderLayout());
        card.add(colorBar, BorderLayout.NORTH);
        JPanel pad = new JPanel(); pad.setOpaque(false); pad.setLayout(new BoxLayout(pad, BoxLayout.Y_AXIS));
        pad.setBorder(new EmptyBorder(12,14,12,14));
        pad.add(ic); pad.add(Box.createVerticalStrut(6)); pad.add(val); pad.add(Box.createVerticalStrut(2)); pad.add(lbl);
        card.add(pad, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRecentOrdersCard(List<Order> orders) {
        JPanel card = UITheme.createCard();
        card.setLayout(new BorderLayout(0, 10));
        card.add(UITheme.createLabel("🕐  Recent Orders", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY), BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setOpaque(false); list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        int count = Math.min(orders.size(), 6);
        for (int i = 0; i < count; i++) {
            Order o = orders.get(i);
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false); row.setBorder(new EmptyBorder(5, 0, 5, 0));

            JLabel left = UITheme.createLabel("#" + o.getId() + "  " + o.getUserName(), UITheme.FONT_BODY, UITheme.TEXT_PRIMARY);
            JLabel right = UITheme.createLabel(o.getStatus().name(), UITheme.FONT_SMALL, getStatusColor(o.getStatus()));
            JLabel amt = UITheme.createLabel("₹" + String.format("%.0f", o.getTotalAmount()), UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY);

            JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); rightPanel.setOpaque(false);
            rightPanel.add(amt); rightPanel.add(right);
            row.add(left, BorderLayout.WEST); row.add(rightPanel, BorderLayout.EAST);

            // divider
            JPanel div = new JPanel(); div.setBackground(UITheme.BORDER_COLOR);
            div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

            list.add(row);
            if (i < count-1) list.add(div);
        }
        if (orders.isEmpty()) list.add(UITheme.createLabel("No orders yet.", UITheme.FONT_BODY, UITheme.TEXT_MUTED));

        card.add(list, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildLowStockCard(List<Product> lowStock) {
        JPanel card = UITheme.createCard();
        card.setLayout(new BorderLayout(0, 10));
        JLabel title = UITheme.createLabel("⚠️  Low Stock Alerts", UITheme.FONT_HEADING,
                lowStock.isEmpty() ? UITheme.SUCCESS : UITheme.WARNING);
        card.add(title, BorderLayout.NORTH);

        JPanel list = new JPanel(); list.setOpaque(false); list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        if (lowStock.isEmpty()) {
            list.add(UITheme.createLabel("✅ All products are well-stocked!", UITheme.FONT_BODY, UITheme.SUCCESS));
        } else {
            int count = Math.min(lowStock.size(), 6);
            for (int i = 0; i < count; i++) {
                Product p = lowStock.get(i);
                JPanel row = new JPanel(new BorderLayout()); row.setOpaque(false); row.setBorder(new EmptyBorder(5,0,5,0));
                JLabel nm = UITheme.createLabel(p.getName(), UITheme.FONT_BODY, UITheme.TEXT_PRIMARY);
                Color sc = p.getStock() == 0 ? UITheme.DANGER : UITheme.WARNING;
                JLabel st = UITheme.createLabel("Stock: " + p.getStock() + " / " + p.getLowStockThreshold(), UITheme.FONT_SMALL, sc);
                row.add(nm, BorderLayout.WEST); row.add(st, BorderLayout.EAST);
                JPanel div = new JPanel(); div.setBackground(UITheme.BORDER_COLOR); div.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                list.add(row);
                if (i < count-1) list.add(div);
            }
        }
        card.add(list, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildQuickActionsCard() {
        JPanel card = UITheme.createCard();
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        card.setLayout(new BorderLayout(0, 10));
        card.add(UITheme.createLabel("⚡  Quick Actions", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY), BorderLayout.NORTH);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        btnRow.setOpaque(false);

        String[][] actions = {{"➕ Add Product","products"},{"📋 View Orders","orders"},{"🔔 Notifications","notifications"},{"👥 Customers","customers"}};
        AdminDashboard parent = (AdminDashboard) SwingUtilities.getWindowAncestor(this);
        for (String[] a : actions) {
            JButton btn = UITheme.createSecondaryButton(a[0]);
            btn.setPreferredSize(new Dimension(160, 38));
            if (parent != null) btn.addActionListener(e -> parent.showPanel(a[1]));
            btnRow.add(btn);
        }
        card.add(btnRow, BorderLayout.CENTER);
        return card;
    }

    private Color getStatusColor(Order.Status s) {
        return switch (s) {
            case PENDING    -> UITheme.WARNING;
            case CONFIRMED  -> UITheme.ACCENT_BLUE;
            case PROCESSING -> new Color(155, 89, 182);
            case SHIPPED    -> UITheme.TEXT_SECONDARY;
            case DELIVERED  -> UITheme.SUCCESS;
            case CANCELLED  -> UITheme.DANGER;
        };
    }
}