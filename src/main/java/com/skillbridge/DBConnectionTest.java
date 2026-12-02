package com.skillbridge;

import com.skillbridge.util.DBConnection;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnectionTest {

    public static void main(String[] args) {
        System.out.println("Testing SkillBridge JDBC Connection...");
        System.out.println("URL : " + DBConnection.getUrl());
        System.out.println("User: " + DBConnection.getUser());

        try (Connection connection = DBConnection.getConnection()) {
            DatabaseMetaData meta = connection.getMetaData();
            System.out.println("JDBC Connection Successful!");
            System.out.println("Server: " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
            System.out.println("Catalog: " + connection.getCatalog());

            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery("SHOW TABLES")) {
                System.out.println("Tables in skillbridge_db:");
                while (rs.next()) {
                    System.out.println(" - " + rs.getString(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Database Connection Failed!");
            e.printStackTrace();
        }
    }
}
