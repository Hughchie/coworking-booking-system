package com.accelerate.coworking.database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

public final class DBConnectionTest {

    private DBConnectionTest() {
    }

    public static void main(String[] args) {
        System.out.println("Testing MySQL connection...");

        try (Connection connection = DBConnection.getConnection()) {
            if (!connection.isValid(2)) {
                System.err.println("Connection was created but is not valid.");
                return;
            }

            DatabaseMetaData metadata = connection.getMetaData();

            System.out.println("Connected successfully.");
            System.out.println("Database: " + connection.getCatalog());
            System.out.println(
                    "Server: "
                    + metadata.getDatabaseProductName()
                    + " "
                    + metadata.getDatabaseProductVersion()
            );
        } catch (SQLException ex) {
            System.err.println("Database connection failed.");
            System.err.println("Message: " + ex.getMessage());
            System.err.println("SQL state: " + ex.getSQLState());
            System.err.println("Error code: " + ex.getErrorCode());
            ex.printStackTrace();
        }
    }
}
