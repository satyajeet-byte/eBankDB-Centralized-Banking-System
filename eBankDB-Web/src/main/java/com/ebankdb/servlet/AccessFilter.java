package com.ebankdb.servlet;

import com.ebankdb.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URI;
import java.util.Set;

/** Request-level role, onboarding and same-origin write protection. */
@WebFilter(urlPatterns = "/*", dispatcherTypes = {DispatcherType.REQUEST})
public final class AccessFilter implements Filter {
    private static final Set<String> CUSTOMER = Set.of("/viewAccounts", "/addBeneficiary", "/addFunds", "/breakFD", "/createAccount", "/createFD", "/viewTransactions", "/deleteBeneficiary", "/editCustomerProfile", "/viewFDs", "/saveCustomerProfile", "/transfer", "/updateCustomerProfile", "/viewBeneficiaries");
    private static final Set<String> EMPLOYEE = Set.of("/customersWithoutAccounts", "/editEmployeeProfile", "/employeeAccountAction", "/manageAccounts", "/employeeCreateAccount", "/employeeCustomerView", "/employeeProfile", "/saveEmployeeProfile", "/updateEmployeeProfile");
    private static final Set<String> MANAGER = Set.of("/viewAuditLogs", "/createManager", "/editManagerProfile", "/managerAccountAction", "/managerAccounts", "/managerCustomerView", "/managerEmployeeView", "/managerRegisterPage", "/updateManagerProfile");
    private static final Set<String> STAFF = Set.of("/viewAllTransactions", "/transactionSummary");
    private static final Set<String> PUBLIC = Set.of("/login", "/signup", "/login.jsp", "/signup.jsp");
    @Override public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        String path = request.getServletPath();
        if (path == null || path.isEmpty() || "/".equals(path)) { WebSupport.redirect(request,response,"login.jsp"); return; }
        String method = request.getMethod();
        if (!("GET".equals(method) || "HEAD".equals(method) || "POST".equals(method))) { response.sendError(405); return; }
        if ("POST".equals(method) && !sameOrigin(request)) { response.sendError(403, "Cross-origin or unverifiable form submission"); return; }
        if ((path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/")) && !"POST".equals(method)) { chain.doFilter(req,res); return; }
        response.setHeader("Cache-Control", "no-store");
        if (PUBLIC.contains(path)) { chain.doFilter(req,res); return; }
        User user = WebSupport.user(request);
        if (user == null) { WebSupport.redirect(request,response,"login.jsp"); return; }
        String role = user.getRole();
        if (role == null || (!permitted(path,role) && !"/logout".equals(path))) { response.sendError(403); return; }
        HttpSession session = request.getSession(false);
        if (!"/logout".equals(path)) {
            String profile = switch (role) { case "Customer" -> "customer"; case "Employee" -> "employee"; case "Manager" -> "manager"; default -> ""; };
            Set<String> onboarding = switch (role) {
                case "Customer" -> Set.of("/customer/profile.jsp", "/saveCustomerProfile");
                case "Employee" -> Set.of("/employeeProfile", "/employee/profile.jsp", "/saveEmployeeProfile");
                case "Manager" -> Set.of("/managerRegisterPage", "/manager/register.jsp", "/createManager");
                default -> Set.of();
            };
            if (session == null || session.getAttribute(profile) == null) {
                if (!onboarding.contains(path)) { WebSupport.redirect(request,response,switch(role) {case "Customer" -> "customer/profile.jsp";case "Employee" -> "employeeProfile";default -> "managerRegisterPage";}); return; }
            }
        }
        try { chain.doFilter(req,res); }
        catch (IllegalArgumentException ex) { if (!response.isCommitted()) response.sendError(400,"Invalid request parameter"); else throw ex; }
    }
    private static boolean sameOrigin(HttpServletRequest r) {
        String value = r.getHeader("Origin");
        if (value == null || value.isBlank()) value = r.getHeader("Referer");
        if (value == null || value.isBlank()) return false;
        try {
            URI actual = URI.create(value);
            String scheme = actual.getScheme();
            int port = actual.getPort() >= 0 ? actual.getPort() : "https".equalsIgnoreCase(scheme) ? 443 : 80;
            return actual.getUserInfo() == null && r.getScheme().equalsIgnoreCase(scheme) && r.getServerName().equalsIgnoreCase(actual.getHost()) && r.getServerPort() == port;
        } catch (IllegalArgumentException ex) { return false; }
    }
    private static boolean permitted(String path, String role) {
        return switch (role) {
            case "Customer" -> CUSTOMER.contains(path) || path.startsWith("/customer/");
            case "Employee" -> EMPLOYEE.contains(path) || STAFF.contains(path) || path.startsWith("/employee/");
            case "Manager" -> MANAGER.contains(path) || STAFF.contains(path) || path.startsWith("/manager/");
            default -> false;
        };
    }
}
