package com.ebankdb.dao;

import com.ebankdb.config.DBConnection;
import com.ebankdb.model.Account;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {
    public List<Account> getAccountsByCustomerId(int customerId) {
        List<Account> accounts = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT * FROM Account WHERE customer_id=? AND status!='Closed'";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, customerId);
            ResultSet rs = resources.track(ps.executeQuery());

            while (rs.next()) {
                Account acc = new Account();
                acc.setAccountId(rs.getInt("account_id"));
                acc.setCustomerId(rs.getInt("customer_id"));
                acc.setBranchId(rs.getInt("branch_id"));
                acc.setBalance(rs.getBigDecimal("balance"));
                acc.setAccountType(rs.getString("account_type"));
                acc.setStatus(rs.getString("status"));
                acc.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                accounts.add(acc);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return accounts;
    }

    public List<Account> getAllAccounts(){
        List<Account> accounts = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT * FROM Account WHERE status!='Closed'";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ResultSet rs = resources.track(ps.executeQuery());

            while(rs.next()){
                Account acc = new Account();
                acc.setAccountId(rs.getInt("account_id"));
                acc.setCustomerId(rs.getInt("customer_id"));
                acc.setBranchId(rs.getInt("branch_id"));
                acc.setBalance(rs.getBigDecimal("balance"));
                acc.setAccountType(rs.getString("account_type"));
                acc.setStatus(rs.getString("status"));
                acc.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                accounts.add(acc);
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return accounts;
    }

    public List<Integer> getAllAccountIds(){
        List<Integer> list = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT account_id FROM Account WHERE status!='Closed'";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));

            ResultSet rs = resources.track(ps.executeQuery());

            while(rs.next())list.add(rs.getInt("account_id"));

        }catch(Exception e){
            e.printStackTrace();
        }
        return list;
    }

    public boolean createAccount(int customerId, int branchId, BigDecimal balance, String accountType) {
        return createAccount(customerId, branchId, balance, accountType, null);
    }

    /** Opening balance and ledger entry are committed together. Staff creation also records the actor. */
    public boolean createAccount(int customerId, int branchId, BigDecimal balance, String accountType, Integer employeeId) {
        if (customerId <= 0 || branchId <= 0 || !validMoney(balance, true) || !("Savings".equals(accountType) || "Current".equals(accountType)) || (employeeId != null && employeeId <= 0)) return false;
        try (JdbcTransaction tx = new JdbcTransaction(); JdbcResources resources = new JdbcResources()) {
            Connection conn = tx.connection;
            PreparedStatement ps = resources.track(conn.prepareStatement("INSERT INTO Account(customer_id,branch_id,balance,account_type,status,created_at) VALUES (?,?,?,?,'Active',NOW())", java.sql.Statement.RETURN_GENERATED_KEYS));
            ps.setInt(1,customerId); ps.setInt(2,branchId); ps.setBigDecimal(3,balance); ps.setString(4,accountType);
            if (ps.executeUpdate()!=1) return false;
            int accountId;
            try (ResultSet keys=ps.getGeneratedKeys()) { if(!keys.next()) return false; accountId=keys.getInt(1); }
            if(balance.signum()>0) {
                PreparedStatement entry=resources.track(conn.prepareStatement("INSERT INTO Transactions(account_id,txn_type,amount,txn_date,status,destination_acc) VALUES (?,'Credit',?,NOW(),'Deposit',NULL)"));
                entry.setInt(1,accountId); entry.setBigDecimal(2,balance); if(entry.executeUpdate()!=1) return false;
            }
            if(employeeId!=null) {
                PreparedStatement log=resources.track(conn.prepareStatement("INSERT INTO Audit_Log(employee_id,action,action_date,description) VALUES (?,'Account Opened',NOW(),?)"));
                log.setInt(1,employeeId);log.setString(2,"Account "+accountId+" opened for customer "+customerId);if(log.executeUpdate()!=1)return false;
            }
            tx.commit();return true;
        } catch(Exception ex) {ex.printStackTrace();return false;}
    }

    public void closeAccount(Connection conn, int accountID) {
        java.sql.Savepoint checkpoint = null;
        try {
            if (conn.getAutoCommit()) throw new IllegalStateException("Account closure requires a transaction");
            checkpoint = conn.setSavepoint();
            try (PreparedStatement lock = conn.prepareStatement("SELECT account_id FROM Account WHERE account_id=? FOR UPDATE")) {
                lock.setInt(1, accountID);
                try (ResultSet row = lock.executeQuery()) { if (!row.next()) throw new IllegalStateException("Unknown account"); }
            }
            int history = depositCount(conn, accountID);
            String sql = "UPDATE Account SET status='Closed' WHERE account_id=? AND status<>'Closed' AND balance=0 AND NOT EXISTS (SELECT 1 FROM Fixed_Deposit WHERE account_id=? AND status='Active')";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1,accountID); ps.setInt(2,accountID);
                if (ps.executeUpdate()!=1) throw new IllegalStateException("Closure requires zero balance and no active fixed deposits");
            }
            if (history != depositCount(conn,accountID)) throw new IllegalStateException("Legacy trigger attempted to delete fixed deposit history; apply database upgrade");
            conn.releaseSavepoint(checkpoint);
        } catch (SQLException | IllegalStateException ex) {
            if (checkpoint != null) try { conn.rollback(checkpoint); } catch (SQLException rollback) { ex.addSuppressed(rollback); }
            throw new IllegalStateException("Account closure failed: " + ex.getMessage(), ex);
        }
    }

    private int depositCount(Connection conn,int accountId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT fd_id FROM Fixed_Deposit WHERE account_id=? FOR UPDATE")) {
            ps.setInt(1,accountId);
            try (ResultSet rows=ps.executeQuery()) { int count=0; while(rows.next()) count++; return count; }
        }
    }

    public void freezeAccount(Connection conn, int accountId) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE Account SET status='Frozen' WHERE account_id=? AND status='Active'")) {
            ps.setInt(1, accountId);
            if (ps.executeUpdate() != 1) throw new IllegalStateException("Account status does not permit this action");
        } catch (SQLException ex) { throw new IllegalStateException("Account status update failed", ex); }
    }

    public void activateAccount(Connection conn, int accountId) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE Account SET status='Active' WHERE account_id=? AND status='Frozen'")) {
            ps.setInt(1, accountId);
            if (ps.executeUpdate() != 1) throw new IllegalStateException("Account status does not permit this action");
        } catch (SQLException ex) { throw new IllegalStateException("Account status update failed", ex); }
    }
