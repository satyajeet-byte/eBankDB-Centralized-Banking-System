package com.ebankdb.servlet;

import com.ebankdb.dao.*;
import com.ebankdb.model.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.time.*;
import java.util.*;

@WebServlet("/breakFD")
public class BreakFDServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest request,HttpServletResponse response) throws IOException {
        int fdId = WebSupport.id(request,"fdId"), customerId=WebSupport.customerId(request);
        if (new FixedDepositDAO().getFDsByCustomer(customerId).stream().noneMatch(fd -> fd.getFdId()==fdId)) { response.sendError(403); return; }
        WebSupport.confirm(request,response,"breakFD","Break fixed deposit?",Map.of("fdId",Integer.toString(fdId)),"viewFDs");
    }
    @Override protected void doPost(HttpServletRequest request,HttpServletResponse response) throws IOException, ServletException {
        int fdId = WebSupport.id(request,"fdId"), customerId=WebSupport.customerId(request);
        FixedDepositDAO dao=new FixedDepositDAO();
        List<FixedDeposit> fds=dao.getFDsByCustomer(customerId);
        FixedDeposit fd=fds.stream().filter(item -> item.getFdId()==fdId).findFirst().orElse(null);
        if(fd==null){response.sendError(403);return;}
        AccountDAO accounts=new AccountDAO(); String error;
        if(accounts.isClosed(fd.getAccountId())) error="Account is Closed. Cannot break FD.";
        else if(accounts.isFrozen(fd.getAccountId())) error="Account is Frozen. Cannot break FD.";
        else if(!"Active".equals(fd.getStatus())) error="Fixed deposit is already closed";
        else if(dao.breakFD(fdId,customerId)){WebSupport.redirect(request,response,"viewFDs");return;}
        else error="Error breaking FD";
        request.setAttribute("error",error);request.setAttribute("fds",dao.getFDsByCustomer(customerId));
        request.getRequestDispatcher("/customer/fixedDeposits.jsp").forward(request,response);
    }
}
