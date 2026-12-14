package com.ebankdb.servlet;

import com.ebankdb.dao.CustomerDAO;
import com.ebankdb.model.Customer;
import com.ebankdb.model.User;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;

@WebServlet("/updateCustomerProfile")
public class UpdateCustomerProfileServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if(user == null){
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String name = request.getParameter("name");
        String address = request.getParameter("address");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String dobStr = request.getParameter("dob");

        // NAME VALIDATION
        if(!WebSupport.name(name)){
            request.setAttribute("error", "Name must contain only alphabets");
            CustomerDAO dao = new CustomerDAO();
            Customer existingCustomer = dao.getCustomerByUserId(user.getUserId());
            request.setAttribute("customer", existingCustomer);
            request.getRequestDispatcher("/customer/editProfile.jsp").forward(request, response);
            return;
        }

        if (!WebSupport.email(email) || !WebSupport.address(address)) {
            request.setAttribute("error", "Invalid email or address");
            request.setAttribute("customer", new CustomerDAO().getCustomerByUserId(user.getUserId())); request.getRequestDispatcher("/customer/editProfile.jsp").forward(request,response); return;
        }

        // PHONE VALIDATION
        if(phone == null || !phone.matches("\\d{10}")){
            request.setAttribute("error", "Phone number must be exactly 10 digits");
            CustomerDAO dao = new CustomerDAO();
            Customer existingCustomer = dao.getCustomerByUserId(user.getUserId());
            request.setAttribute("customer", existingCustomer);
            request.getRequestDispatcher("/customer/editProfile.jsp").forward(request, response);
            return;
        }

        LocalDate dob;
        try{
            dob = LocalDate.parse(dobStr);
        } catch(Exception e){
            request.setAttribute("error", "Invalid date of birth");
            CustomerDAO dao = new CustomerDAO();
            Customer existingCustomer = dao.getCustomerByUserId(user.getUserId());
            request.setAttribute("customer", existingCustomer);
            request.getRequestDispatcher("/customer/editProfile.jsp").forward(request, response);
            return;
        }

        // Future date validation
        LocalDate today = LocalDate.now();
        if(dob.isAfter(today)){
            request.setAttribute("error", "Date of birth cannot be in the future");
            CustomerDAO dao = new CustomerDAO();
            Customer existingCustomer = dao.getCustomerByUserId(user.getUserId());
            request.setAttribute("customer", existingCustomer);
            request.getRequestDispatcher("/customer/editProfile.jsp").forward(request, response);
            return;
        }

        // Age validation (18+)
        if(Period.between(dob, today).getYears() < 18){
            request.setAttribute("error", "You must be at least 18 years old");
            CustomerDAO dao = new CustomerDAO();
            Customer existingCustomer = dao.getCustomerByUserId(user.getUserId());
            request.setAttribute("customer", existingCustomer);
            request.getRequestDispatcher("/customer/editProfile.jsp").forward(request, response);
            return;
        }

        CustomerDAO dao = new CustomerDAO();

        // Update the customer in database
        boolean updated = dao.updateCustomerProfile(user.getUserId(), name, address, email, phone, dob);

        if(updated){
            // IMPORTANT: Fetch the updated customer from database and update session
            Customer updatedCustomer = dao.getCustomerByUserId(user.getUserId());
            session.setAttribute("customer", updatedCustomer);

            request.setAttribute("success", "Profile updated successfully!");
            request.setAttribute("customer", updatedCustomer);
            request.getRequestDispatcher("/customer/editProfile.jsp").forward(request, response);
        } else {
            request.setAttribute("error", "Error updating profile. Please try again.");
            Customer existingCustomer = dao.getCustomerByUserId(user.getUserId());
            request.setAttribute("customer", existingCustomer);
            request.getRequestDispatcher("/customer/editProfile.jsp").forward(request, response);
        }
    }
}