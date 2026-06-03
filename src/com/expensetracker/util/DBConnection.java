package com.expensetracker.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton Database Connection utility class.
 * Provides a centralized way to obtain MySQL connections.
 */
public class DBConnection {

    private static final String URL = System.getenv("DB_URL") != null 
        ? System.getenv("DB_URL") 
        : "jdbc:mysql://localhost:3306/expense_tracker?useSSL=false&serverTimezone=UTC";
    private static final String USER = System.getenv("DB_USER") != null 
        ? System.getenv("DB_USER") 
        : "root";
    private static final String PASSWORD = System.getenv("DB_PASSWORD") != null 
        ? System.getenv("DB_PASSWORD") 
        : "arun5209";

    static {
        System.out.println("[DBConnection] Initializing connection parameters...");
        System.out.println("[DBConnection] Env DB_URL: " + System.getenv("DB_URL"));
        System.out.println("[DBConnection] Env DB_USER: " + System.getenv("DB_USER"));
        System.out.println("[DBConnection] Env DB_PASSWORD length: " + (System.getenv("DB_PASSWORD") != null ? System.getenv("DB_PASSWORD").length() : "null"));
        System.out.println("[DBConnection] Effective URL: " + URL);
        System.out.println("[DBConnection] Effective USER: " + USER);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException("MySQL JDBC Driver not found!", e);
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
