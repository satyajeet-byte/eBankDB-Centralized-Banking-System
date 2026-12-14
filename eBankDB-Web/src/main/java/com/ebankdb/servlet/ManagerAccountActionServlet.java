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

@WebServlet("/managerAccountAction")
public class ManagerAccountActionServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest r,HttpServletResponse s)throws IOException { StaffActions.handle(r,s,true,false); }
    @Override protected void doPost(HttpServletRequest r,HttpServletResponse s)throws IOException { StaffActions.handle(r,s,true,true); }
}
