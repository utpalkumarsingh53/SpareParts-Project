package com.autoparts.ui.admin;

import com.autoparts.dao.OrderDAO;
import com.autoparts.model.Order;
import com.autoparts.model.OrderItem;
import com.autoparts.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AdminOrdersPanel extends JPanel {
    private OrderDAO orderDAO = new OrderDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private List<Order> currentOrders;

    public AdminOrdersPanel() {
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.BG_PANEL);
        bar.setBorder(new EmptyBorder(16, 24, 16, 24));
        JLabel title = UITheme.createLabel("📋  Order Management", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        // Status filter
        String[] statuses = {"All", "PENDING", "CONFIRMED", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"};
        JComboBox<String> filterBox = new JComboBox<>(statuses);
        filterBox.setFont(UITheme.FONT_BODY); filterBox.setBackground(UITheme.BG_CARD); filterBox.setForeground(UITheme.TEXT_PRIMARY);
        filterBox.setPreferredSize(new Dimension(140, 38));
        filterBox.addActionListener(e -> filterOrders(filterBox.getSelectedItem().toString()));

        JButton refreshBtn = UITheme.createSecondaryButton("↻ Refresh");
        refreshBtn.addActionListener(e -> { filterBox.setSelectedIndex(0); loadOrders(); });

        right.add(new JLabel("  Filter: ") {{ setForeground(UITheme.TEXT_MUTED); setFont(UITheme.FONT_BODY); }});
        right.add(filterBox); right.add(refreshBtn);

        bar.add(title, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JScrollPane buildTable() {
        String[] cols = {"Order #", "Customer", "Amount", "Address", "Date", "Status", "Actions"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 6; }
        };
        table = UITheme.createStyledTable(cols);
        table.setModel(tableModel);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(5).setPreferredWidth(110);
        table.getColumnModel().getColumn(6).setPreferredWidth(220);
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new ActionsRenderer());
        table.getColumnModel().getColumn(6).setCellEditor(new ActionsEditor(new JCheckBox()));

        loadOrders();

        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleScrollPane(scroll);
        scroll.setBorder(new EmptyBorder(16, 24, 16, 24));
        return scroll;
    }

    private void loadOrders() {
        currentOrders = orderDAO.getAllOrders();
        populateTable(currentOrders);
    }

    private void filterOrders(String status) {
        if (currentOrders == null) loadOrders();
        if ("All".equals(status)) { populateTable(currentOrders); return; }
        List<Order> filtered = currentOrders.stream()
                .filter(o -> o.getStatus().name().equals(status))
                .toList();
        populateTable(filtered);
    }

    private void populateTable(List<Order> orders) {
        tableModel.setRowCount(0);
        for (Order o : orders) {
            tableModel.addRow(new Object[]{
                    "#" + o.getId(),
                    o.getUserName() != null ? o.getUserName() : "—",
                    "₹" + String.format("%.2f", o.getTotalAmount()),
                    o.getShippingAddress() != null ? o.getShippingAddress() : "—",
                    o.getCreatedAt() != null ? o.getCreatedAt().toString().substring(0, 16) : "—",
                    o.getStatus().name(),
                    "actions"
            });
        }
    }

    private void showOrderDetails(int row) {
        if (row >= currentOrders.size()) return;
        Order order = currentOrders.get(row);
        List<OrderItem> items = orderDAO.getOrderItems(order.getId());

        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(UITheme.BG_PANEL);
        panel.setPreferredSize(new Dimension(560, 440));

        // Info grid
        JPanel info = new JPanel(new GridLayout(0, 2, 8, 8));
        info.setBackground(UITheme.BG_PANEL);
        info.setBorder(new TitledBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR), "Order Details",
                TitledBorder.LEFT, TitledBorder.TOP, UITheme.FONT_SMALL, UITheme.ACCENT_AMBER));
        addRow(info, "Order ID",  "#" + order.getId());
        addRow(info, "Customer",  order.getUserName());
        addRow(info, "Total",     "₹" + String.format("%.2f", order.getTotalAmount()));
        addRow(info, "Status",    order.getStatus().name());
        addRow(info, "Address",   order.getShippingAddress() != null ? order.getShippingAddress() : "—");
        addRow(info, "Notes",     order.getNotes() != null ? order.getNotes() : "—");

        // Items table
        String[] cols = {"Product", "Qty", "Unit Price", "Subtotal"};
        DefaultTableModel dtm = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        for (OrderItem item : items)
            dtm.addRow(new Object[]{item.getProductName(), item.getQuantity(),
                    "₹"+String.format("%.2f",item.getUnitPrice()), "₹"+String.format("%.2f",item.getSubtotal())});

        JTable itemsT = UITheme.createStyledTable(cols);
        itemsT.setModel(dtm);
        JScrollPane sc = new JScrollPane(itemsT); UITheme.styleScrollPane(sc);
        sc.setPreferredSize(new Dimension(540, 200));
        sc.setBorder(new TitledBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR), "Items",
                TitledBorder.LEFT, TitledBorder.TOP, UITheme.FONT_SMALL, UITheme.ACCENT_AMBER));

        // Status update
        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        statusRow.setBackground(UITheme.BG_PANEL);
        statusRow.add(UITheme.createLabel("Update Status:", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        JComboBox<Order.Status> statusBox = new JComboBox<>(Order.Status.values());
        statusBox.setSelectedItem(order.getStatus());
        statusBox.setFont(UITheme.FONT_BODY); statusBox.setBackground(UITheme.BG_CARD); statusBox.setForeground(UITheme.TEXT_PRIMARY);
        statusRow.add(statusBox);

        panel.add(info, BorderLayout.NORTH);
        panel.add(sc, BorderLayout.CENTER);
        panel.add(statusRow, BorderLayout.SOUTH);

        int result = JOptionPane.showConfirmDialog(this, panel, "Order #" + order.getId(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            Order.Status newStatus = (Order.Status) statusBox.getSelectedItem();
            if (newStatus != order.getStatus()) {
                if (orderDAO.updateOrderStatus(order.getId(), newStatus)) {
                    UITheme.showMessage(this, "Order status updated to " + newStatus + "!", "Updated", JOptionPane.INFORMATION_MESSAGE);
                    loadOrders();
                }
            }
        }
    }

    private void quickUpdateStatus(int row, Order.Status status) {
        if (row >= currentOrders.size()) return;
        Order o = currentOrders.get(row);
        if (orderDAO.updateOrderStatus(o.getId(), status)) {
            UITheme.showMessage(this, "Order #" + o.getId() + " → " + status, "Updated", JOptionPane.INFORMATION_MESSAGE);
            loadOrders();
        }
    }

    private void addRow(JPanel p, String k, String v) {
        p.add(UITheme.createLabel(k + ":", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        p.add(UITheme.createLabel(v, UITheme.FONT_BODY, UITheme.TEXT_PRIMARY));
    }

    // Status renderer
    static class StatusRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JLabel lbl = new JLabel(v != null ? v.toString() : "");
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11)); lbl.setOpaque(true);
            lbl.setHorizontalAlignment(SwingConstants.CENTER); lbl.setBorder(new EmptyBorder(4,8,4,8));
            switch (v != null ? v.toString() : "") {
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

    class ActionsRenderer extends JPanel implements TableCellRenderer {
        public ActionsRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 4, 4)); setOpaque(true); setBackground(UITheme.BG_CARD);
            add(makeBtn("Details",  UITheme.ACCENT_AMBER));
            add(makeBtn("Confirm",  UITheme.SUCCESS));
            add(makeBtn("Ship",     UITheme.ACCENT_BLUE));
            add(makeBtn("Deliver",  new Color(100,200,100)));
        }
        private JButton makeBtn(String t, Color c) {
            JButton b = new JButton(t); b.setFont(new Font("Segoe UI",Font.PLAIN,10)); b.setForeground(c);
            b.setBackground(UITheme.BG_PANEL); b.setBorder(BorderFactory.createLineBorder(c,1));
            b.setPreferredSize(new Dimension(58,24)); b.setFocusPainted(false); return b;
        }
        public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c) {
            setBackground(sel ? new Color(255,165,0,20) : UITheme.BG_CARD); return this;
        }
    }

    class ActionsEditor extends DefaultCellEditor {
        private JPanel panel; private int editRow;
        public ActionsEditor(JCheckBox cb) {
            super(cb);
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4)); panel.setBackground(UITheme.BG_CARD);
            JButton detailsBtn  = makeBtn("Details",  UITheme.ACCENT_AMBER);
            JButton confirmBtn  = makeBtn("Confirm",  UITheme.SUCCESS);
            JButton shipBtn     = makeBtn("Ship",     UITheme.ACCENT_BLUE);
            JButton deliverBtn  = makeBtn("Deliver",  new Color(100,200,100));
            detailsBtn.addActionListener(e  -> { fireEditingStopped(); showOrderDetails(editRow); });
            confirmBtn.addActionListener(e  -> { fireEditingStopped(); quickUpdateStatus(editRow, Order.Status.CONFIRMED); });
            shipBtn.addActionListener(e     -> { fireEditingStopped(); quickUpdateStatus(editRow, Order.Status.SHIPPED); });
            deliverBtn.addActionListener(e  -> { fireEditingStopped(); quickUpdateStatus(editRow, Order.Status.DELIVERED); });
            panel.add(detailsBtn); panel.add(confirmBtn); panel.add(shipBtn); panel.add(deliverBtn);
        }
        private JButton makeBtn(String t, Color c) {
            JButton b = new JButton(t); b.setFont(new Font("Segoe UI",Font.PLAIN,10)); b.setForeground(c);
            b.setBackground(UITheme.BG_PANEL); b.setBorder(BorderFactory.createLineBorder(c,1));
            b.setPreferredSize(new Dimension(58,24)); b.setFocusPainted(false); return b;
        }
        public Component getTableCellEditorComponent(JTable t,Object v,boolean sel,int r,int c) { editRow = r; return panel; }
        public Object getCellEditorValue() { return ""; }
    }
}