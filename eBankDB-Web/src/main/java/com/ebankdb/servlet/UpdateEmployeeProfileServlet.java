package com.ebankdb.servlet;

import com.ebankdb.config.DBConnection;
import com.ebankdb.dao.EmployeeDAO;
import com.ebankdb.model.Employee;
import com.ebankdb.model.User;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.*;
import java.util.*;

@WebServlet("/updateEmployeeProfile")
public class UpdateEmployeeProfileServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String name = request.getParameter("name");
        Employee currentEmployee = new EmployeeDAO().getEmployeeByUserId(user.getUserId());
        if (currentEmployee == null) { response.sendError(403); return; }
        int branchId = currentEmployee.getBranchId();

        if (!WebSupport.name(name)) {
            error(request, response, "Invalid name");
            return;
        }

        EmployeeDAO dao = new EmployeeDAO();

        boolean updated = dao.updateEmployeeProfile(user.getUserId(), name, null, null, branchId);

        if (updated) {
            Employee updatedEmployee = dao.getEmployeeByUserId(user.getUserId());
            session.setAttribute("employee", updatedEmployee);

            Map<String, Object> profile = dao.getEmployeeWithManagerDetails(user.getUserId());
            request.setAttribute("profile", profile);
            request.setAttribute("success", "Profile updated successfully");
        } else {
            Map<String, Object> profile = dao.getEmployeeWithManagerDetails(user.getUserId());
            request.setAttribute("profile", profile);
            request.setAttribute("error", "Error updating profile");
        }

        loadBranches(request);

        request.getRequestDispatcher("/employee/editProfile.jsp").forward(request, response);
    }

    private void error(HttpServletRequest request, HttpServletResponse response, String msg)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        EmployeeDAO dao = new EmployeeDAO();
        Map<String, Object> profile = dao.getEmployeeWithManagerDetails(user.getUserId());

        request.setAttribute("profile", profile);
        request.setAttribute("error", msg);

        loadBranches(request);

        request.getRequestDispatcher("/employee/editProfile.jsp").forward(request, response);
    }

    private void loadBranches(HttpServletRequest request) { request.setAttribute("branches", WebSupport.branches()); }
}
