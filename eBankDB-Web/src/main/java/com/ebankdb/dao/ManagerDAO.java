package com.ebankdb.dao;

import com.ebankdb.config.DBConnection;
import com.ebankdb.model.Manager;

import java.sql.*;
import java.util.*;

public class ManagerDAO {
    public void createManager(Connection conn, int employeeId, String name, String email, String phone) throws Exception {
        try (JdbcResources resources = new JdbcResources()) {
        String sql = "INSERT INTO Manager(employee_id, name, email, phone_no) VALUES (?,?,?,?)";

        PreparedStatement ps = resources.track(conn.prepareStatement(sql));
        ps.setInt(1,employeeId);
        ps.setString(2,name);
        ps.setString(3,email);
        ps.setString(4,phone);
        ps.executeUpdate();
            }
    }

    public boolean isManagerProfileComplete(int userId){
        boolean exists = false;
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = """
                SELECT m.employee_id
                FROM Manager m
                JOIN Employee e ON m.employee_id = e.employee_id
                WHERE e.user_id = ?
            """;

            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, userId);

            ResultSet rs = resources.track(ps.executeQuery());

            if(rs.next()){
                exists = true;
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return exists;
    }

    public boolean updateManagerProfile(int userId, String name, String email, String phone, int branchId) {
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement("UPDATE Employee e JOIN Manager m ON e.employee_id=m.employee_id JOIN `User` u ON e.user_id=u.user_id SET e.name=?, m.name=?, m.email=?, m.phone_no=? WHERE e.user_id=? AND u.role='Manager'")) {
            ps.setString(1,name); ps.setString(2,name); ps.setString(3,email); ps.setString(4,phone); ps.setInt(5,userId);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) { ex.printStackTrace(); return false; }
    }

    public List<Map<String, Object>> getCustomerDetails(){
        List<Map<String, Object>> list = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT * FROM Manager_Customer_Details";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));

            ResultSet rs = resources.track(ps.executeQuery());

            while(rs.next()){
                Map<String, Object> row = new HashMap<>();
                row.put("customer_id", rs.getInt("customer_id"));
                row.put("customer_name", rs.getString("customer_name"));
                row.put("email", rs.getString("email"));
                row.put("phone", rs.getString("phone"));
                row.put("account_id", rs.getObject("account_id")); // nullable
                row.put("account_type", rs.getString("account_type"));
                row.put("balance", rs.getBigDecimal("balance"));
                row.put("account_status", rs.getString("account_status"));
                row.put("branch_name", rs.getString("branch_name"));
                list.add(row);
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return list;
    }

    public List<Map<String, Object>> getCustomerDetailsById(int customerId){
        List<Map<String, Object>> list = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT * FROM Manager_Customer_Details WHERE customer_id = ?";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, customerId);

            ResultSet rs = resources.track(ps.executeQuery());

            while(rs.next()){
                Map<String, Object> row = new HashMap<>();
                row.put("customer_id", rs.getInt("customer_id"));
                row.put("customer_name", rs.getString("customer_name"));
                row.put("email", rs.getString("email"));
                row.put("phone", rs.getString("phone"));
                row.put("account_id", rs.getObject("account_id")); // nullable
                row.put("account_type", rs.getString("account_type"));
                row.put("balance", rs.getBigDecimal("balance"));
                row.put("account_status", rs.getString("account_status"));
                row.put("branch_name", rs.getString("branch_name"));
                list.add(row);
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return list;
    }

    public List<Map<String, Object>> getEmployeeDetails(){
        List<Map<String, Object>> list = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT * FROM Manager_Employee_Details";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));

            ResultSet rs = resources.track(ps.executeQuery());

            while(rs.next()){
                Map<String, Object> row = new HashMap<>();
                row.put("employee_id", rs.getInt("employee_id"));
                row.put("employee_name", rs.getString("employee_name"));
                row.put("designation", rs.getString("designation"));
                row.put("hire_date", rs.getDate("hire_date"));
                row.put("branch_name", rs.getString("branch_name"));
                row.put("ifsc", rs.getString("IFSC"));
                list.add(row);
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return list;
    }

    public List<Map<String, Object>> getEmployeeDetailsById(int employeeId){
        List<Map<String, Object>> list = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT * FROM Manager_Employee_Details WHERE employee_id = ?";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, employeeId);

            ResultSet rs = resources.track(ps.executeQuery());

            while(rs.next()){
                Map<String, Object> row = new HashMap<>();
                row.put("employee_id", rs.getInt("employee_id"));
                row.put("employee_name", rs.getString("employee_name"));
                row.put("designation", rs.getString("designation"));
                row.put("hire_date", rs.getDate("hire_date"));
                row.put("branch_name", rs.getString("branch_name"));
                row.put("ifsc", rs.getString("IFSC"));
                list.add(row);
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return list;
    }

    public List<Map<String, Object>> getAuditLogs(){
        List<Map<String, Object>> list = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT * FROM Manager_Audit_Log_View ORDER BY action_date DESC";

            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ResultSet rs = resources.track(ps.executeQuery());

            while(rs.next()){
                Map<String, Object> row = new HashMap<>();
                row.put("log_id", rs.getInt("log_id"));
                row.put("employee_id", rs.getInt("employee_id"));
                row.put("employee_name", rs.getString("employee_name"));
                row.put("action", rs.getString("action"));
                row.put("action_date", rs.getTimestamp("action_date"));
                row.put("description", rs.getString("description"));
                list.add(row);
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return list;
    }

    public List<Map<String, Object>> getAuditLogsByEmployeeId(int employeeId){
        List<Map<String, Object>> list = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT * FROM Manager_Audit_Log_View WHERE employee_id = ? ORDER BY action_date DESC";

            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, employeeId);

            ResultSet rs = resources.track(ps.executeQuery());

            while(rs.next()){
                Map<String, Object> row = new HashMap<>();
                row.put("log_id", rs.getInt("log_id"));
                row.put("employee_id", rs.getInt("employee_id"));
                row.put("employee_name", rs.getString("employee_name"));
                row.put("action", rs.getString("action"));
                row.put("action_date", rs.getTimestamp("action_date"));
                row.put("description", rs.getString("description"));
                list.add(row);
            }
            
        }catch(Exception e){
            e.printStackTrace();
        }
        return list;
    }

    public Manager getManagerByUserId(int userId) {
        Manager manager = null;

        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = """
            SELECT m.*
            FROM Manager m
            JOIN Employee e ON m.employee_id = e.employee_id
            WHERE e.user_id=?
        """;

            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, userId);

            ResultSet rs = resources.track(ps.executeQuery());

            if (rs.next()) {
                manager = new Manager();
                manager.setEmployeeId(rs.getInt("employee_id"));
                manager.setName(rs.getString("name"));
                manager.setEmail(rs.getString("email"));
                manager.setPhoneNo(rs.getString("phone_no"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return manager;
    }
}
