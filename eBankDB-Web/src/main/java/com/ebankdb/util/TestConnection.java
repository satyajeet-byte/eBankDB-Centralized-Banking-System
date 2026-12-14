package com.ebankdb.util;

import com.ebankdb.config.DBConnection;
import java.sql.Connection;

public final class TestConnection {
    private TestConnection() {}
    public static void main(String[] args) {
        try (Connection connection = DBConnection.getConnection()) {
            if (!connection.isValid(5)) throw new IllegalStateException("Database connection is not valid");
            System.out.println("Database connected successfully!");
        } catch (Exception ex) {
            System.err.println("Database connection failed. Verify EBANK_DB_URL, EBANK_DB_USER, EBANK_DB_PASSWORD and MySQL availability.");
            System.exit(1);
        }
    }
}
