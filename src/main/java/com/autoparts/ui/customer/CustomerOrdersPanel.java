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

public class CustomerOrdersPanel extends JPanel {
    private OrderDAO orderDAO;
    private JTable ordersTable;
    private DefaultTableModel tableModel;

    public CustomerOrdersPanel(OrderDAO orderDAO) {
        this.orderDAO = orderDAO;
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_PANEL);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));
        JLabel title = UITheme.createLabel("📦  My Orders", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        JButton refreshBtn = UITheme.createSecondaryButton("↻ Refresh");
        refreshBtn.addActionListener(e -> loadOrders());
        header.add(title, BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Table
        String[] cols = {"Order #", "Date", "Total", "Status", "Items", "Action"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 5; }
        };
        ordersTable = UITheme.createStyledTable(cols);
        ordersTable.setModel(tableModel);
        ordersTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        ordersTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        ordersTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        ordersTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        ordersTable.getTableHeader().setReorderingAllowed(false);

        // Status renderer
        ordersTable.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer());

        // Details button
        ordersTable.getColumnModel().getColumn(5).setCellRenderer(new DetailsBtnRenderer());
        ordersTable.getColumnModel().getColumn(5).setCellEditor(new DetailsBtnEditor(new JCheckBox()));

        loadOrders();

        JScrollPane scroll = new JScrollPane(ordersTable);
        UITheme.styleScrollPane(scroll);
        scroll.setBorder(new EmptyBorder(16, 24, 16, 24));
        add(scroll, BorderLayout.CENTER);

        // Info bar
        JPanel infoBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoBar.setBackground(UITheme.BG_PANEL);
        infoBar.setBorder(new EmptyBorder(8, 24, 8, 24));
        infoBar.add(UITheme.createLabel("Click 'Details' to view order items", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        add(infoBar, BorderLayout.SOUTH);
    }

    private void loadOrders() {
        tableModel.setRowCount(0);
        List<Order> orders = orderDAO.getOrdersByUser(SessionManager.getCurrentUser().getId());
        for (Order o : orders) {
            List<OrderItem> items = orderDAO.getOrderItems(o.getId());
            tableModel.addRow(new Object[]{
                    "#" + o.getId(),
                    o.getCreatedAt() != null ? o.getCreatedAt().toString().substring(0, 16) : "—",
                    "₹" + String.format("%.2f", o.getTotalAmount()),
                    o.getStatus().name(),
                    items.size() + " item(s)",
                    "Details"
            });
        }
    }

    private void showOrderDetails(int row) {
        List<Order> orders = orderDAO.getOrdersByUser(SessionManager.getCurrentUser().getId());
        if (row >= orders.size()) return;
        Order order = orders.get(row);
        List<OrderItem> items = orderDAO.getOrderItems(order.getId());

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_PANEL);
        panel.setPreferredSize(new Dimension(500, 380));

        JPanel info = new JPanel(new GridLayout(0, 2, 8, 6));
        info.setBackground(UITheme.BG_PANEL);
        info.setBorder(new TitledBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR), "Order Info",
                TitledBorder.LEFT, TitledBorder.TOP, UITheme.FONT_SMALL, UITheme.ACCENT_AMBER));
        addInfoRow(info, "Order ID:", "#" + order.getId());
        addInfoRow(info, "Status:", order.getStatus().name());
        addInfoRow(info, "Total:", "₹" + String.format("%.2f", order.getTotalAmount()));
        addInfoRow(info, "Address:", order.getShippingAddress() != null ? order.getShippingAddress() : "—");

        String[] cols = {"Product", "Qty", "Unit Price", "Subtotal"};
        DefaultTableModel dtm = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        for (OrderItem item : items) {
            dtm.addRow(new Object[]{
                    item.getProductName(), item.getQuantity(),
                    "₹" + String.format("%.2f", item.getUnitPrice()),
                    "₹" + String.format("%.2f", item.getSubtotal())
            });
        }
        JTable itemsTable = UITheme.createStyledTable(cols);
        itemsTable.setModel(dtm);
        JScrollPane sc = new JScrollPane(itemsTable);
        UITheme.styleScrollPane(sc);
        sc.setPreferredSize(new Dimension(480, 200));
        sc.setBorder(new TitledBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR), "Items",
                TitledBorder.LEFT, TitledBorder.TOP, UITheme.FONT_SMALL, UITheme.ACCENT_AMBER));

        panel.add(info, BorderLayout.NORTH);
        panel.add(sc, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(this, panel, "Order #" + order.getId() + " Details", JOptionPane.PLAIN_MESSAGE);
    }

    private void addInfoRow(JPanel p, String label, String value) {
        p.add(UITheme.createLabel(label, UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        p.add(UITheme.createLabel(value, UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
    }

    // Status badge renderer
    static class StatusRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JLabel lbl = new JLabel(v != null ? v.toString() : "");
            lbl.setFont(UITheme.FONT_SMALL); lbl.setOpaque(true); lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setBorder(new EmptyBorder(4,8,4,8));
            String status = v != null ? v.toString() : "";
            switch (status) {
                case "PENDING"    -> { lbl.setBackground(new Color(230,126,34,40)); lbl.setForeground(UITheme.WARNING); }
                case "CONFIRMED"  -> { lbl.setBackground(new Color(52,152,219,40)); lbl.setForeground(UITheme.ACCENT_BLUE); }
                case "PROCESSING" -> { lbl.setBackground(new Color(155,89,182,40)); lbl.setForeground(new Color(155,89,182)); }
                case "SHIPPED"    -> { lbl.setBackground(new Color(52,73,94,40));   lbl.setForeground(UITheme.TEXT_SECONDARY); }
                case "DELIVERED"  -> { lbl.setBackground(new Color(39,174,96,40));  lbl.setForeground(UITheme.SUCCESS); }
                case "CANCELLED"  -> { lbl.setBackground(new Color(192,57,43,40));  lbl.setForeground(UITheme.DANGER); }
                default           -> { lbl.setBackground(UITheme.BG_CARD); lbl.setForeground(UITheme.TEXT_PRIMARY); }
            }
            if (sel) lbl.setBackground(new Color(255,165,0,30));
            return lbl;
        }
    }

    class DetailsBtnRenderer extends JButton implements TableCellRenderer {
        public DetailsBtnRenderer() { setText("Details"); setFont(UITheme.FONT_SMALL); setOpaque(true);
            setBackground(UITheme.BG_CARD); setForeground(UITheme.ACCENT_AMBER);
            setBorder(BorderFactory.createLineBorder(UITheme.ACCENT_AMBER, 1)); }
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) { return this; }
    }

    class DetailsBtnEditor extends DefaultCellEditor {
        private JButton btn;
        private int editRow;
        public DetailsBtnEditor(JCheckBox cb) {
            super(cb);
            btn = new JButton("Details"); btn.setFont(UITheme.FONT_SMALL);
            btn.setBackground(UITheme.BG_CARD); btn.setForeground(UITheme.ACCENT_AMBER);
            btn.setBorder(BorderFactory.createLineBorder(UITheme.ACCENT_AMBER, 1));
            btn.addActionListener(e -> { showOrderDetails(editRow); fireEditingStopped(); });
        }
        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int r, int c) { editRow = r; return btn; }
        public Object getCellEditorValue() { return "Details"; }
    }
}