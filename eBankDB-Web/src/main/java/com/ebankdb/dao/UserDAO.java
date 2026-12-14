package com.ebankdb.dao;

import com.ebankdb.config.DBConnection;
import com.ebankdb.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {
    public User login(String username, String password) {
        if (username == null || username.isBlank() || username.length() > 50 || password == null || password.length() > 128) return null;
        User user = null;
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT * FROM `User` WHERE username=?";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setString(1, username);
            ResultSet rs = resources.track(ps.executeQuery());

            if (rs.next() && PasswordHash.verify(password, rs.getString("password"))) {
                user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setRole(rs.getString("role"));
                user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return user;
    }

    public boolean register(String username, String password, String role) {
        return "Customer".equals(role) && insertUser(username,password,role);
    }

    /** Only for the trusted local provisioning CLI; never expose through a servlet. */
    public boolean provisionStaff(String username, String password, String role) {
        return ("Employee".equals(role) || "Manager".equals(role)) && insertUser(username,password,role);
    }

    private boolean insertUser(String username, String password, String role) {
        if (username == null || username.isBlank() || username.length() > 50 || password == null || password.length() < 8 || password.length() > 128) return false;
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String check = "SELECT 1 FROM `User` WHERE username=?";
            PreparedStatement ps1 = resources.track(conn.prepareStatement(check));
            ps1.setString(1, username);

            ResultSet rs = resources.track(ps1.executeQuery());

            if (rs.next()) {
                return false;
            }

            String sql = "INSERT INTO `User` (username, password, role, created_at) VALUES (?, ?, ?, NOW())";
            PreparedStatement ps2 = resources.track(conn.prepareStatement(sql));
            ps2.setString(1, username);
            ps2.setString(2, PasswordHash.hash(password));
            ps2.setString(3, role);
            ps2.executeUpdate();

            return true;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}