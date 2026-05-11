package com.autoparts.util;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class UITheme {
    // Color Palette - Dark industrial with amber accents
    public static final Color BG_DARK       = new Color(15, 17, 23);
    public static final Color BG_PANEL      = new Color(22, 26, 35);
    public static final Color BG_CARD       = new Color(30, 35, 48);
    public static final Color BG_CARD_HOVER = new Color(38, 44, 60);
    public static final Color ACCENT_AMBER  = new Color(255, 165, 0);
    public static final Color ACCENT_GOLD   = new Color(255, 200, 50);
    public static final Color ACCENT_RED    = new Color(220, 50, 50);
    public static final Color ACCENT_GREEN  = new Color(50, 200, 100);
    public static final Color ACCENT_BLUE   = new Color(60, 130, 240);
    public static final Color TEXT_PRIMARY  = new Color(240, 240, 250);
    public static final Color TEXT_SECONDARY= new Color(150, 160, 180);
    public static final Color TEXT_MUTED    = new Color(90, 100, 120);
    public static final Color BORDER_COLOR  = new Color(45, 52, 70);
    public static final Color SUCCESS       = new Color(39, 174, 96);
    public static final Color WARNING       = new Color(230, 126, 34);
    public static final Color DANGER        = new Color(192, 57, 43);

    // Fonts
    public static Font FONT_HERO;
    public static Font FONT_TITLE;
    public static Font FONT_HEADING;
    public static Font FONT_BODY;
    public static Font FONT_SMALL;
    public static Font FONT_MONO;

    static {
        try {
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            FONT_HERO    = new Font("Segoe UI", Font.BOLD, 42);
            FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 24);
            FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
            FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
            FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
            FONT_MONO    = new Font("Consolas", Font.PLAIN, 12);
        } catch (Exception e) {
            FONT_HERO    = new Font("SansSerif", Font.BOLD, 42);
            FONT_TITLE   = new Font("SansSerif", Font.BOLD, 24);
            FONT_HEADING = new Font("SansSerif", Font.BOLD, 16);
            FONT_BODY    = new Font("SansSerif", Font.PLAIN, 13);
            FONT_SMALL   = new Font("SansSerif", Font.PLAIN, 11);
            FONT_MONO    = new Font("Monospaced", Font.PLAIN, 12);
        }
    }

    public static void applyGlobalTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        UIManager.put("Panel.background", BG_DARK);
        UIManager.put("OptionPane.background", BG_PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
    }

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(ACCENT_AMBER.darker());
                else if (getModel().isRollover()) g2.setColor(ACCENT_GOLD);
                else g2.setColor(ACCENT_AMBER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(BG_DARK); g2.setFont(FONT_HEADING);
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(160, 42));
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setContentAreaFilled(false); btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                Color border = getModel().isRollover() ? ACCENT_AMBER : BORDER_COLOR;
                g2.setColor(border); g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 10, 10);
                Color fg = getModel().isRollover() ? ACCENT_AMBER : TEXT_SECONDARY;
                g2.setColor(fg); g2.setFont(FONT_BODY);
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(130, 38));
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setContentAreaFilled(false); btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? DANGER.brighter() : DANGER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Color.WHITE); g2.setFont(FONT_BODY);
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(110, 36));
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setContentAreaFilled(false); btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JTextField createTextField(String placeholder) {
        JTextField field = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(isFocusOwner() ? ACCENT_AMBER : BORDER_COLOR);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 8, 8);
                super.paintComponent(g); g2.dispose();
            }
        };
        field.setOpaque(false); field.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        field.setForeground(TEXT_PRIMARY); field.setCaretColor(ACCENT_AMBER);
        field.setFont(FONT_BODY); field.setPreferredSize(new Dimension(250, 40));
        return field;
    }

    public static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(isFocusOwner() ? ACCENT_AMBER : BORDER_COLOR);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 8, 8);
                super.paintComponent(g); g2.dispose();
            }
        };
        field.setOpaque(false); field.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        field.setForeground(TEXT_PRIMARY); field.setCaretColor(ACCENT_AMBER);
        field.setFont(FONT_BODY); field.setPreferredSize(new Dimension(250, 40));
        return field;
    }

    public static JLabel createLabel(String text, Font font, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(font); lbl.setForeground(color);
        return lbl;
    }

    public static JPanel createCard() {
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(BORDER_COLOR); g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        return panel;
    }

    public static JScrollPane styleScrollPane(JScrollPane sp) {
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(BG_DARK);
        sp.getVerticalScrollBar().setBackground(BG_PANEL);
        sp.getVerticalScrollBar().setForeground(BORDER_COLOR);
        return sp;
    }

    public static JTable createStyledTable(String[] cols) {
        JTable table = new JTable() {
            @Override public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(row % 2 == 0 ? BG_CARD : BG_PANEL);
                c.setForeground(TEXT_PRIMARY);
                if (isRowSelected(row)) { c.setBackground(new Color(255, 165, 0, 60)); }
                return c;
            }
        };
        table.setBackground(BG_CARD); table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_COLOR); table.setRowHeight(36);
        table.getTableHeader().setBackground(BG_DARK);
        table.getTableHeader().setForeground(ACCENT_AMBER);
        table.getTableHeader().setFont(FONT_HEADING);
        table.setFont(FONT_BODY); table.setSelectionBackground(new Color(255, 165, 0, 40));
        table.setSelectionForeground(TEXT_PRIMARY); table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 2));
        return table;
    }

    public static JPanel createSidebarButton(String icon, String text, boolean active) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (active) {
                    g2.setColor(new Color(255, 165, 0, 30));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(ACCENT_AMBER); g2.setStroke(new BasicStroke(3f));
                    g2.drawLine(0, 4, 0, getHeight()-4);
                }
                g2.dispose(); super.paintComponent(g);
            }
        };
        panel.setOpaque(false); panel.setPreferredSize(new Dimension(220, 48));
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel iconLbl = new JLabel(icon); iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        JLabel textLbl = new JLabel(text); textLbl.setFont(FONT_BODY);
        textLbl.setForeground(active ? ACCENT_AMBER : TEXT_SECONDARY);
        panel.add(iconLbl); panel.add(textLbl);
        return panel;
    }

    public static void showMessage(Component parent, String msg, String title, int type) {
        JOptionPane.showMessageDialog(parent, msg, title, type);
    }
}