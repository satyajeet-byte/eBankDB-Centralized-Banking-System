package com.ebankdb.dao;

import java.sql.*;
import java.util.ArrayDeque;
import java.util.Deque;

/** Closes JDBC resources in reverse acquisition order. Never tracks borrowed connections. */
final class JdbcResources implements AutoCloseable {
    private final Deque<AutoCloseable> resources = new ArrayDeque<>();
    <T extends AutoCloseable> T track(T resource) { resources.push(resource); return resource; }
    @Override public void close() {
        while (!resources.isEmpty()) {
            try { resources.pop().close(); }
            catch (Exception ex) { java.util.logging.Logger.getLogger(JdbcResources.class.getName()).log(java.util.logging.Level.WARNING, "JDBC resource close failed", ex); }
        }
    }
}
