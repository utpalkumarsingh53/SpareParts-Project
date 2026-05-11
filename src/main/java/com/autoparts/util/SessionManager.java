package com.autoparts.util;

import com.autoparts.model.User;
import com.autoparts.model.Product;
import com.autoparts.model.OrderItem;
import java.util.ArrayList;
import java.util.List;

public class SessionManager {
    private static User currentUser;
    private static List<OrderItem> cart = new ArrayList<>();

    public static User getCurrentUser() { return currentUser; }
    public static void setCurrentUser(User user) { currentUser = user; }
    public static boolean isLoggedIn() { return currentUser != null; }
    public static boolean isAdmin() { return currentUser != null && "admin".equals(currentUser.getRole()); }
    public static void logout() { currentUser = null; cart.clear(); }

    public static List<OrderItem> getCart() { return cart; }

    public static void addToCart(Product p, int qty) {
        for (OrderItem item : cart) {
            if (item.getProductId() == p.getId()) {
                item.setQuantity(item.getQuantity() + qty);
                return;
            }
        }
        cart.add(new OrderItem(p.getId(), p.getName(), qty, p.getPrice()));
    }

    public static void removeFromCart(int productId) {
        cart.removeIf(item -> item.getProductId() == productId);
    }

    public static void clearCart() { cart.clear(); }

    public static double getCartTotal() {
        return cart.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }

    public static int getCartCount() {
        return cart.stream().mapToInt(OrderItem::getQuantity).sum();
    }
}