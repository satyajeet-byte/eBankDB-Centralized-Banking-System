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

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest request,HttpServletResponse response) throws IOException {
        User user = WebSupport.user(request);
        WebSupport.confirm(request,response,"logout","Sign out?",Map.of(),user.getRole().toLowerCase(Locale.ROOT)+"/dashboard.jsp");
    }
    @Override protected void doPost(HttpServletRequest request,HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false); if (session != null) session.invalidate();
        WebSupport.redirect(request,response,"login.jsp");
    }
}
