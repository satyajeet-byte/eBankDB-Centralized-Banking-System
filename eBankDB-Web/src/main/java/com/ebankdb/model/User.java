package com.ebankdb.model;

import java.time.LocalDateTime;

/** Authenticated user identity; credentials are handled by the DAO. */
public class User {

    private int userId;
    private String username;
    // Legacy form compatibility only; never populate on authenticated users.
    private transient String password;
    private String role;
    private LocalDateTime createdAt;

    public static final String ROLE_CUSTOMER = "Customer";
    public static final String ROLE_EMPLOYEE = "Employee";
    public static final String ROLE_MANAGER = "Manager";

    public User() {}

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    /** @deprecated Credentials belong in request processing, not the authenticated identity. */
    @Deprecated
    public String getPassword() {
        return password;
    }

    /** @deprecated Retained until all servlet callers are reviewed. */
    @Deprecated
    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
