package com.autoparts.ui.admin;

import com.autoparts.dao.NotificationDAO;
import com.autoparts.model.Notification;
import com.autoparts.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AdminNotificationsPanel extends JPanel {
    private NotificationDAO notifDAO = new NotificationDAO();
    private JPanel listPanel;

    public AdminNotificationsPanel() {
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_PANEL);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));
        JLabel title = UITheme.createLabel("🔔  Notifications", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JButton markAllBtn = UITheme.createSecondaryButton("✓ Mark All Read");
        markAllBtn.addActionListener(e -> { notifDAO.markAllRead(); loadNotifications(); });
        JButton refreshBtn = UITheme.createSecondaryButton("↻ Refresh");
        refreshBtn.addActionListener(e -> loadNotifications());
        right.add(markAllBtn); right.add(refreshBtn);

        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setBackground(UITheme.BG_DARK);
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

        JScrollPane scroll = new JScrollPane(listPanel);
        UITheme.styleScrollPane(scroll);
        add(scroll, BorderLayout.CENTER);

        loadNotifications();
    }

    private void loadNotifications() {
        listPanel.removeAll();
        List<Notification> notifications = notifDAO.getAllNotifications();

        if (notifications.isEmpty()) {
            JPanel empty = new JPanel(new GridBagLayout());
            empty.setOpaque(false);
            empty.setPreferredSize(new Dimension(0, 200));
            JLabel lbl = UITheme.createLabel("🎉 No notifications yet!", UITheme.FONT_HEADING, UITheme.TEXT_MUTED);
            empty.add(lbl);
            listPanel.add(empty);
        } else {
            for (Notification n : notifications) {
                listPanel.add(buildNotifCard(n));
                listPanel.add(Box.createVerticalStrut(8));
            }
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel buildNotifCard(Notification n) {
        Color typeColor = switch (n.getType()) {
            case WARNING -> UITheme.WARNING;
            case ALERT   -> UITheme.DANGER;
            case SUCCESS -> UITheme.SUCCESS;
            default      -> UITheme.ACCENT_BLUE;
        };

        JPanel card = new JPanel(new BorderLayout(12, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = n.isRead() ? UITheme.BG_CARD : new Color(typeColor.getRed(), typeColor.getGreen(), typeColor.getBlue(), 15);
                g2.setColor(bg); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(n.isRead() ? UITheme.BORDER_COLOR : typeColor);
                g2.setStroke(new BasicStroke(n.isRead() ? 1f : 1.5f));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 12, 12);
                // Left stripe
                g2.setColor(typeColor); g2.setStroke(new BasicStroke(4f));
                g2.drawLine(4, 8, 4, getHeight()-8);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        card.setPreferredSize(new Dimension(0, 72));
        card.setBorder(new EmptyBorder(14, 20, 14, 16));

        // Icon
        String icon = switch (n.getType()) {
            case WARNING -> "⚠️";
            case ALERT   -> "🚨";
            case SUCCESS -> "✅";
            default      -> "ℹ️";
        };
        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        iconLbl.setVerticalAlignment(SwingConstants.CENTER);

        // Content
        JPanel content = new JPanel(new GridLayout(2, 1, 0, 3));
        content.setOpaque(false);
        JLabel titleLbl = UITheme.createLabel(n.getTitle(), UITheme.FONT_HEADING,
                n.isRead() ? UITheme.TEXT_SECONDARY : UITheme.TEXT_PRIMARY);
        JLabel msgLbl = UITheme.createLabel(n.getMessage(), UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        content.add(titleLbl); content.add(msgLbl);

        // Right: unread dot
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightPanel.setOpaque(false);
        if (!n.isRead()) {
            JLabel dot = new JLabel("●");
            dot.setForeground(typeColor); dot.setFont(UITheme.FONT_SMALL);
            rightPanel.add(dot);
        }
        JLabel typeLbl = UITheme.createLabel(n.getType().name(), UITheme.FONT_SMALL, typeColor);
        typeLbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(typeColor, 1), new EmptyBorder(2,6,2,6)));
        rightPanel.add(typeLbl);

        card.add(iconLbl, BorderLayout.WEST);
        card.add(content, BorderLayout.CENTER);
        card.add(rightPanel, BorderLayout.EAST);
        return card;
    }
}