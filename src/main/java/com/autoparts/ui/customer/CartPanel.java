package com.autoparts.ui.customer;

import com.autoparts.dao.OrderDAO;
import com.autoparts.model.Order;
import com.autoparts.model.OrderItem;
import com.autoparts.util.SessionManager;
import com.autoparts.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class CartPanel extends JPanel {
    private OrderDAO orderDAO;
    private CustomerDashboard dashboard;
    private JTable cartTable;
    private DefaultTableModel tableModel;
    private JLabel totalLbl;

    public CartPanel(OrderDAO orderDAO, CustomerDashboard dashboard) {
        this.orderDAO = orderDAO;
        this.dashboard = dashboard;
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildCartContent(), BorderLayout.CENTER);
        add(buildCheckoutBar(), BorderLayout.SOUTH);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_PANEL);
        bar.setBorder(new EmptyBorder(16, 24, 16, 24));
        JLabel title = UITheme.createLabel("🛒  My Cart  (" + SessionManager.getCartCount() + " items)", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        JButton clearBtn = UITheme.createDangerButton("Clear Cart");
        clearBtn.addActionListener(e -> {
            SessionManager.clearCart();
            refreshTable();
        });
        JButton shopBtn = UITheme.createSecondaryButton("← Continue Shopping");
        shopBtn.setPreferredSize(new Dimension(180, 36));
        shopBtn.addActionListener(e -> dashboard.navigateTo("shop"));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(shopBtn); right.add(clearBtn);

        bar.add(title, BorderLayout.WEST); bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildCartContent() {
        String[] cols = {"Product", "Unit Price", "Qty", "Subtotal", "Action"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = UITheme.createStyledTable(cols);
        cartTable.setModel(tableModel);
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(280);
        cartTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        cartTable.getTableHeader().setReorderingAllowed(false);

        // Remove button renderer/editor
        cartTable.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        cartTable.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox(), this));

        refreshTable();

        JScrollPane scroll = new JScrollPane(cartTable);
        UITheme.styleScrollPane(scroll);
        scroll.setBorder(new EmptyBorder(16, 24, 16, 24));

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BG_DARK);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    void refreshTable() {
        tableModel.setRowCount(0);
        for (OrderItem item : SessionManager.getCart()) {
            tableModel.addRow(new Object[]{
                    item.getProductName(),
                    "₹" + String.format("%.2f", item.getUnitPrice()),
                    item.getQuantity(),
                    "₹" + String.format("%.2f", item.getSubtotal()),
                    "Remove"
            });
        }
        if (totalLbl != null)
            totalLbl.setText("Total:  ₹" + String.format("%.2f", SessionManager.getCartTotal()));
    }

    private JPanel buildCheckoutBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UITheme.BG_PANEL); g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(UITheme.BORDER_COLOR); g2.drawLine(0,0,getWidth(),0);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(16, 24, 16, 24));

        totalLbl = UITheme.createLabel("Total:  ₹" + String.format("%.2f", SessionManager.getCartTotal()),
                new Font("Segoe UI", Font.BOLD, 22), UITheme.ACCENT_AMBER);

        JButton checkoutBtn = UITheme.createPrimaryButton("Place Order  →");
        checkoutBtn.setPreferredSize(new Dimension(180, 46));
        checkoutBtn.addActionListener(e -> showCheckoutDialog());

        bar.add(totalLbl, BorderLayout.WEST);
        bar.add(checkoutBtn, BorderLayout.EAST);
        return bar;
    }

    private void showCheckoutDialog() {
        if (SessionManager.getCart().isEmpty()) {
            UITheme.showMessage(this, "Your cart is empty!", "Cart Empty", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_PANEL);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(6,6,6,6); gbc.gridx = 0; gbc.weightx = 1;

        JTextField addrField = UITheme.createTextField("");
        addrField.setPreferredSize(new Dimension(380, 40));
        if (SessionManager.getCurrentUser().getAddress() != null)
            addrField.setText(SessionManager.getCurrentUser().getAddress());

        JTextArea notesArea = new JTextArea(3, 30);
        notesArea.setFont(UITheme.FONT_BODY); notesArea.setForeground(UITheme.TEXT_PRIMARY);
        notesArea.setBackground(UITheme.BG_CARD); notesArea.setBorder(new EmptyBorder(8,12,8,12));
        notesArea.setLineWrap(true);

        gbc.gridy = 0; form.add(UITheme.createLabel("Shipping Address *", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), gbc);
        gbc.gridy = 1; form.add(addrField, gbc);
        gbc.gridy = 2; form.add(UITheme.createLabel("Notes (optional)", UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY), gbc);
        gbc.gridy = 3; form.add(new JScrollPane(notesArea), gbc);
        gbc.gridy = 4;
        JLabel summary = UITheme.createLabel("Order Total: ₹" + String.format("%.2f", SessionManager.getCartTotal()),
                UITheme.FONT_HEADING, UITheme.ACCENT_AMBER);
        form.add(summary, gbc);

        int result = JOptionPane.showConfirmDialog(this, form, "Confirm Your Order", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String addr = addrField.getText().trim();
            if (addr.isEmpty()) {
                UITheme.showMessage(this, "Please enter a shipping address.", "Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Order order = new Order();
            order.setUserId(SessionManager.getCurrentUser().getId());
            order.setTotalAmount(SessionManager.getCartTotal());
            order.setShippingAddress(addr);
            order.setNotes(notesArea.getText().trim());
            order.setItems(SessionManager.getCart());

            int orderId = orderDAO.placeOrder(order);
            if (orderId > 0) {
                SessionManager.clearCart();
                refreshTable();
                UITheme.showMessage(this,
                        "✅  Order #" + orderId + " placed successfully!\nWe'll notify you when it's confirmed.",
                        "Order Placed!", JOptionPane.INFORMATION_MESSAGE);
                dashboard.navigateTo("orders");
            } else {
                UITheme.showMessage(this, "Failed to place order. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Button renderer for table
    static class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setFont(UITheme.FONT_SMALL);
            setForeground(UITheme.DANGER);
            setBackground(UITheme.BG_CARD);
            setBorder(BorderFactory.createLineBorder(UITheme.DANGER, 1));
            setText("Remove");
        }
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) { return this; }
    }

    static class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private CartPanel panel;
        private int editingRow;

        public ButtonEditor(JCheckBox cb, CartPanel panel) {
            super(cb);
            this.panel = panel;
            button = new JButton("Remove");
            button.setFont(UITheme.FONT_SMALL);
            button.setForeground(UITheme.DANGER);
            button.setBackground(UITheme.BG_CARD);
            button.setBorder(BorderFactory.createLineBorder(UITheme.DANGER, 1));
            button.addActionListener(e -> {
                List<OrderItem> cart = SessionManager.getCart();
                if (editingRow < cart.size()) {
                    SessionManager.removeFromCart(cart.get(editingRow).getProductId());
                    panel.refreshTable();
                }
                fireEditingStopped();
            });
        }

        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int r, int c) {
            editingRow = r; return button;
        }
        public Object getCellEditorValue() { return "Remove"; }
    }
}