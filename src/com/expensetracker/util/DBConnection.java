package com.expensetracker.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Database Connection utility class.
 * Automatically detects Railway environment variables (MYSQLHOST, MYSQLPORT, etc.)
 * and falls back to localhost for local development.
 */
public class DBConnection {

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        // Detect Railway's native MySQL variables
        String mysqlHost = System.getenv("MYSQLHOST");
        String mysqlPort = System.getenv("MYSQLPORT");
        String mysqlDb   = System.getenv("MYSQLDATABASE");
        String mysqlUser = System.getenv("MYSQLUSER");
        String mysqlPass = System.getenv("MYSQLPASSWORD");

        if (mysqlHost != null && mysqlPort != null && mysqlDb != null) {
            // Running on Railway — build JDBC URL from Railway's native variables
            URL = "jdbc:mysql://" + mysqlHost + ":" + mysqlPort + "/" + mysqlDb
                + "?sslMode=PREFERRED&allowPublicKeyRetrieval=true&serverTimezone=UTC"
                + "&connectTimeout=10000&socketTimeout=30000";
            USER = mysqlUser != null ? mysqlUser : "root";
            PASSWORD = mysqlPass != null ? mysqlPass : "";
            System.out.println("[DBConnection] Railway mode detected!");
        } else if (System.getenv("DB_URL") != null) {
            // Custom environment variables
            URL = System.getenv("DB_URL");
            USER = System.getenv("DB_USER") != null ? System.getenv("DB_USER") : "root";
            PASSWORD = System.getenv("DB_PASSWORD") != null ? System.getenv("DB_PASSWORD") : "";
            System.out.println("[DBConnection] Custom DB_URL mode detected!");
        } else {
            // Local development fallback
            URL = "jdbc:mysql://localhost:3306/expense_tracker?useSSL=false&serverTimezone=UTC";
            USER = "root";
            PASSWORD = "arun5209";
            System.out.println("[DBConnection] Local development mode!");
        }

        System.out.println("[DBConnection] URL: " + URL);
        System.out.println("[DBConnection] USER: " + USER);
        System.out.println("[DBConnection] PASSWORD length: " + (PASSWORD != null ? PASSWORD.length() : 0));

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("[DBConnection] MySQL JDBC Driver loaded successfully.");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException("MySQL JDBC Driver not found!", e);
        }

        // Test connection on startup
        try {
            Connection testConn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("[DBConnection] TEST CONNECTION SUCCESSFUL!");
            testConn.close();
        } catch (SQLException e) {
            System.out.println("[DBConnection] TEST CONNECTION FAILED: " + e.getMessage());
        }
    }

    /**
     * Returns a new database connection.
     * Each caller is responsible for closing the connection.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
