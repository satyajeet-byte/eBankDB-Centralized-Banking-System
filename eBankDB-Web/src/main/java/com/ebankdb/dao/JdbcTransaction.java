package com.ebankdb.dao;
import java.sql.*;
import com.ebankdb.config.DBConnection;
final class JdbcTransaction implements AutoCloseable {
    final Connection connection;
    private boolean committed;
    JdbcTransaction() throws SQLException {
        connection = DBConnection.getConnection();
        try { connection.setAutoCommit(false); }
        catch (SQLException ex) { try { connection.close(); } catch (SQLException close) { ex.addSuppressed(close); } throw ex; }
    }
    void commit() throws SQLException { connection.commit(); committed = true; }
    public void close() throws SQLException {
        if (committed) {
            try { connection.close(); }
            catch (SQLException ex) { java.util.logging.Logger.getLogger(JdbcTransaction.class.getName()).log(java.util.logging.Level.WARNING, "Connection close after commit failed", ex); }
        } else {
            try { connection.rollback(); } finally { connection.close(); }
        }
    }
}
