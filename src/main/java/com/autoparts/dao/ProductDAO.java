package com.autoparts.dao;

import com.autoparts.db.DatabaseConnection;
import com.autoparts.model.Product;
import com.autoparts.model.Notification;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.name as cat_name FROM products p LEFT JOIN categories c ON p.category_id=c.id ORDER BY p.name";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement s = conn.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(mapProduct(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Product> searchProducts(String query) {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.name as cat_name FROM products p LEFT JOIN categories c ON p.category_id=c.id WHERE LOWER(p.name) LIKE ? OR LOWER(p.brand) LIKE ? OR LOWER(p.compatibility) LIKE ? ORDER BY p.name";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String q = "%" + query.toLowerCase() + "%";
            ps.setString(1, q); ps.setString(2, q); ps.setString(3, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapProduct(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Product> getProductsByCategory(int categoryId) {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.name as cat_name FROM products p LEFT JOIN categories c ON p.category_id=c.id WHERE p.category_id=? ORDER BY p.name";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapProduct(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean addProduct(Product p) {
        String sql = "INSERT INTO products (name,description,category_id,price,stock,low_stock_threshold,sku,brand,compatibility) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName()); ps.setString(2, p.getDescription());
            ps.setInt(3, p.getCategoryId()); ps.setDouble(4, p.getPrice());
            ps.setInt(5, p.getStock()); ps.setInt(6, p.getLowStockThreshold());
            ps.setString(7, p.getSku()); ps.setString(8, p.getBrand());
            ps.setString(9, p.getCompatibility());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateProduct(Product p) {
        String sql = "UPDATE products SET name=?,description=?,category_id=?,price=?,stock=?,low_stock_threshold=?,brand=?,compatibility=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName()); ps.setString(2, p.getDescription());
            ps.setInt(3, p.getCategoryId()); ps.setDouble(4, p.getPrice());
            ps.setInt(5, p.getStock()); ps.setInt(6, p.getLowStockThreshold());
            ps.setString(7, p.getBrand()); ps.setString(8, p.getCompatibility());
            ps.setInt(9, p.getId());
            boolean result = ps.executeUpdate() > 0;
            if (result) checkLowStock(p);
            return result;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateStock(int productId, int newStock) {
        String sql = "UPDATE products SET stock=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStock); ps.setInt(2, productId);
            boolean result = ps.executeUpdate() > 0;
            if (result) {
                Product p = getProductById(productId);
                if (p != null) checkLowStock(p);
            }
            return result;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public Product getProductById(int id) {
        String sql = "SELECT p.*, c.name as cat_name FROM products p LEFT JOIN categories c ON p.category_id=c.id WHERE p.id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapProduct(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Product> getLowStockProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.name as cat_name FROM products p LEFT JOIN categories c ON p.category_id=c.id WHERE p.stock <= p.low_stock_threshold ORDER BY p.stock ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement s = conn.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(mapProduct(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private void checkLowStock(Product p) {
        if (p.isLowStock()) {
            NotificationDAO ndao = new NotificationDAO();
            ndao.addNotification(new com.autoparts.model.Notification(
                    "⚠️ Low Stock Alert",
                    p.getName() + " is running low! Current stock: " + p.getStock() + " units (Threshold: " + p.getLowStockThreshold() + ")",
                    Notification.Type.WARNING
            ));
        }
    }

    public boolean deleteProduct(int id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Product mapProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id")); p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setCategoryId(rs.getInt("category_id")); p.setPrice(rs.getDouble("price"));
        p.setStock(rs.getInt("stock")); p.setLowStockThreshold(rs.getInt("low_stock_threshold"));
        p.setSku(rs.getString("sku")); p.setBrand(rs.getString("brand"));
        p.setCompatibility(rs.getString("compatibility"));
        p.setCategoryName(rs.getString("cat_name"));
        return p;
    }
}