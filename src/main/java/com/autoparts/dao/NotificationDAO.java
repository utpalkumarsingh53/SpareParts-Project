package com.autoparts.dao;

import com.autoparts.db.DatabaseConnection;
import com.autoparts.model.Notification;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public boolean addNotification(Notification n) {
        String sql = "INSERT INTO notifications (title,message,type) VALUES (?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, n.getTitle()); ps.setString(2, n.getMessage());
            ps.setString(3, n.getType().name());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Notification> getAllNotifications() {
        List<Notification> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM notifications ORDER BY created_at DESC LIMIT 50")) {
            while (rs.next()) list.add(mapNotification(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Notification> getUnreadNotifications() {
        List<Notification> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM notifications WHERE is_read=0 ORDER BY created_at DESC")) {
            while (rs.next()) list.add(mapNotification(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int getUnreadCount() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM notifications WHERE is_read=0")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public void markAllRead() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement s = conn.createStatement()) {
            s.execute("UPDATE notifications SET is_read=1");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private Notification mapNotification(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setId(rs.getInt("id")); n.setTitle(rs.getString("title"));
        n.setMessage(rs.getString("message")); n.setRead(rs.getInt("is_read") == 1);
        try { n.setType(Notification.Type.valueOf(rs.getString("type"))); }
        catch (Exception e) { n.setType(Notification.Type.INFO); }
        return n;
    }
}