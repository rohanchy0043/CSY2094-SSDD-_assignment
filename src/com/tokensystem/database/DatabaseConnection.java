package com.tokensystem.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/token_system?createDatabaseIfNotExist=true";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // XAMPP default
    private static DatabaseConnection instance;
    private Connection connection;
    private String lastError;

    private DatabaseConnection() {
        connect();
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }

    private void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            lastError = null;
            System.out.println("SUCCESS: Database connected.");
        } catch (ClassNotFoundException e) {
            lastError = "MySQL JDBC Driver not found";
            connection = null;
        } catch (SQLException e) {
            lastError = "Database connection failed: " + e.getMessage();
            connection = null;
        }
    }

    public Connection getConnection() {
        if (connection == null || isClosed(connection)) {
            connect();
        }
        return connection;
    }

    public boolean isAvailable() {
        return getConnection() != null;
    }

    public String getLastError() {
        return lastError;
    }

    public void closeConnection() {
        if (connection != null) {
            try { connection.close(); } catch (SQLException e) { System.err.println("Failed to close connection: " + e.getMessage()); }
        }
    }

    private boolean isClosed(Connection connection) {
        try {
            return connection == null || connection.isClosed();
        } catch (SQLException e) {
            return true;
        }
    }
}