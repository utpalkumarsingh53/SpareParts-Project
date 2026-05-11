package com.autoparts.ui.admin;

import com.autoparts.dao.OrderDAO;
import com.autoparts.dao.UserDAO;
import com.autoparts.model.Order;
import com.autoparts.model.User;
import com.autoparts.util.UITheme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class AdminCustomersPanel extends JPanel {
    private UserDAO userDAO = new UserDAO();
    private OrderDAO orderDAO = new OrderDAO();
    private JTable table;
    private DefaultTableModel tableModel;

    public AdminCustomersPanel() {
        setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_PANEL);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));
        JLabel title = UITheme.createLabel("👥  Customer Management", UITheme.FONT_TITLE, UITheme.TEXT_PRIMARY);
        JButton refreshBtn = UITheme.createSecondaryButton("↻ Refresh");
        refreshBtn.addActionListener(e -> loadCustomers());
        header.add(title, BorderLayout.WEST);
        header.add(refreshBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Email", "Phone", "Orders", "Total Spent", "Action"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 6; }
        };
        table = UITheme.createStyledTable(cols);
        table.setModel(tableModel);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(6).setPreferredWidth(100);

        table.getColumnModel().getColumn(6).setCellRenderer(new ViewBtnRenderer());
        table.getColumnModel().getColumn(6).setCellEditor(new ViewBtnEditor(new JCheckBox()));

        loadCustomers();

        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleScrollPane(scroll);
        scroll.setBorder(new EmptyBorder(16, 24, 16, 24));
        add(scroll, BorderLayout.CENTER);
    }

    private void loadCustomers() {
        tableModel.setRowCount(0);
        List<User> customers = userDAO.getAllCustomers();
        for (User u : customers) {
            List<Order> orders = orderDAO.getOrdersByUser(u.getId());
            double totalSpent = orders.stream().mapToDouble(Order::getTotalAmount).sum();
            tableModel.addRow(new Object[]{
                    u.getId(), u.getName(), u.getEmail(),
                    u.getPhone() != null ? u.getPhone() : "—",
                    orders.size(),
                    "₹" + String.format("%.2f", totalSpent),
                    "View Orders"
            });
        }
    }

    private void showCustomerOrders(int row) {
        List<User> customers = userDAO.getAllCustomers();
        if (row >= customers.size()) return;
        User u = customers.get(row);
        List<Order> orders = orderDAO.getOrdersByUser(u.getId());

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG_PANEL);
        panel.setPreferredSize(new Dimension(520, 380));

        JLabel header = UITheme.createLabel("Orders for: " + u.getName() + " (" + u.getEmail() + ")", UITheme.FONT_HEADING, UITheme.TEXT_PRIMARY);
        header.setBorder(new EmptyBorder(0,0,8,0));
        panel.add(header, BorderLayout.NORTH);

        String[] cols = {"Order #", "Date", "Amount", "Status"};
        DefaultTableModel dtm = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r,int c){return false;} };
        for (Order o : orders) {
            dtm.addRow(new Object[]{
                    "#" + o.getId(),
                    o.getCreatedAt() != null ? o.getCreatedAt().toString().substring(0,16) : "—",
                    "₹" + String.format("%.2f", o.getTotalAmount()),
                    o.getStatus().name()
            });
        }

        JTable ordersTable = UITheme.createStyledTable(cols);
        ordersTable.setModel(dtm);
        ordersTable.getColumnModel().getColumn(3).setCellRenderer(new AdminOrdersPanel.StatusRenderer());
        JScrollPane sc = new JScrollPane(ordersTable); UITheme.styleScrollPane(sc);

        if (orders.isEmpty()) {
            panel.add(UITheme.createLabel("No orders yet from this customer.", UITheme.FONT_BODY, UITheme.TEXT_MUTED), BorderLayout.CENTER);
        } else {
            panel.add(sc, BorderLayout.CENTER);
        }

        double total = orders.stream().mapToDouble(Order::getTotalAmount).sum();
        JLabel summary = UITheme.createLabel("Total spent: ₹" + String.format("%.2f", total) + "  |  " + orders.size() + " order(s)",
                UITheme.FONT_BODY, UITheme.ACCENT_AMBER);
        panel.add(summary, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, panel, "Customer: " + u.getName(), JOptionPane.PLAIN_MESSAGE);
    }

    class ViewBtnRenderer extends JButton implements TableCellRenderer {
        public ViewBtnRenderer() { setText("View Orders"); setFont(UITheme.FONT_SMALL); setOpaque(true);
            setBackground(UITheme.BG_CARD); setForeground(UITheme.ACCENT_AMBER);
            setBorder(BorderFactory.createLineBorder(UITheme.ACCENT_AMBER,1)); }
        public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c) { return this; }
    }

    class ViewBtnEditor extends DefaultCellEditor {
        private JButton btn; private int editRow;
        public ViewBtnEditor(JCheckBox cb) {
            super(cb);
            btn = new JButton("View Orders"); btn.setFont(UITheme.FONT_SMALL);
            btn.setBackground(UITheme.BG_CARD); btn.setForeground(UITheme.ACCENT_AMBER);
            btn.setBorder(BorderFactory.createLineBorder(UITheme.ACCENT_AMBER,1));
            btn.addActionListener(e -> { fireEditingStopped(); showCustomerOrders(editRow); });
        }
        public Component getTableCellEditorComponent(JTable t,Object v,boolean sel,int r,int c) { editRow = r; return btn; }
        public Object getCellEditorValue() { return "View Orders"; }
    }
}