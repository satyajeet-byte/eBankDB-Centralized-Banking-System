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

@WebServlet("/signup")
public class SignupServlet extends HttpServlet {
    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = request.getParameter("username"), password = request.getParameter("password"), role = request.getParameter("role");
        if (!"Customer".equals(role)) { WebSupport.redirect(request,response,"signup.jsp?error=role"); return; }
        if (username == null || username.isBlank() || username.trim().length()>50 || password == null || password.length()<8 || password.length()>128) { WebSupport.redirect(request,response,"signup.jsp?error=1"); return; }
        UserDAO dao = new UserDAO();
        if (!dao.register(username.trim(),password,"Customer")) { WebSupport.redirect(request,response,"signup.jsp?error=1"); return; }
        User user = dao.login(username.trim(),password);
        if (user == null) { WebSupport.redirect(request,response,"login.jsp?error=1"); return; }
        HttpSession old = request.getSession(false); if (old != null) old.invalidate();
        HttpSession session = request.getSession(true); session.setMaxInactiveInterval(20*60); session.setAttribute("user",user);
        WebSupport.redirect(request,response,"customer/profile.jsp");
    }
}
