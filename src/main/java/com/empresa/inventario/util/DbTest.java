package com.empresa.inventario.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbTest {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/inventario_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        String user = "root";
        String password = "071203"; // Hardcoded from properties

        System.out.println("Testing connection to: " + url);
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("SUCCESS: Connection established!");
        } catch (SQLException e) {
            System.err.println("FAILURE: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
