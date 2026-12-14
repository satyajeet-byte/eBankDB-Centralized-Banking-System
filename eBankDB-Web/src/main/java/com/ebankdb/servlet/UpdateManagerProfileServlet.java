package com.ebankdb.servlet;

import com.ebankdb.config.DBConnection;
import com.ebankdb.dao.EmployeeDAO;
import com.ebankdb.dao.ManagerDAO;
import com.ebankdb.model.Manager;
import com.ebankdb.model.Employee;
import com.ebankdb.model.User;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/updateManagerProfile")
public class UpdateManagerProfileServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        Employee currentEmployee = new EmployeeDAO().getEmployeeByUserId(user.getUserId());
        if (currentEmployee == null) { response.sendError(403); return; }
        int branchId = currentEmployee.getBranchId();

        // VALIDATIONS
        if (!WebSupport.name(name)) {
            error(request, response, "Invalid name");
            return;
        }

        if (phone == null || !phone.matches("\\d{10}")) {
            error(request, response, "Invalid phone");
            return;
        }

        if (!WebSupport.email(email)) {
            error(request, response, "Invalid email");
            return;
        }

        ManagerDAO managerDAO = new ManagerDAO();

        // Update manager profile
        boolean updated = managerDAO.updateManagerProfile(user.getUserId(), name, email, phone, branchId);

        if (updated) {
            // IMPORTANT: Fetch the updated manager from database and update session
            Manager updatedManager = managerDAO.getManagerByUserId(user.getUserId());
            session.setAttribute("manager", updatedManager);

            // Also update employee in session
            EmployeeDAO employeeDAO = new EmployeeDAO();
            session.setAttribute("employee", employeeDAO.getEmployeeByUserId(user.getUserId()));

            request.setAttribute("success", "Profile updated successfully");
        } else {
            request.setAttribute("error", "Error updating profile");
        }

        // Reload updated profile for the form
        Map<String, Object> profile = getEmployeeWithManagerDetails(user.getUserId());
        request.setAttribute("profile", profile);

        // Load branches
        List<Map<String, Object>> branches = loadBranches();
        request.setAttribute("branches", branches);

        request.getRequestDispatcher("/manager/editProfile.jsp").forward(request, response);
    }

    private void error(HttpServletRequest request, HttpServletResponse response, String msg)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        Map<String, Object> profile = getEmployeeWithManagerDetails(user.getUserId());
        request.setAttribute("profile", profile);
        request.setAttribute("error", msg);

        List<Map<String, Object>> branches = loadBranches();
        request.setAttribute("branches", branches);

        request.getRequestDispatcher("/manager/editProfile.jsp").forward(request, response);
    }

    private Map<String,Object> getEmployeeWithManagerDetails(int userId) { return new EmployeeDAO().getEmployeeWithManagerDetails(userId); }
    private List<Map<String,Object>> loadBranches() { return WebSupport.branches(); }
}
