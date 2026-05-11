package com.autoparts.ui.customer;

import com.autoparts.util.*;
import com.autoparts.dao.*;
import com.autoparts.model.*;
import com.autoparts.ui.landing.LandingPage;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class CustomerDashboard extends JFrame {
    private JPanel mainContent;
    private JLabel cartBadge;
    private ProductDAO productDAO = new ProductDAO();
    private OrderDAO orderDAO = new OrderDAO();
    private String activePanel = "shop";

    public CustomerDashboard() {
        super("AutoPartsMS — " + SessionManager.getCurrentUser().getName());
        setSize(1280, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 660));
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);
        root.add(buildSidebar(), BorderLayout.WEST);
        mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(UITheme.BG_DARK);
        root.add(mainContent, BorderLayout.CENTER);
        showPanel("shop");
        setContentPane(root);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UITheme.BG_PANEL);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UITheme.BORDER_COLOR);
                g2.drawLine(getWidth()-1, 0, getWidth()-1, getHeight());
                g2.dispose();
            }
        };
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(0, 0, 0, 0));

        // Logo
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        logoPanel.setOpaque(false); logoPanel.setPreferredSize(new Dimension(230, 64));
        logoPanel.setMaximumSize(new Dimension(230, 64));
        JLabel gear = new JLabel("⚙️"); gear.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JLabel lbl = UITheme.createLabel("AutoPartsMS", UITheme.FONT_HEADING, UITheme.ACCENT_AMBER);
        logoPanel.add(gear); logoPanel.add(lbl);
        sidebar.add(logoPanel);

        // User info
        JPanel userPanel = UITheme.createCard();
        userPanel.setMaximumSize(new Dimension(210, 80));
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));
        JLabel userName = UITheme.createLabel("👤 " + SessionManager.getCurrentUser().getName(), UITheme.FONT_BODY, UITheme.TEXT_PRIMARY);
        JLabel userEmail = UITheme.createLabel(SessionManager.getCurrentUser().getEmail(), UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        JLabel roleTag = UITheme.createLabel(" CUSTOMER ", UITheme.FONT_SMALL, UITheme.ACCENT_AMBER);
        roleTag.setOpaque(true); roleTag.setBackground(new Color(255,165,0,20));
        userPanel.add(userName); userPanel.add(Box.createVerticalStrut(3)); userPanel.add(userEmail); userPanel.add(Box.createVerticalStrut(4)); userPanel.add(roleTag);
        JPanel userWrap = new JPanel(new FlowLayout(FlowLayout.CENTER)); userWrap.setOpaque(false);
        userWrap.add(userPanel); sidebar.add(userWrap);
        sidebar.add(Box.createVerticalStrut(10));

        // Nav items
        String[][] navItems = {{"🛍️","Shop Parts","shop"},{"🛒","My Cart","cart"},{"📦","My Orders","orders"},{"👤","Profile","profile"}};
        for (String[] item : navItems) {
            JPanel btn = UITheme.createSidebarButton(item[0], item[1], activePanel.equals(item[2]));
            btn.setMaximumSize(new Dimension(230, 48));
            String panelId = item[2];
            btn.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { showPanel(panelId); refreshSidebar(sidebar, navItems, panelId); }
                public void mouseEntered(MouseEvent e) { btn.setBackground(UITheme.BG_CARD_HOVER); btn.repaint(); }
                public void mouseExited(MouseEvent e) { btn.setBackground(null); btn.repaint(); }
            });
            sidebar.add(btn);
        }

        sidebar.add(Box.createVerticalGlue());

        // Logout
        JPanel logoutBtn = UITheme.createSidebarButton("🚪", "Logout", false);
        logoutBtn.setMaximumSize(new Dimension(230, 48));
        logoutBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                SessionManager.logout();
                dispose();
                new LandingPage().setVisible(true);
            }
        });
        sidebar.add(logoutBtn);
        sidebar.add(Box.createVerticalStrut(16));
        return sidebar;
    }

    private void refreshSidebar(JPanel sidebar, String[][] navItems, String panelId) {
        activePanel = panelId;
        sidebar.revalidate(); sidebar.repaint();
    }

    private void showPanel(String panel) {
        activePanel = panel;
        mainContent.removeAll();
        switch (panel) {
            case "shop"   -> mainContent.add(new ShopPanel(productDAO, this), BorderLayout.CENTER);
            case "cart"   -> mainContent.add(new CartPanel(orderDAO, this), BorderLayout.CENTER);
            case "orders" -> mainContent.add(new CustomerOrdersPanel(orderDAO), BorderLayout.CENTER);
            case "profile"-> mainContent.add(buildProfilePanel(), BorderLayout.CENTER);
        }
        mainContent.revalidate(); mainContent.repaint();
    }

    public void refreshCart() { if ("cart".equals(activePanel)) showPanel("cart"); }
    public void navigateTo(String panel) { showPanel(panel); }

    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_DARK);
        JPanel card = UITheme.createCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(420, 320));
        User u = SessionManager.getCurrentUser();
        card.add(UITheme.createLabel("👤 My Profile", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY));
        card.add(Box.createVerticalStrut(20));
        card.add(UITheme.createLabel("Name: " + u.getName(), UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
        card.add(Box.createVerticalStrut(10));
        card.add(UITheme.createLabel("Email: " + u.getEmail(), UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
        card.add(Box.createVerticalStrut(10));
        card.add(UITheme.createLabel("Phone: " + (u.getPhone() != null ? u.getPhone() : "—"), UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
        card.add(Box.createVerticalStrut(10));
        card.add(UITheme.createLabel("Role: Customer", UITheme.FONT_BODY, UITheme.ACCENT_AMBER));
        panel.add(card);
        return panel;
    }
}