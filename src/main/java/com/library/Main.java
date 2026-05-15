package com.library;

import com.library.ui.MainDashboard;
import com.library.util.DatabaseConnection;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) {
        // Run database initialization
        initializeDatabase();

        // Start the Swing application
        SwingUtilities.invokeLater(() -> {
            try {
                // Set system look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            MainDashboard dashboard = new MainDashboard();
            dashboard.setVisible(true);
        });
    }

    private static void initializeDatabase() {
        try {
            // First connect to the server without specifying DB to create it
            try (Connection serverConn = DatabaseConnection.getServerConnection();
                 Statement stmt = serverConn.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS library_db");
            }

            // Now connect to the created DB and run the schema script
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement stmt = conn.createStatement()) {
                
                // Read schema.sql from resources
                InputStream is = Main.class.getResourceAsStream("/schema.sql");
                if (is != null) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                    StringBuilder sqlBuilder = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sqlBuilder.append(line).append("\n");
                    }
                    
                    // Split by semicolon to execute each statement separately
                    String[] sqlStatements = sqlBuilder.toString().split(";");
                    for (String sql : sqlStatements) {
                        if (sql.trim().length() > 0) {
                            stmt.executeUpdate(sql.trim());
                        }
                    }
                    System.out.println("Database schema initialized successfully.");
                } else {
                    System.err.println("Could not find schema.sql");
                }
            }
        } catch (Exception e) {
            System.err.println("Database initialization failed:");
            e.printStackTrace();
        }
    }
}