// Add this method to your AccountDAO class

    public boolean updateBalance(int accountId, BigDecimal newBalance) {
        if (!validMoney(newBalance, true)) return false;
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());
            String sql = "UPDATE Account SET balance = ? WHERE account_id = ? AND status='Active'";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setBigDecimal(1, newBalance);
            ps.setInt(2, accountId);

            int result = ps.executeUpdate();
            return result > 0;
        } catch (SQLException | IllegalStateException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Alternative method if you want to deduct/add specific amount
    public boolean deductAmount(int accountId, BigDecimal amount) {
        if (!validMoney(amount, false)) return false;
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());
            String sql = "UPDATE Account SET balance = balance - ? WHERE account_id = ? AND status='Active' AND balance >= ?";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setBigDecimal(1, amount);
            ps.setInt(2, accountId);
            ps.setBigDecimal(3, amount);

            int result = ps.executeUpdate();
            return result > 0;
        } catch (SQLException | IllegalStateException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean addAmount(int accountId, BigDecimal amount) {
        if (!validMoney(amount, false)) return false;
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());
            String sql = "UPDATE Account SET balance = balance + ? WHERE account_id = ? AND status='Active' AND balance <= 9999999999.99 - ?";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setBigDecimal(1, amount);
            ps.setInt(2, accountId);
            ps.setBigDecimal(3, amount);

            int result = ps.executeUpdate();
            return result > 0;
        } catch (SQLException | IllegalStateException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isFrozen(int accountId){
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT status FROM Account WHERE account_id=?";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, accountId);
            ResultSet rs = resources.track(ps.executeQuery());

            if(rs.next()){
                String status = rs.getString("status");
                if(status.equalsIgnoreCase("Frozen")){
                    return true;
                }
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return false;
    }

    public boolean isClosed(int accountId){
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT status FROM Account WHERE account_id=?";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, accountId);

            ResultSet rs = resources.track(ps.executeQuery());

            if(rs.next()){
                return rs.getString("status").equalsIgnoreCase("Closed");
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return false;
    }

    public BigDecimal getBalance(int accountId){
        BigDecimal balance = BigDecimal.ZERO;
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT balance FROM Account WHERE account_id=?";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, accountId);

            ResultSet rs = resources.track(ps.executeQuery());

            if(rs.next()){
                balance = rs.getBigDecimal("balance");
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return balance;
    }

    public boolean addFunds(int accountId, BigDecimal amount) {
        return addFundsInternal(accountId, amount, null);
    }

    public boolean addFunds(int accountId, BigDecimal amount, int customerId) {
        if (customerId <= 0) return false;
        return addFundsInternal(accountId, amount, customerId);
    }

    private boolean addFundsInternal(int accountId, BigDecimal amount, Integer customerId) {
        if (!validMoney(amount, false)) return false;
        try (JdbcTransaction tx = new JdbcTransaction(); JdbcResources resources = new JdbcResources()) {
            Connection conn = tx.connection;

            String check = "SELECT status, customer_id FROM Account WHERE account_id=? FOR UPDATE";
            PreparedStatement psCheck = resources.track(conn.prepareStatement(check));
            psCheck.setInt(1, accountId);

            ResultSet rs = resources.track(psCheck.executeQuery());

            if (!rs.next() || !"Active".equals(rs.getString("status")) || (customerId != null && rs.getInt("customer_id") != customerId)) return false;

            String update = "UPDATE Account SET balance = balance + ? WHERE account_id=? AND status='Active' AND balance <= 9999999999.99 - ?";
            PreparedStatement ps1 = resources.track(conn.prepareStatement(update));
            ps1.setBigDecimal(1, amount);
            ps1.setInt(2, accountId);
            ps1.setBigDecimal(3, amount);
            if (ps1.executeUpdate() != 1) return false;

            String txn = "INSERT INTO Transactions(account_id, txn_type, amount, txn_date, status, destination_acc) VALUES (?, 'Credit', ?, NOW(), 'Deposit', NULL)";
            PreparedStatement ps2 = resources.track(conn.prepareStatement(txn));
            ps2.setInt(1, accountId);
            ps2.setBigDecimal(2, amount);
            ps2.executeUpdate();

            tx.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Account> getAccountsByFilter(int accountId) {
        List<Account> list = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT * FROM Account WHERE account_id=?";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, accountId);

            ResultSet rs = resources.track(ps.executeQuery());

            while (rs.next()) {
                Account acc = new Account();
                acc.setAccountId(rs.getInt("account_id"));
                acc.setCustomerId(rs.getInt("customer_id"));
                acc.setBranchId(rs.getInt("branch_id"));
                acc.setBalance(rs.getBigDecimal("balance"));
                acc.setAccountType(rs.getString("account_type"));
                acc.setStatus(rs.getString("status"));
                acc.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                list.add(acc);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<Integer> getAccountIdsByStatus(String status) {
        List<Integer> list = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT account_id FROM Account WHERE status=?";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setString(1, status);

            ResultSet rs = resources.track(ps.executeQuery());

            while (rs.next()) {
                list.add(rs.getInt("account_id"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Integer> getAccountIdsByNotClosed() {
        List<Integer> list = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT account_id FROM Account WHERE status != 'Closed'";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));

            ResultSet rs = resources.track(ps.executeQuery());

            while (rs.next()) {
                list.add(rs.getInt("account_id"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    public boolean ownsAccount(int customerId, int accountId) {
        if (customerId <= 0 || accountId <= 0) return false;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM Account WHERE account_id=? AND customer_id=?")) {
            ps.setInt(1, accountId); ps.setInt(2, customerId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException | IllegalStateException ex) { return false; }
    }

    public static boolean validMoney(BigDecimal amount, boolean allowZero) {
        return amount != null && (allowZero ? amount.signum() >= 0 : amount.signum() > 0)
                && amount.compareTo(new BigDecimal("9999999999.99")) <= 0
                && amount.stripTrailingZeros().scale() <= 2;
    }
}
