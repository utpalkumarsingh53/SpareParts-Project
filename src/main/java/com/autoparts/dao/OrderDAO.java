package com.autoparts.dao;

import com.autoparts.db.DatabaseConnection;
import com.autoparts.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public int placeOrder(Order order) {
        String sql = "INSERT INTO orders (user_id,total_amount,status,shipping_address,notes) VALUES (?,?,'PENDING',?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getUserId()); ps.setDouble(2, order.getTotalAmount());
            ps.setString(3, order.getShippingAddress()); ps.setString(4, order.getNotes());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int orderId = rs.getInt(1);
                insertOrderItems(conn, orderId, order.getItems());

                // Notify admin of new order
                new NotificationDAO().addNotification(new Notification(
                        "🛒 New Order #" + orderId,
                        "Order placed by user ID " + order.getUserId() + ". Amount: ₹" + String.format("%.2f", order.getTotalAmount()),
                        Notification.Type.INFO
                ));
                return orderId;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    private void insertOrderItems(Connection conn, int orderId, List<OrderItem> items) throws SQLException {
        String sql = "INSERT INTO order_items (order_id,product_id,quantity,unit_price) VALUES (?,?,?,?)";
        ProductDAO pdao = new ProductDAO();
        for (OrderItem item : items) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, orderId); ps.setInt(2, item.getProductId());
                ps.setInt(3, item.getQuantity()); ps.setDouble(4, item.getUnitPrice());
                ps.executeUpdate();
            }
            Product p = pdao.getProductById(item.getProductId());
            if (p != null) pdao.updateStock(item.getProductId(), p.getStock() - item.getQuantity());
        }
    }

    public List<Order> getOrdersByUser(int userId) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, u.name as uname FROM orders o JOIN users u ON o.user_id=u.id WHERE o.user_id=? ORDER BY o.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapOrder(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, u.name as uname FROM orders o JOIN users u ON o.user_id=u.id ORDER BY o.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement s = conn.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(mapOrder(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> list = new ArrayList<>();
        String sql = "SELECT oi.*, p.name as pname FROM order_items oi JOIN products p ON oi.product_id=p.id WHERE oi.order_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setId(rs.getInt("id")); item.setOrderId(orderId);
                item.setProductId(rs.getInt("product_id")); item.setQuantity(rs.getInt("quantity"));
                item.setUnitPrice(rs.getDouble("unit_price")); item.setProductName(rs.getString("pname"));
                list.add(item);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean updateOrderStatus(int orderId, Order.Status status) {
        String sql = "UPDATE orders SET status=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name()); ps.setInt(2, orderId);
            boolean result = ps.executeUpdate() > 0;
            if (result) {
                new NotificationDAO().addNotification(new Notification(
                        "📦 Order #" + orderId + " Updated",
                        "Order status changed to: " + status.name(),
                        Notification.Type.SUCCESS
                ));
            }
            return result;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id")); o.setUserId(rs.getInt("user_id"));
        o.setTotalAmount(rs.getDouble("total_amount"));
        o.setStatus(Order.Status.valueOf(rs.getString("status")));
        o.setShippingAddress(rs.getString("shipping_address")); o.setNotes(rs.getString("notes"));
        o.setUserName(rs.getString("uname"));
        return o;
    }
}