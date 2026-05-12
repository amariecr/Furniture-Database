package com.amarie.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final boolean DEBUG = true;

    private static final String URL =
            "jdbc:mysql://localhost:3306/furniture_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    // NOTE: Replace USER/PASS with your own MySQL credentials when running locally.
    private static final String USER = "root";
    private static final String PASS = "password"; // replace with your own locally


    public static Connection getConnection() throws SQLException {
        // 1) Ensure JDBC driver exists (if jar isn't loaded, this fails)
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                    "MySQL Connector/J driver not found.\n\n" +
                    "Fix:\n" +
                    "1) Put mysql-connector-j-*.jar inside your project's lib/ folder\n" +
                    "2) Ensure VS Code is opened in the correct project folder\n" +
                    "3) Java: Clean Java Language Server Workspace, then restart VS Code\n",
                    e
            );
        }

        // 2) Attempt connection and provide friendlier errors
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASS);

            if (DEBUG) {
                try {
                    System.out.println("[DB] Connected OK");
                    System.out.println("[DB] Catalog(DB): " + conn.getCatalog());
                    System.out.println("[DB] User: " + USER);
                    System.out.println("[DB] URL: " + URL);
                } catch (Exception ignored) {}
            }

            return conn;

        } catch (SQLException e) {
            String msg = friendlySQLException(e);
            throw new RuntimeException(msg, e);
        }
    }

    /** Call this to verify DB is reachable before loading GUI. */
    public static void testConnection() {
        try (Connection conn = getConnection()) {
            if (DEBUG) System.out.println("[DB] testConnection() passed.");
        } catch (SQLException e) {
            throw new RuntimeException("Database testConnection() failed: " + e.getMessage(), e);
        }
    }

    /** Convert common MySQL connection errors into simple instructions. */
    private static String friendlySQLException(SQLException e) {
        String message = e.getMessage() == null ? "" : e.getMessage().toLowerCase();

        // Access denied (bad username/password)
        if (message.contains("access denied")) {
            return "MySQL login failed (Access denied).\n\n" +
                   "Fix:\n" +
                   "- Double-check USER and PASS in DBConnection.java\n" +
                   "- Make sure your MySQL root password is correct\n" +
                   "- Try logging into MySQL Workbench using the same credentials.";
        }

        // Communications link failure / connection refused (server not running)
        if (message.contains("communications link failure") || message.contains("connection refused")) {
            return "Cannot connect to MySQL (server may be OFF).\n\n" +
                   "Fix:\n" +
                   "- Start MySQL service\n" +
                   "- Confirm MySQL is running on localhost:3306\n" +
                   "- Try connecting using MySQL Workbench.";
        }

        // Unknown database
        if (message.contains("unknown database")) {
            return "Database 'furniture_db' does not exist.\n\n" +
                   "Fix:\n" +
                   "- Create it in MySQL Workbench: CREATE DATABASE furniture_db;\n" +
                   "- Or update your URL to the correct database name.";
        }

        // Fallback
        return "Database connection error:\n" + e.getMessage();
    }
}
