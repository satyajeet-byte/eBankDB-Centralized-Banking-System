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

@WebServlet("/deleteBeneficiary")
public class DeleteBeneficiaryServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest request,HttpServletResponse response) throws IOException {
        int id=WebSupport.id(request,"id"), customerId=WebSupport.customerId(request);
        if(new BeneficiaryDAO().getBeneficiariesByCustomer(customerId).stream().noneMatch(b -> b.getBeneficiaryId()==id)){response.sendError(403);return;}
        WebSupport.confirm(request,response,"deleteBeneficiary","Delete beneficiary?",Map.of("id",Integer.toString(id)),"viewBeneficiaries");
    }
    @Override protected void doPost(HttpServletRequest request,HttpServletResponse response) throws IOException {
        int id=WebSupport.id(request,"id");
        if(!new BeneficiaryDAO().deleteBeneficiary(id,WebSupport.customerId(request))){response.sendError(403,"Beneficiary unavailable or deletion failed");return;}
        WebSupport.redirect(request,response,"viewBeneficiaries");
    }
}
