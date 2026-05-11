package com.autoparts.ui.admin;

import com.autoparts.dao.NotificationDAO;
import com.autoparts.util.*;
import com.autoparts.ui.landing.LandingPage;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Timer;
import java.util.TimerTask;

public class AdminDashboard extends JFrame {
    private JPanel mainContent;
    private JLabel notifBadge;
    private NotificationDAO notifDAO = new NotificationDAO();
    private String activePanel = "dashboard";
    private JPanel sidebarPanel;

    public AdminDashboard() {
        super("AutoPartsMS — Admin Panel");
        setSize(1280, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1050, 660));
        initUI();
        startNotificationPoller();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);
        sidebarPanel = buildSidebar();
        root.add(sidebarPanel, BorderLayout.WEST);
        mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(UITheme.BG_DARK);
        root.add(mainContent, BorderLayout.CENTER);
        showPanel("dashboard");
        setContentPane(root);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UITheme.BG_PANEL); g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(UITheme.BORDER_COLOR); g2.drawLine(getWidth()-1,0,getWidth()-1,getHeight());
                g2.dispose();
            }
        };
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        // Logo
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        logoPanel.setOpaque(false); logoPanel.setMaximumSize(new Dimension(230, 64));
        JLabel gear = new JLabel("⚙️"); gear.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JLabel lbl = UITheme.createLabel("Admin Panel", UITheme.FONT_HEADING, UITheme.ACCENT_AMBER);
        logoPanel.add(gear); logoPanel.add(lbl);
        sidebar.add(logoPanel);

        // Admin info card
        JPanel card = UITheme.createCard();
        card.setMaximumSize(new Dimension(210, 78));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel nameL = UITheme.createLabel("🔑 " + SessionManager.getCurrentUser().getName(), UITheme.FONT_BODY, UITheme.TEXT_PRIMARY);
        JLabel emailL = UITheme.createLabel(SessionManager.getCurrentUser().getEmail(), UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        JLabel roleTag = new JLabel(" ADMIN ");
        roleTag.setFont(UITheme.FONT_SMALL); roleTag.setForeground(UITheme.BG_DARK);
        roleTag.setOpaque(true); roleTag.setBackground(UITheme.ACCENT_AMBER);
        roleTag.setBorder(new EmptyBorder(2,6,2,6));
        card.add(nameL); card.add(Box.createVerticalStrut(3)); card.add(emailL); card.add(Box.createVerticalStrut(4)); card.add(roleTag);
        JPanel cardWrap = new JPanel(new FlowLayout(FlowLayout.CENTER)); cardWrap.setOpaque(false);
        cardWrap.add(card); sidebar.add(cardWrap);
        sidebar.add(Box.createVerticalStrut(10));

        // Nav items: icon, label, panelId
        String[][] navItems = {
                {"📊","Dashboard","dashboard"},
                {"📦","Products","products"},
                {"📋","Orders","orders"},
                {"🔔","Notifications","notifications"},
                {"👥","Customers","customers"}
        };

        for (String[] item : navItems) {
            JPanel btn = buildNavBtn(item[0], item[1], item[2]);
            sidebar.add(btn);
        }

        sidebar.add(Box.createVerticalGlue());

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

    private JPanel buildNavBtn(String icon, String label, String panelId) {
        JPanel btn = new JPanel(new BorderLayout()) {
            private boolean hover = false;
            {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                    public void mouseClicked(MouseEvent e) { showPanel(panelId); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                boolean active = activePanel.equals(panelId);
                if (active) {
                    g2.setColor(new Color(255,165,0,25)); g2.fillRect(0,0,getWidth(),getHeight());
                    g2.setColor(UITheme.ACCENT_AMBER); g2.setStroke(new BasicStroke(3f));
                    g2.drawLine(0, 4, 0, getHeight()-4);
                } else if (hover) {
                    g2.setColor(new Color(255,255,255,8)); g2.fillRect(0,0,getWidth(),getHeight());
                }
                g2.dispose(); super.paintComponent(g);
            }
        };
        btn.setOpaque(false); btn.setMaximumSize(new Dimension(230, 48));
        btn.setPreferredSize(new Dimension(230, 48));
        btn.setBorder(new EmptyBorder(0, 16, 0, 16));

        JPanel inner = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        inner.setOpaque(false);
        JLabel ic = new JLabel(icon); ic.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        JLabel tx = UITheme.createLabel(label, UITheme.FONT_BODY, activePanel.equals(panelId) ? UITheme.ACCENT_AMBER : UITheme.TEXT_SECONDARY);
        inner.add(ic); inner.add(tx);

        // Notification badge
        if ("notifications".equals(panelId)) {
            notifBadge = new JLabel();
            notifBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
            notifBadge.setForeground(UITheme.BG_DARK);
            notifBadge.setOpaque(true); notifBadge.setBackground(UITheme.DANGER);
            notifBadge.setBorder(new EmptyBorder(2,5,2,5));
            updateNotifBadge();
            inner.add(notifBadge);
        }
        btn.add(inner, BorderLayout.CENTER);
        return btn;
    }

    public void showPanel(String panel) {
        activePanel = panel;
        mainContent.removeAll();
        switch (panel) {
            case "dashboard"    -> mainContent.add(new AdminOverviewPanel(), BorderLayout.CENTER);
            case "products"     -> mainContent.add(new AdminProductsPanel(), BorderLayout.CENTER);
            case "orders"       -> mainContent.add(new AdminOrdersPanel(), BorderLayout.CENTER);
            case "notifications"-> { mainContent.add(new AdminNotificationsPanel(), BorderLayout.CENTER); updateNotifBadge(); }
            case "customers"    -> mainContent.add(new AdminCustomersPanel(), BorderLayout.CENTER);
        }
        mainContent.revalidate(); mainContent.repaint();
        sidebarPanel.repaint();
    }

    private void updateNotifBadge() {
        if (notifBadge == null) return;
        int count = notifDAO.getUnreadCount();
        SwingUtilities.invokeLater(() -> {
            notifBadge.setText(count > 0 ? " " + count + " " : "");
            notifBadge.setVisible(count > 0);
        });
    }

    private void startNotificationPoller() {
        Timer t = new Timer(true);
        t.scheduleAtFixedRate(new TimerTask() {
            public void run() { updateNotifBadge(); }
        }, 5000, 10000);
    }
}