package com.ebankdb.servlet;

import com.ebankdb.dao.*;
import com.ebankdb.model.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

final class WebSupport {
    private WebSupport() {}
    static User user(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("user") instanceof User u ? u : null;
    }
    static int customerId(HttpServletRequest request) {
        User user = user(request);
        return user == null ? -1 : new CustomerDAO().getCustomerIdByUserId(user.getUserId());
    }
    static int positiveId(String input) {
        if (input == null || !input.matches("[0-9]{1,10}")) throw new IllegalArgumentException("Invalid ID");
        int value = Integer.parseInt(input);
        if (value <= 0) throw new IllegalArgumentException("Invalid ID");
        return value;
    }
    static int id(HttpServletRequest request, String name) { return positiveId(request.getParameter(name)); }
    static boolean owns(HttpServletRequest request, HttpServletResponse response, int accountId) throws IOException {
        if (new AccountDAO().ownsAccount(customerId(request), accountId)) return true;
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Account is not available to this customer");
        return false;
    }
    static BigDecimal money(String value, boolean zero) {
        if (value == null || !value.matches("(?:[0-9]{1,10}(\\.[0-9]{1,2})?|\\.[0-9]{1,2})")) throw new IllegalArgumentException("Invalid amount");
        BigDecimal result = new BigDecimal(value);
        if (!AccountDAO.validMoney(result, zero)) throw new IllegalArgumentException("Invalid amount");
        return result;
    }
    static boolean name(String value) { return value != null && !value.isBlank() && value.length() <= 100 && value.matches("[\\p{L} .'-]+") && value.codePoints().anyMatch(Character::isLetter); }
    static boolean email(String value) { return value != null && value.length() <= 100 && value.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"); }
    static boolean address(String value) { return value != null && !value.isBlank() && value.length() <= 200; }
    static boolean designation(String value) { return value != null && !value.isBlank() && value.length() <= 50; }
    static List<Map<String,Object>> branches() {
        List<Map<String,Object>> result = new ArrayList<>();
        for (Branch b : new BranchDAO().getAllBranches()) {
            Map<String,Object> row = new HashMap<>(); row.put("branch_id", b.getBranchId()); row.put("branch_name", b.getBranchName()); result.add(row);
        }
        return result;
    }
    static void redirect(HttpServletRequest request, HttpServletResponse response, String path) throws IOException {
        response.sendRedirect(request.getContextPath() + "/" + path);
    }
    // Existing GET links lead to a safe confirmation page; only POST changes state.
    static void confirm(HttpServletRequest request, HttpServletResponse response, String action, String title, Map<String,String> fields, String back) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        var out = response.getWriter();
        out.print("<!doctype html><html lang='en'><meta charset='utf-8'><title>Confirm action</title><body><h1>" + escape(title) + "</h1><form method='post' action='" + escape(request.getContextPath()+"/"+action) + "'>");
        for (var field : fields.entrySet()) out.print("<input type='hidden' name='"+escape(field.getKey())+"' value='"+escape(field.getValue())+"'>");
        out.print("<button type='submit'>Confirm</button></form><p><a href='"+escape(request.getContextPath()+"/"+back)+"'>Cancel</a></p></body></html>");
    }
    private static String escape(String value) { return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;"); }
}
