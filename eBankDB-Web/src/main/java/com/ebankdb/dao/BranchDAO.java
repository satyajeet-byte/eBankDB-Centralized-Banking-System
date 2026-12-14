package com.ebankdb.dao;

import com.ebankdb.config.DBConnection;
import com.ebankdb.model.Branch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BranchDAO {

    public List<Branch> getAllBranches(){
        List<Branch> list = new ArrayList<>();
        try (JdbcResources resources = new JdbcResources()) {
            Connection conn = resources.track(DBConnection.getConnection());

            String sql = "SELECT * FROM Branch";
            PreparedStatement ps = resources.track(conn.prepareStatement(sql));
            ResultSet rs = resources.track(ps.executeQuery());

            while(rs.next()){
                Branch b = new Branch();
                b.setBranchId(rs.getInt("branch_id"));
                b.setBranchName(rs.getString("branch_name"));
                b.setAddress(rs.getString("address"));
                b.setIfsc(rs.getString("IFSC"));
                list.add(b);
            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return list;
    }
}