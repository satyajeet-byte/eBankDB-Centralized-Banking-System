package com.ebankdb.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private DBConnection() {}
    public static Connection getConnection() {
        String url = setting("EBANK_DB_URL", "jdbc:mysql://localhost:3306/eBankDB");
        String user = setting("EBANK_DB_USER", "ebank_app");
        String password = setting("EBANK_DB_PASSWORD", null);
        if (password == null) throw new IllegalStateException("Set EBANK_DB_PASSWORD before starting Tomcat");
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException | SQLException ex) {
            throw new IllegalStateException("Unable to connect to eBankDB; check database configuration", ex);
        }
    }
    private static String setting(String name, String fallback) {
        String value = System.getenv(name);
        return value == null ? fallback : value;
    }
}
