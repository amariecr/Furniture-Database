package com.amarie;

import com.amarie.db.DBConnection;
import com.amarie.ui.FurnitureAppFrame;

import javax.swing.*;

public class App {

    private static final boolean DEBUG = true;

    public static void main(String[] args) {
        // Optional: quick DB check before launching GUI
        if (DEBUG) {
            try {
                DBConnection.testConnection();
            } catch (RuntimeException ex) {
                // If DB test fails, show a popup and stop the app.
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Database Connection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        SwingUtilities.invokeLater(() -> {
            new FurnitureAppFrame().setVisible(true);
        });
    }
}
