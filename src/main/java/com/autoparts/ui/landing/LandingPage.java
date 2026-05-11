package com.autoparts.ui.landing;

import com.autoparts.util.UITheme;
import com.autoparts.util.SessionManager;
import com.autoparts.ui.auth.LoginDialog;
import com.autoparts.ui.customer.CustomerDashboard;
import com.autoparts.ui.admin.AdminDashboard;
import com.autoparts.dao.ProductDAO;
import com.autoparts.model.Product;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class LandingPage extends JFrame {
    private ProductDAO productDAO = new ProductDAO();
    private int heroAnimOffset = 0;
    private JPanel productGrid;

    public LandingPage() {
        super("AutoPartsMS - Automobile Spare Parts Management System");
        UITheme.applyGlobalTheme();
        setSize(1280, 820);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(960, 640));
        initUI();
        startAnimation();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_DARK);

        root.add(buildNavbar(), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(buildContent());
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setBackground(UITheme.BG_DARK);
        root.add(UITheme.styleScrollPane(scroll), BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildNavbar() {
        JPanel nav = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(15, 17, 23, 230));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UITheme.BORDER_COLOR);
                g2.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
                g2.dispose();
            }
        };
        nav.setOpaque(false);
        nav.setPreferredSize(new Dimension(0, 64));
        nav.setBorder(new EmptyBorder(0, 28, 0, 28));

        // Logo
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        logo.setOpaque(false);
        JLabel gearIcon = new JLabel("⚙️");
        gearIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        JLabel logoText = UITheme.createLabel("AutoParts", UITheme.FONT_HEADING, UITheme.ACCENT_AMBER);
        JLabel logoMS = UITheme.createLabel("MS", UITheme.FONT_HEADING, UITheme.TEXT_MUTED);
        logo.add(gearIcon); logo.add(logoText); logo.add(logoMS);

        // Nav links
        JPanel links = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 0));
        links.setOpaque(false);
        for (String link : new String[]{"Home", "Products", "About", "Contact"}) {
            JLabel lbl = UITheme.createLabel(link, UITheme.FONT_BODY, UITheme.TEXT_SECONDARY);
            lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            lbl.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { lbl.setForeground(UITheme.ACCENT_AMBER); }
                public void mouseExited(MouseEvent e) { lbl.setForeground(UITheme.TEXT_SECONDARY); }
            });
            links.add(lbl);
        }

        // Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton loginBtn = UITheme.createSecondaryButton("Sign In");
        loginBtn.setPreferredSize(new Dimension(100, 36));
        loginBtn.addActionListener(e -> showLogin());
        JButton shopBtn = UITheme.createPrimaryButton("Shop Now");
        shopBtn.setPreferredSize(new Dimension(110, 36));
        shopBtn.addActionListener(e -> showLogin());
        actions.add(loginBtn); actions.add(shopBtn);

        nav.add(logo, BorderLayout.WEST);
        nav.add(links, BorderLayout.CENTER);
        nav.add(actions, BorderLayout.EAST);
        return nav;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UITheme.BG_DARK);

        content.add(buildHeroSection());
        content.add(buildStatsBar());
        content.add(buildFeaturesSection());
        content.add(buildProductsSection());
        content.add(buildCTASection());
        content.add(buildFooter());
        return content;
    }

    private JPanel buildHeroSection() {
        JPanel hero = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Gradient background
                GradientPaint gp = new GradientPaint(0, 0, UITheme.BG_DARK, getWidth(), getHeight(), new Color(25, 30, 45));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Animated grid lines
                g2.setColor(new Color(255, 165, 0, 15));
                g2.setStroke(new BasicStroke(1f));
                for (int x = heroAnimOffset % 60; x < getWidth(); x += 60) g2.drawLine(x, 0, x, getHeight());
                for (int y = heroAnimOffset % 60; y < getHeight(); y += 60) g2.drawLine(0, y, getWidth(), y);
                // Glowing circle
                int cx = getWidth() * 3/4, cy = getHeight()/2;
                for (int r = 300; r > 0; r -= 30) {
                    float alpha = (300 - r) / 3000f;
                    g2.setColor(new Color(255, 165, 0, (int)(alpha * 255)));
                    g2.drawOval(cx - r, cy - r, r*2, r*2);
                }
                g2.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setPreferredSize(new Dimension(0, 520));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 520));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.weightx = 0.55; gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 60, 0, 20);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel badge = new JLabel("  🔧  TRUSTED BY 5000+ CUSTOMERS  ");
        badge.setFont(UITheme.FONT_SMALL); badge.setForeground(UITheme.ACCENT_AMBER);
        badge.setOpaque(true); badge.setBackground(new Color(255, 165, 0, 25));
        badge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 165, 0, 60), 1),
                new EmptyBorder(4, 8, 4, 8)));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel h1a = new JLabel("Premium Auto Parts");
        h1a.setFont(new Font("Segoe UI", Font.BOLD, 46));
        h1a.setForeground(UITheme.TEXT_PRIMARY);
        h1a.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel h1b = new JLabel("Delivered Fast");
        h1b.setFont(new Font("Segoe UI", Font.BOLD, 46));
        h1b.setForeground(UITheme.ACCENT_AMBER);
        h1b.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea desc = new JTextArea("Your one-stop destination for genuine automobile spare parts. \nFrom engine components to body parts, we stock everything your vehicle needs.");
        desc.setFont(UITheme.FONT_BODY); desc.setForeground(UITheme.TEXT_SECONDARY);
        desc.setOpaque(false); desc.setEditable(false); desc.setWrapStyleWord(true); desc.setLineWrap(true);
        desc.setMaximumSize(new Dimension(480, 80));
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        btnRow.setOpaque(false); btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton exploreBtn = UITheme.createPrimaryButton("🛒  Shop Now");
        exploreBtn.setPreferredSize(new Dimension(150, 46));
        exploreBtn.addActionListener(e -> showLogin());
        JButton adminBtn = UITheme.createSecondaryButton("🔑  Admin Login");
        adminBtn.setPreferredSize(new Dimension(150, 46));
        adminBtn.addActionListener(e -> showLogin());
        btnRow.add(exploreBtn); btnRow.add(adminBtn);

        textPanel.add(badge); textPanel.add(Box.createVerticalStrut(18));
        textPanel.add(h1a); textPanel.add(h1b); textPanel.add(Box.createVerticalStrut(16));
        textPanel.add(desc); textPanel.add(Box.createVerticalStrut(28));
        textPanel.add(btnRow);

        hero.add(textPanel, gbc);

        // Right: feature cards
        gbc.gridx = 1; gbc.weightx = 0.45; gbc.insets = new Insets(0, 0, 0, 60);
        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 12, 12));
        cardsPanel.setOpaque(false);
        String[][] features = {{"🔧","Engine Parts","500+ SKUs"},{"🛑","Brakes","OEM Quality"},{"⚡","Electrical","Top Brands"},{"⚙️","Transmission","All Models"}};
        for (String[] f : features) {
            JPanel card = createMiniCard(f[0], f[1], f[2]);
            cardsPanel.add(card);
        }
        hero.add(cardsPanel, gbc);
        return hero;
    }

    private JPanel createMiniCard(String icon, String title, String sub) {
        JPanel card = new JPanel() {
            private boolean hover = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover ? UITheme.BG_CARD_HOVER : UITheme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(hover ? UITheme.ACCENT_AMBER : UITheme.BORDER_COLOR);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        card.setPreferredSize(new Dimension(150, 110));
        JLabel ic = new JLabel(icon); ic.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26)); ic.setAlignmentX(0.5f);
        JLabel t = UITheme.createLabel(title, UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY); t.setAlignmentX(0.5f);
        JLabel s = UITheme.createLabel(sub, UITheme.FONT_SMALL, UITheme.TEXT_MUTED); s.setAlignmentX(0.5f);
        card.add(ic); card.add(Box.createVerticalStrut(6)); card.add(t); card.add(Box.createVerticalStrut(2)); card.add(s);
        return card;
    }

    private JPanel buildStatsBar() {
        JPanel bar = new JPanel(new GridLayout(1, 4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, new Color(255,165,0,200), getWidth(), 0, new Color(255,140,0,200));
                g2.setPaint(gp); g2.fillRect(0, 0, getWidth(), getHeight()); g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        bar.setPreferredSize(new Dimension(0, 80));
        bar.setBorder(new EmptyBorder(10, 0, 10, 0));

        String[][] stats = {{"12+","Product Categories"},{"500+","Parts in Stock"},{"5000+","Happy Customers"},{"24/7","Support Available"}};
        for (String[] s : stats) {
            JPanel cell = new JPanel(new GridLayout(2,1,0,2)); cell.setOpaque(false);
            JLabel val = UITheme.createLabel(s[0], new Font("Segoe UI", Font.BOLD, 26), UITheme.BG_DARK);
            val.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel lbl = UITheme.createLabel(s[1], UITheme.FONT_SMALL, new Color(30,20,5));
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            cell.add(val); cell.add(lbl);
            bar.add(cell);
        }
        return bar;
    }

    private JPanel buildFeaturesSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(UITheme.BG_DARK);
        section.setBorder(new EmptyBorder(60, 60, 40, 60));

        JLabel heading = UITheme.createLabel("Why Choose AutoPartsMS?", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        heading.setHorizontalAlignment(SwingConstants.CENTER);
        heading.setBorder(new EmptyBorder(0, 0, 40, 0));
        section.add(heading, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 4, 20, 0));
        grid.setBackground(UITheme.BG_DARK);
        String[][] feats = {
                {"🏆","Genuine Parts","100% authentic OEM and aftermarket parts from verified manufacturers."},
                {"⚡","Fast Delivery","Same-day dispatch for in-stock items. Track your order in real-time."},
                {"🔒","Secure Orders","Encrypted transactions and verified order processing for your safety."},
                {"🔧","Expert Support","Our trained technicians help you find the right part for your vehicle."}
        };
        for (String[] f : feats) {
            JPanel card = UITheme.createCard();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            JLabel ic = new JLabel(f[0]); ic.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36)); ic.setAlignmentX(0f);
            JLabel t = UITheme.createLabel(f[1], UITheme.FONT_HEADING, UITheme.ACCENT_AMBER); t.setAlignmentX(0f);
            JTextArea d = new JTextArea(f[2]); d.setFont(UITheme.FONT_BODY); d.setForeground(UITheme.TEXT_SECONDARY);
            d.setOpaque(false); d.setEditable(false); d.setWrapStyleWord(true); d.setLineWrap(true);
            card.add(ic); card.add(Box.createVerticalStrut(10)); card.add(t); card.add(Box.createVerticalStrut(8)); card.add(d);
            grid.add(card);
        }
        section.add(grid, BorderLayout.CENTER);
        return section;
    }

    private JPanel buildProductsSection() {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(UITheme.BG_DARK);
        section.setBorder(new EmptyBorder(20, 60, 60, 60));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setBackground(UITheme.BG_DARK);
        titleRow.setBorder(new EmptyBorder(0, 0, 28, 0));

        JLabel heading = UITheme.createLabel("Featured Products", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        JLabel sub = UITheme.createLabel("Click any product to order • Login required", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        titleRow.add(heading, BorderLayout.WEST);
        titleRow.add(sub, BorderLayout.EAST);
        section.add(titleRow, BorderLayout.NORTH);

        productGrid = new JPanel(new GridLayout(0, 4, 16, 16));
        productGrid.setBackground(UITheme.BG_DARK);
        loadProducts();
        section.add(productGrid, BorderLayout.CENTER);
        return section;
    }

    private void loadProducts() {
        productGrid.removeAll();
        List<Product> products = productDAO.getAllProducts();
        int count = Math.min(products.size(), 8);
        for (int i = 0; i < count; i++) {
            productGrid.add(buildProductCard(products.get(i)));
        }
        productGrid.revalidate(); productGrid.repaint();
    }

    private JPanel buildProductCard(Product p) {
        JPanel card = new JPanel() {
            private boolean hover = false;
            {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                    public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                    public void mouseClicked(MouseEvent e) { showLogin(); }
                });
            }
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
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        card.setPreferredSize(new Dimension(0, 200));

        // Category badge
        JLabel catLbl = new JLabel(" " + (p.getCategoryName() != null ? p.getCategoryName() : "Part") + " ");
        catLbl.setFont(UITheme.FONT_SMALL); catLbl.setForeground(UITheme.ACCENT_AMBER);
        catLbl.setOpaque(true); catLbl.setBackground(new Color(255, 165, 0, 20));
        catLbl.setBorder(BorderFactory.createLineBorder(new Color(255,165,0,50), 1));

        JLabel nameLbl = UITheme.createLabel("<html><b>" + p.getName() + "</b></html>", UITheme.FONT_BODY, UITheme.TEXT_PRIMARY);
        JLabel brandLbl = UITheme.createLabel(p.getBrand() != null ? p.getBrand() : "", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        JLabel compatLbl = UITheme.createLabel(p.getCompatibility() != null ? "✓ " + p.getCompatibility() : "", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY);
        compatLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        JLabel priceLbl = UITheme.createLabel("₹" + String.format("%.0f", p.getPrice()), UITheme.FONT_HEADING, UITheme.ACCENT_AMBER);

        JPanel stockRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); stockRow.setOpaque(false);
        Color stockColor = p.getStock() > p.getLowStockThreshold() ? UITheme.SUCCESS : UITheme.WARNING;
        JLabel stockDot = new JLabel("● "); stockDot.setForeground(stockColor); stockDot.setFont(UITheme.FONT_SMALL);
        JLabel stockLbl = UITheme.createLabel(p.getStock() > 0 ? "In Stock (" + p.getStock() + ")" : "Out of Stock", UITheme.FONT_SMALL, stockColor);
        stockRow.add(stockDot); stockRow.add(stockLbl);

        card.add(catLbl); card.add(Box.createVerticalStrut(8));
        card.add(nameLbl); card.add(Box.createVerticalStrut(4));
        card.add(brandLbl); card.add(Box.createVerticalStrut(4));
        card.add(compatLbl); card.add(Box.createVerticalGlue());
        card.add(priceLbl); card.add(Box.createVerticalStrut(4));
        card.add(stockRow);
        return card;
    }

    private JPanel buildCTASection() {
        JPanel section = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UITheme.BG_CARD, getWidth(), getHeight(), new Color(40, 30, 10));
                g2.setPaint(gp); g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UITheme.BORDER_COLOR); g2.drawLine(0, 0, getWidth(), 0);
                g2.dispose();
            }
        };
        section.setOpaque(false);
        section.setPreferredSize(new Dimension(0, 200));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JPanel inner = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0)); inner.setOpaque(false);
        JLabel t1 = UITheme.createLabel("Ready to get started?", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        JLabel t2 = UITheme.createLabel("  |  ", UITheme.FONT_TITLE, UITheme.TEXT_MUTED);
        JButton ctaBtn = UITheme.createPrimaryButton("🛒  Shop Now");
        ctaBtn.setPreferredSize(new Dimension(160, 48)); ctaBtn.addActionListener(e -> showLogin());
        JButton adminCta = UITheme.createSecondaryButton("🔧  Admin Panel");
        adminCta.setPreferredSize(new Dimension(150, 48)); adminCta.addActionListener(e -> showLogin());
        inner.add(t1); inner.add(t2); inner.add(ctaBtn); inner.add(adminCta);

        section.add(inner);
        return section;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(10, 12, 18));
        footer.setBorder(new EmptyBorder(20, 60, 20, 60));
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        JLabel copy = UITheme.createLabel("© 2025 AutoPartsMS — Automobile Spare Parts Management System", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        JLabel version = UITheme.createLabel("v1.0 | Java JDBC + Swing", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        footer.add(copy, BorderLayout.WEST); footer.add(version, BorderLayout.EAST);
        return footer;
    }

    private void showLogin() {
        LoginDialog dlg = new LoginDialog(this);
        dlg.setVisible(true);
        if (dlg.isLoginSuccess()) {
            dispose();
            if (SessionManager.isAdmin()) {
                new AdminDashboard().setVisible(true);
            } else {
                new CustomerDashboard().setVisible(true);
            }
        }
    }

    private void startAnimation() {
        Timer timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                heroAnimOffset++;
                SwingUtilities.invokeLater(() -> repaint());
            }
        }, 0, 50);
    }
}