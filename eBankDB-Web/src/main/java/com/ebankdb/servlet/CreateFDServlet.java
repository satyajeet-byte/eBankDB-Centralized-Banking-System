package com.ebankdb.servlet;

import com.ebankdb.dao.AccountDAO;
import com.ebankdb.dao.CustomerDAO;
import com.ebankdb.dao.FixedDepositDAO;
import com.ebankdb.model.User;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@WebServlet("/createFD")
public class CreateFDServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int accountId=WebSupport.id(request,"accountId");
        if (!WebSupport.owns(request,response,accountId)) return;
        request.setAttribute("accountId",accountId);
        request.getRequestDispatcher("/customer/createFD.jsp").forward(request,response);
    }
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if(user == null){
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        CustomerDAO customerDAO = new CustomerDAO();
        int customerId = customerDAO.getCustomerIdByUserId(user.getUserId());

        int accountId = WebSupport.id(request,"accountId");
        if (!WebSupport.owns(request,response,accountId)) return;
        String amountStr = request.getParameter("amount");
        String maturityStr = request.getParameter("maturity");

        BigDecimal amount;
        Date maturity;

        try {
            amount = WebSupport.money(amountStr,false);

            if(amount.compareTo(BigDecimal.ZERO) <= 0){
                request.setAttribute("error", "Invalid amount (must be greater than 0)");
                request.setAttribute("accountId", accountId);
                request.getRequestDispatcher("/customer/createFD.jsp").forward(request, response);
                return;
            }

            if(amount.compareTo(new BigDecimal(1000)) < 0){
                request.setAttribute("error", "Minimum deposit amount is ₹1,000");
                request.setAttribute("accountId", accountId);
                request.getRequestDispatcher("/customer/createFD.jsp").forward(request, response);
                return;
            }

        } catch (Exception e) {
            request.setAttribute("error", "Invalid amount");
            request.setAttribute("accountId", accountId);
            request.getRequestDispatcher("/customer/createFD.jsp").forward(request, response);
            return;
        }

        try {
            maturity = Date.valueOf(maturityStr);

            LocalDate today = LocalDate.now();
            LocalDate maturityDate = maturity.toLocalDate();

            if(!maturityDate.isAfter(today)){
                request.setAttribute("error", "Maturity date must be after today");
                request.setAttribute("accountId", accountId);
                request.getRequestDispatcher("/customer/createFD.jsp").forward(request, response);
                return;
            }

        } catch (Exception e) {
            request.setAttribute("error", "Invalid maturity date");
            request.setAttribute("accountId", accountId);
            request.getRequestDispatcher("/customer/createFD.jsp").forward(request, response);
            return;
        }

        AccountDAO accountDAO = new AccountDAO();

        if (accountDAO.isClosed(accountId)) {
            request.setAttribute("error", "Account is Closed");
            request.setAttribute("accountId", accountId);
            request.getRequestDispatcher("/customer/createFD.jsp").forward(request, response);
            return;
        }

        if (accountDAO.isFrozen(accountId)) {
            request.setAttribute("error", "Account is Frozen. Cannot create FD");
            request.setAttribute("accountId", accountId);
            request.getRequestDispatcher("/customer/createFD.jsp").forward(request, response);
            return;
        }

        BigDecimal balance = accountDAO.getBalance(accountId);

        if(balance.compareTo(amount) < 0){
            request.setAttribute("error", "Insufficient balance to create FD");
            request.setAttribute("accountId", accountId);
            request.getRequestDispatcher("/customer/createFD.jsp").forward(request, response);
            return;
        }

        LocalDate startDate = LocalDate.now();
        LocalDate maturityDate = maturity.toLocalDate();

        long days = ChronoUnit.DAYS.between(startDate, maturityDate);
        long months = days / 30;

        double interestRate;

        if(months <= 6){
            interestRate = 5.0;
        } else if(months <= 12){
            interestRate = 6.0;
        } else if(months <= 24){
            interestRate = 7.0;
        } else if(months <= 36){
            interestRate = 7.5;
        } else {
            interestRate = 8.0;
        }

        FixedDepositDAO dao = new FixedDepositDAO();
        boolean success = dao.createFD(customerId, accountId, amount, interestRate, maturity);

        if(success){
            response.sendRedirect("viewFDs");
        } else {
            request.setAttribute("error", "Error creating FD. Check account status, balance and deposit details.");
            request.setAttribute("accountId", accountId);
            request.getRequestDispatcher("/customer/createFD.jsp").forward(request, response);
        }
    }
}