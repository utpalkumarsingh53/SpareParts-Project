package com.autoparts;

import com.autoparts.db.DatabaseConnection;
import com.autoparts.ui.landing.LandingPage;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Init DB
        DatabaseConnection.initializeDatabase();

        // Launch UI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            LandingPage landing = new LandingPage();
            landing.setVisible(true);
        });
    }
}

