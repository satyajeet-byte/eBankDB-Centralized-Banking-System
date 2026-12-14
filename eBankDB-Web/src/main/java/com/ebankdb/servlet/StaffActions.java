package com.ebankdb.servlet;
import com.ebankdb.config.DBConnection;
import com.ebankdb.dao.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;

final class StaffActions {
    private StaffActions() {}
    static void handle(HttpServletRequest r,HttpServletResponse s,boolean manager,boolean post) throws IOException {
        String route=manager?"managerAccountAction":"employeeAccountAction", back=manager?"managerAccounts":"manageAccounts";
        String action=r.getParameter("action");
        if ("showAll".equals(action) || action==null || action.isBlank()) {
            String id=r.getParameter("accountId");
            if (!"showAll".equals(action) && id!=null && !id.isBlank()) back+="?accountId="+WebSupport.positiveId(id);
            WebSupport.redirect(r,s,back);return;
        }
        action=action.toLowerCase(Locale.ROOT);
        if(!Set.of("freeze","activate","close").contains(action) || ("close".equals(action)&&!manager)){s.sendError(403);return;}
        int accountId=WebSupport.id(r,"accountId");
        String search=r.getParameter("currentSearchId");
        Map<String,String> fields=new LinkedHashMap<>();fields.put("accountId",Integer.toString(accountId));fields.put("action",action);
        if(search!=null&&!search.isBlank()){search=Integer.toString(WebSupport.positiveId(search));fields.put("currentSearchId",search);back+="?accountId="+search;}
        if(!post){WebSupport.confirm(r,s,route,action+" account "+accountId+"?",fields,back);return;}
        int employeeId=new EmployeeDAO().getEmployeeIdByUserId(WebSupport.user(r).getUserId());
        if(employeeId<=0){s.sendError(403);return;}
        boolean success=false;
        try(Connection conn=DBConnection.getConnection()){
            conn.setAutoCommit(false);
            try {
                try(PreparedStatement p=conn.prepareStatement("SET @logged_in_employee_id = ?")){p.setInt(1,employeeId);p.execute();}
                AccountDAO dao=new AccountDAO();
                switch(action){case "freeze" -> dao.freezeAccount(conn,accountId);case "activate" -> dao.activateAccount(conn,accountId);case "close" -> dao.closeAccount(conn,accountId);default -> throw new IllegalArgumentException();}
                conn.commit();success=true;
            }catch(Exception ex){conn.rollback();java.util.logging.Logger.getLogger(StaffActions.class.getName()).log(java.util.logging.Level.WARNING,"Account status change rejected",ex);}
        }catch(SQLException|IllegalStateException ex){java.util.logging.Logger.getLogger(StaffActions.class.getName()).log(java.util.logging.Level.WARNING,"Account action failed",ex);}
        if(!success) back+=(back.contains("?")?"&":"?")+"error=actionFailed";
        WebSupport.redirect(r,s,back);
    }
}
