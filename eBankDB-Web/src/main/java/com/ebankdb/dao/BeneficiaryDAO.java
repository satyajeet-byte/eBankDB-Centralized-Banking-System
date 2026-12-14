package com.ebankdb.dao;

import com.ebankdb.config.DBConnection;
import com.ebankdb.model.Beneficiary;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BeneficiaryDAO {
    public String addBeneficiary(int customerId, String name, String accountNumber) {
        if (name == null || name.trim().isEmpty() || accountNumber == null) return "Invalid beneficiary details";
        try { int id = Integer.parseInt(accountNumber.trim()); if (id <= 0) return "Invalid account number"; accountNumber = Integer.toString(id); } catch (NumberFormatException ex) { return "Invalid account number"; }
        name = name.trim();
        try (JdbcTransaction tx = new JdbcTransaction(); JdbcResources resources = new JdbcResources()) {
            Connection conn = tx.connection;
            PreparedStatement owner = resources.track(conn.prepareStatement("SELECT customer_id FROM Customer WHERE customer_id=? FOR UPDATE"));
            owner.setInt(1, customerId);
            try (ResultSet row = owner.executeQuery()) { if (!row.next()) return "Invalid customer"; }

            String check = "SELECT c.name FROM Account a JOIN Customer c ON a.customer_id = c.customer_id WHERE a.account_id = ? AND a.status='Active'";
            PreparedStatement ps1 = resources.track(conn.prepareStatement(check));
            ps1.setInt(1, Integer.parseInt(accountNumber));
            ResultSet rs = resources.track(ps1.executeQuery());

            if (!rs.next()) {
                return "Invalid account number";
            }

            String actualName = rs.getString("name");

            if (!actualName.equalsIgnoreCase(name)) {
                return "Beneficiary name does not match account holder";
            }

            PreparedStatement duplicate = resources.track(conn.prepareStatement("SELECT beneficiary_id FROM Beneficiary WHERE customer_id=? AND TRIM(beneficiary_AccNum)=? FOR UPDATE"));
            duplicate.setInt(1,customerId); duplicate.setString(2,accountNumber);
            try (ResultSet row=duplicate.executeQuery()) { if (row.next()) return "Beneficiary already exists"; }
            String sql = "INSERT INTO Beneficiary(customer_id, beneficiary_name, beneficiary_AccNum, date) VALUES (?, ?, ?, CURDATE())";
            PreparedStatement ps2 = resources.track(conn.prepareStatement(sql));
            ps2.setInt(1, customerId);
            ps2.setString(2, name);
            ps2.setString(3, accountNumber);
            if (ps2.executeUpdate()!=1) return "Unable to add beneficiary";
            tx.commit(); return "SUCCESS";

        } catch (SQLException e) {
            e.printStackTrace();
            return e.getErrorCode() == 1062 || "45000".equals(e.getSQLState()) ? "Beneficiary already exists" : "Unable to add beneficiary";
        } catch (IllegalStateException e) { return "Unable to add beneficiary"; }
    }

    public List<Beneficiary> getBeneficiariesByCustomer(int customerId) {
        List<Beneficiary> list = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT * FROM Beneficiary WHERE customer_id=?";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, customerId);
            ResultSet rs = resources.track(ps.executeQuery());

            while (rs.next()) {
                Beneficiary b = new Beneficiary();
                b.setBeneficiaryId(rs.getInt("beneficiary_id"));
                b.setCustomerId(rs.getInt("customer_id"));
                b.setBeneficiaryName(rs.getString("beneficiary_name"));
                b.setBeneficiaryAccNum(rs.getString("beneficiary_AccNum"));
                b.setDate(rs.getDate("date").toLocalDate());
                list.add(b);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean deleteBeneficiary(int beneficiaryId) {
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "DELETE FROM Beneficiary WHERE beneficiary_id=?";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, beneficiaryId);
            return ps.executeUpdate() == 1;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean checkBeneficiaryExists(int customerId, String accNum){
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT * FROM Beneficiary WHERE customer_id=? AND TRIM(beneficiary_AccNum)=TRIM(?)";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, customerId);
            ps.setString(2, accNum);

            ResultSet rs = resources.track(ps.executeQuery());

            return rs.next();

        }catch(Exception e){
            e.printStackTrace();
        }
        return false;
    }
    public boolean deleteBeneficiary(int beneficiaryId, int customerId) {
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM Beneficiary WHERE beneficiary_id=? AND customer_id=?")) {
            ps.setInt(1, beneficiaryId); ps.setInt(2, customerId);
            return ps.executeUpdate() == 1;
        } catch (SQLException | IllegalStateException ex) { return false; }
    }
}
