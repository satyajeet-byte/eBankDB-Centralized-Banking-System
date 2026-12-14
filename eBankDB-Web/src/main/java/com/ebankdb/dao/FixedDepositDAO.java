package com.ebankdb.dao;

import com.ebankdb.config.DBConnection;
import com.ebankdb.model.FixedDeposit;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class FixedDepositDAO {
    /** Creates the deposit, debits its funding account and records the debit atomically. */
    public boolean createFD(int customerId, int accountId, BigDecimal amount, double interestRate, Date maturityDate) {
        if (customerId <= 0 || accountId <= 0 || !AccountDAO.validMoney(amount, false)
                || amount.compareTo(new BigDecimal("1000")) < 0 || !Double.isFinite(interestRate)
                || interestRate < 0 || interestRate > 999.99 || BigDecimal.valueOf(interestRate).stripTrailingZeros().scale() > 2
                || maturityDate == null || !maturityDate.toLocalDate().isAfter(LocalDate.now())) return false;
        try (JdbcTransaction tx = new JdbcTransaction(); JdbcResources resources = new JdbcResources()) {
            Connection conn = tx.connection;
            PreparedStatement debit = resources.track(conn.prepareStatement("UPDATE Account SET balance=balance-? WHERE account_id=? AND customer_id=? AND status='Active' AND balance>=?"));
            debit.setBigDecimal(1, amount); debit.setInt(2, accountId); debit.setInt(3, customerId); debit.setBigDecimal(4, amount);
            if (debit.executeUpdate() != 1) return false;
            PreparedStatement fd = resources.track(conn.prepareStatement("INSERT INTO Fixed_Deposit (customer_id, account_id, deposit_amt, interest_rate, start_date, maturity_date, status) VALUES (?, ?, ?, ?, CURDATE(), ?, 'Active')"));
            fd.setInt(1, customerId); fd.setInt(2, accountId); fd.setBigDecimal(3, amount); fd.setBigDecimal(4, BigDecimal.valueOf(interestRate)); fd.setDate(5, maturityDate);
            if (fd.executeUpdate() != 1) return false;
            PreparedStatement ledger = resources.track(conn.prepareStatement("INSERT INTO Transactions(account_id, txn_type, amount, txn_date, status, destination_acc) VALUES (?, 'Debit', ?, NOW(), 'FD Created', NULL)"));
            ledger.setInt(1, accountId); ledger.setBigDecimal(2, amount);
            if (ledger.executeUpdate() != 1) return false;
            tx.commit(); return true;
        } catch (SQLException | IllegalStateException ex) { ex.printStackTrace(); return false; }
    }

    public List<FixedDeposit> getFDsByCustomer(int customerId) {
        List<FixedDeposit> list = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());
            String sql = "SELECT * FROM Fixed_Deposit WHERE customer_id=?";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, customerId);
            ResultSet rs = resources.track(ps.executeQuery());

            while (rs.next()) {
                FixedDeposit fd = new FixedDeposit();
                fd.setFdId(rs.getInt("fd_id"));
                fd.setCustomerId(rs.getInt("customer_id"));
                fd.setAccountId(rs.getInt("account_id"));
                fd.setDepositAmt(rs.getBigDecimal("deposit_amt"));
                fd.setInterestRateDecimal(rs.getBigDecimal("interest_rate"));
                fd.setStartDate(rs.getDate("start_date").toLocalDate());
                fd.setMaturityDate(rs.getDate("maturity_date").toLocalDate());
                fd.setStatus(rs.getString("status"));

                // Calculate maturity amount since it's not stored in DB
                BigDecimal principal = rs.getBigDecimal("deposit_amt");
                BigDecimal rate = fd.getInterestRateDecimal();
                LocalDate start = rs.getDate("start_date").toLocalDate();
                LocalDate maturity = rs.getDate("maturity_date").toLocalDate();
                long days = ChronoUnit.DAYS.between(start, maturity);
                BigDecimal years = BigDecimal.valueOf(days).divide(BigDecimal.valueOf(365), 10, RoundingMode.HALF_UP);
                BigDecimal rateBD = rate;
                BigDecimal interestAmount = principal.multiply(rateBD).multiply(years).divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);
                BigDecimal maturityAmount = principal.add(interestAmount).setScale(2, RoundingMode.HALF_UP);
                fd.setMaturityAmt(maturityAmount);

                list.add(fd);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean breakFD(int fdId) {
        return breakFDInternal(fdId, null);
    }

    public boolean breakFD(int fdId, int customerId) {
        if (customerId <= 0) return false;
        return breakFDInternal(fdId, customerId);
    }

    private boolean breakFDInternal(int fdId, Integer customerId) {
        try (JdbcTransaction tx = new JdbcTransaction(); JdbcResources resources = new JdbcResources()) {
            Connection conn = tx.connection;

            // Discover account, then acquire its lock before locking the deposit.
            int fundingAccount;
            try (PreparedStatement find = conn.prepareStatement("SELECT account_id FROM Fixed_Deposit WHERE fd_id=?")) {
                find.setInt(1, fdId);
                try (ResultSet row = find.executeQuery()) { if (!row.next()) return false; fundingAccount = row.getInt(1); }
            }
            try (PreparedStatement lock = conn.prepareStatement("SELECT customer_id, status FROM Account WHERE account_id=? FOR UPDATE")) {
                lock.setInt(1, fundingAccount);
                try (ResultSet row = lock.executeQuery()) {
                    if (!row.next() || !"Active".equals(row.getString("status")) || (customerId != null && row.getInt("customer_id") != customerId)) return false;
                }
            }
            String getFD = "SELECT account_id, deposit_amt FROM Fixed_Deposit WHERE fd_id=? AND status='Active'" + (customerId == null ? "" : " AND customer_id=?") + " FOR UPDATE";
            PreparedStatement ps1 = resources.track(conn.prepareStatement(getFD));
            ps1.setInt(1, fdId);
            if (customerId != null) ps1.setInt(2, customerId);
            ResultSet rs = resources.track(ps1.executeQuery());

            if(rs.next()) {
                int accountId = rs.getInt("account_id");
                BigDecimal amount = rs.getBigDecimal("deposit_amt");
                if (accountId != fundingAccount) return false;

                String credit = "UPDATE Account SET balance = balance + ? WHERE account_id=? AND status='Active' AND balance <= 9999999999.99 - ?";
                PreparedStatement ps2 = resources.track(conn.prepareStatement(credit));
                ps2.setBigDecimal(1, amount);
                ps2.setInt(2, accountId);
                ps2.setBigDecimal(3, amount);
                if (ps2.executeUpdate() != 1) return false;

                String update = "UPDATE Fixed_Deposit SET status='Closed' WHERE fd_id=?";
                PreparedStatement ps3 = resources.track(conn.prepareStatement(update));
                ps3.setInt(1, fdId);
                ps3.executeUpdate();

                String txn = "INSERT INTO Transactions(account_id, txn_type, amount, txn_date, status, destination_acc) VALUES (?, 'Credit', ?, NOW(), 'FD Broken', NULL)";
                PreparedStatement ps4 = resources.track(conn.prepareStatement(txn));
                ps4.setInt(1, accountId);
                ps4.setBigDecimal(2, amount);
                ps4.executeUpdate();

                tx.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public int getAccountIdByFdId(int fdId){
        int accountId = -1;
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());
            String sql = "SELECT account_id FROM Fixed_Deposit WHERE fd_id=?";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ps.setInt(1, fdId);
            ResultSet rs = resources.track(ps.executeQuery());
            if(rs.next()){
                accountId = rs.getInt("account_id");
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return accountId;
    }
}