package com.autoparts.ui.auth;

import com.autoparts.dao.UserDAO;
import com.autoparts.model.User;
import com.autoparts.util.SessionManager;
import com.autoparts.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class LoginDialog extends JDialog {
    private JTextField emailField;
    private JPasswordField passField;
    private JTabbedPane tabs;
    private boolean loginSuccess = false;
    private UserDAO userDAO = new UserDAO();

    public LoginDialog(Frame parent) {
        super(parent, "AutoPartsMS - Login", true);
        setSize(480, 580);
        setLocationRelativeTo(parent);
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.BG_PANEL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(UITheme.BORDER_COLOR);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
                g2.dispose();
            }
        };
        root.setOpaque(false);

        // Close button bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(8, 8, 0, 8));
        JButton close = new JButton("✕");
        close.setFont(UITheme.FONT_BODY);
        close.setForeground(UITheme.TEXT_MUTED);
        close.setContentAreaFilled(false);
        close.setBorderPainted(false);
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.addActionListener(e -> dispose());
        topBar.add(close, BorderLayout.EAST);

        // Logo header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(8, 32, 12, 32));

        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        logoRow.setOpaque(false);
        JLabel gear = new JLabel("⚙️");
        gear.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        JLabel titleLbl = UITheme.createLabel("AutoParts", UITheme.FONT_TITLE, UITheme.ACCENT_AMBER);
        JLabel msLbl    = UITheme.createLabel("MS", UITheme.FONT_TITLE, UITheme.TEXT_SECONDARY);
        logoRow.add(gear); logoRow.add(titleLbl); logoRow.add(msLbl);

        JLabel sub = UITheme.createLabel("Automobile Spare Parts Management", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        sub.setHorizontalAlignment(SwingConstants.CENTER);

        header.add(logoRow, BorderLayout.CENTER);
        header.add(sub, BorderLayout.SOUTH);

        // Tabs
        tabs = new JTabbedPane();
        tabs.setBackground(UITheme.BG_PANEL);
        tabs.setForeground(UITheme.TEXT_PRIMARY);
        tabs.setFont(UITheme.FONT_BODY);
        tabs.addTab("  Sign In  ",   buildLoginPanel());
        tabs.addTab("  Register  ",  buildRegisterPanel());

        // Switch size when tab changes
        tabs.addChangeListener(e -> {
            boolean isRegister = tabs.getSelectedIndex() == 1;
            setSize(480, isRegister ? 680 : 580);
            setLocationRelativeTo(getOwner());
        });

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(header, BorderLayout.NORTH);
        center.add(tabs,   BorderLayout.CENTER);

        root.add(topBar, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);

        // Drag to move
        Point[] drag = {new Point()};
        root.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { drag[0] = e.getPoint(); }
        });
        root.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                Point loc = getLocation();
                setLocation(loc.x + e.getX() - drag[0].x, loc.y + e.getY() - drag[0].y);
            }
        });

        setContentPane(root);
    }

    // ─── SIGN IN TAB ──────────────────────────────────────────────────────────
    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_PANEL);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 32, 6, 32);
        gbc.gridx = 0; gbc.weightx = 1;

        // Email
        gbc.gridy = 0;
        panel.add(UITheme.createLabel("Email Address", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), gbc);
        gbc.gridy = 1;
        emailField = UITheme.createTextField("");
        emailField.setPreferredSize(new Dimension(400, 40));
        panel.add(emailField, gbc);

        // Password
        gbc.gridy = 2;
        panel.add(UITheme.createLabel("Password", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), gbc);
        gbc.gridy = 3;
        passField = UITheme.createPasswordField();
        passField.setPreferredSize(new Dimension(400, 40));
        panel.add(passField, gbc);

        // Sign In button
        gbc.gridy = 4; gbc.insets = new Insets(20, 32, 6, 32);
        JButton loginBtn = UITheme.createPrimaryButton("Sign In");
        loginBtn.setPreferredSize(new Dimension(400, 44));
        loginBtn.addActionListener(e -> doLogin());
        panel.add(loginBtn, gbc);

        // Hint
        gbc.gridy = 5; gbc.insets = new Insets(4, 32, 8, 32);
        JLabel hint = UITheme.createLabel("Admin: admin@autoparts.com  /  admin123", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(hint, gbc);

        // Register link
        gbc.gridy = 6; gbc.insets = new Insets(2, 32, 16, 32);
        JPanel linkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        linkRow.setOpaque(false);
        linkRow.add(UITheme.createLabel("New here?", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        JLabel regLink = UITheme.createLabel("Create an account →", UITheme.FONT_SMALL, UITheme.ACCENT_AMBER);
        regLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { tabs.setSelectedIndex(1); }
            public void mouseEntered(MouseEvent e) { regLink.setForeground(UITheme.ACCENT_GOLD); }
            public void mouseExited(MouseEvent e)  { regLink.setForeground(UITheme.ACCENT_AMBER); }
        });
        linkRow.add(regLink);
        panel.add(linkRow, gbc);

        passField.addActionListener(e -> doLogin());
        return panel;
    }

    // ─── REGISTER TAB ─────────────────────────────────────────────────────────
    private JPanel buildRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_PANEL);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 32, 4, 32);
        gbc.gridx = 0; gbc.weightx = 1;

        // Fields
        JTextField  nameF     = UITheme.createTextField("");
        JTextField  regEmailF = UITheme.createTextField("");
        JTextField  phoneF    = UITheme.createTextField("");
        JTextField  addressF  = UITheme.createTextField("");
        JPasswordField regPassF    = UITheme.createPasswordField();
        JPasswordField confirmPassF = UITheme.createPasswordField();

        Dimension fieldSize = new Dimension(400, 40);
        nameF.setPreferredSize(fieldSize);      regEmailF.setPreferredSize(fieldSize);
        phoneF.setPreferredSize(fieldSize);     addressF.setPreferredSize(fieldSize);
        regPassF.setPreferredSize(fieldSize);   confirmPassF.setPreferredSize(fieldSize);

        Object[][] rows = {
                {"Full Name *",        nameF},
                {"Email Address *",    regEmailF},
                {"Phone Number",       phoneF},
                {"Address",            addressF},
                {"Password *",         regPassF},
                {"Confirm Password *", confirmPassF}
        };

        for (int i = 0; i < rows.length; i++) {
            gbc.gridy = i * 2;
            panel.add(UITheme.createLabel((String) rows[i][0], UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), gbc);
            gbc.gridy = i * 2 + 1;
            panel.add((Component) rows[i][1], gbc);
        }

        // Password strength hint
        gbc.gridy = rows.length * 2;
        gbc.insets = new Insets(0, 32, 4, 32);
        JLabel passHint = UITheme.createLabel("Use at least 6 characters", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        panel.add(passHint, gbc);

        // Register button
        gbc.gridy = rows.length * 2 + 1;
        gbc.insets = new Insets(12, 32, 6, 32);
        JButton regBtn = UITheme.createPrimaryButton("Create Account");
        regBtn.setPreferredSize(new Dimension(400, 44));
        regBtn.addActionListener(e -> doRegister(nameF, regEmailF, phoneF, addressF, regPassF, confirmPassF));
        panel.add(regBtn, gbc);

        // Sign in link
        gbc.gridy = rows.length * 2 + 2;
        gbc.insets = new Insets(4, 32, 14, 32);
        JPanel linkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        linkRow.setOpaque(false);
        linkRow.add(UITheme.createLabel("Already have an account?", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        JLabel signInLink = UITheme.createLabel("Sign In →", UITheme.FONT_SMALL, UITheme.ACCENT_AMBER);
        signInLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        signInLink.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { tabs.setSelectedIndex(0); }
            public void mouseEntered(MouseEvent e) { signInLink.setForeground(UITheme.ACCENT_GOLD); }
            public void mouseExited(MouseEvent e)  { signInLink.setForeground(UITheme.ACCENT_AMBER); }
        });
        linkRow.add(signInLink);
        panel.add(linkRow, gbc);

        return panel;
    }

    // ─── ACTIONS ─────────────────────────────────────────────────────────────
    private void doLogin() {
        String email = emailField.getText().trim();
        String pass  = new String(passField.getPassword()).trim();
        if (email.isEmpty() || pass.isEmpty()) {
            UITheme.showMessage(this, "Please enter your email and password.", "Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User user = userDAO.authenticate(email, pass);
        if (user != null) {
            SessionManager.setCurrentUser(user);
            loginSuccess = true;
            dispose();
        } else {
            UITheme.showMessage(this, "Incorrect email or password. Please try again.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doRegister(JTextField nameF, JTextField emailF, JTextField phoneF,
                            JTextField addressF, JPasswordField passF, JPasswordField confirmF) {
        String name    = nameF.getText().trim();
        String email   = emailF.getText().trim();
        String phone   = phoneF.getText().trim();
        String address = addressF.getText().trim();
        String pass    = new String(passF.getPassword()).trim();
        String confirm = new String(confirmF.getPassword()).trim();

        // Validation
        if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            UITheme.showMessage(this, "Please fill all required fields (marked with *).", "Required Fields", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            UITheme.showMessage(this, "Please enter a valid email address.", "Invalid Email", JOptionPane.WARNING_MESSAGE);
            emailF.requestFocus();
            return;
        }
        if (pass.length() < 6) {
            UITheme.showMessage(this, "Password must be at least 6 characters.", "Weak Password", JOptionPane.WARNING_MESSAGE);
            passF.requestFocus();
            return;
        }
        if (!pass.equals(confirm)) {
            UITheme.showMessage(this, "Passwords do not match. Please re-enter.", "Password Mismatch", JOptionPane.WARNING_MESSAGE);
            confirmF.setText("");
            confirmF.requestFocus();
            return;
        }
        if (userDAO.emailExists(email)) {
            UITheme.showMessage(this, "This email is already registered.\nPlease sign in or use a different email.", "Email Taken", JOptionPane.ERROR_MESSAGE);
            emailF.requestFocus();
            return;
        }

        // Register
        User u = new User();
        u.setName(name); u.setEmail(email); u.setPassword(pass);
        u.setPhone(phone.isEmpty() ? null : phone);
        u.setAddress(address.isEmpty() ? null : address);

        if (userDAO.register(u)) {
            // Auto-login after successful registration
            User newUser = userDAO.authenticate(email, pass);
            if (newUser != null) {
                SessionManager.setCurrentUser(newUser);
                loginSuccess = true;
                UITheme.showMessage(this,
                        "Welcome, " + name + "! Your account has been created.\nYou are now logged in.",
                        "Account Created 🎉", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            }
        } else {
            UITheme.showMessage(this, "Registration failed. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isLoginSuccess() { return loginSuccess; }
}