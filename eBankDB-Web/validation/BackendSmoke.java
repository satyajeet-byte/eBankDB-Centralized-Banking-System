package com.ebankdb.servlet;

import com.ebankdb.dao.AccountDAO;
import com.ebankdb.dao.UserDAO;
import com.ebankdb.model.User;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.*;

/** No database required; checks validation and request gating using proxy requests. */
public class BackendSmoke {
    private static int count;
    private static void check(boolean condition,String label) { if(!condition) throw new AssertionError(label); count++; }
    private static Object defaultValue(Class<?> type) { if(type==boolean.class)return false; if(type==int.class)return 0; if(type==long.class)return 0L; return null; }
    private static <T>T proxy(Class<T> type,java.lang.reflect.InvocationHandler handler){return type.cast(Proxy.newProxyInstance(type.getClassLoader(),new Class<?>[]{type},handler));}
    private static String request(String role, boolean complete, String path,String method,String origin,String referer) throws Exception {
        User user=new User();user.setRole(role);user.setUserId(1);
        Map<String,Object> data=new HashMap<>();if(role!=null){data.put("user",user);if(complete)data.put(role.toLowerCase(Locale.ROOT),new Object());}
        HttpSession session=proxy(HttpSession.class,(p,m,a)->m.getName().equals("getAttribute")?data.get(a[0]):defaultValue(m.getReturnType()));
        HttpServletRequest req=proxy(HttpServletRequest.class,(p,m,a)->switch(m.getName()){
            case "getServletPath" -> path; case "getContextPath" -> "/ebankdb"; case "getMethod" -> method;
            case "getScheme" -> "http"; case "getServerName" -> "localhost"; case "getServerPort" -> 8080;
            case "getSession" -> role==null?null:session; case "getHeader" -> "Origin".equals(a[0])?origin:"Referer".equals(a[0])?referer:null;
            default -> defaultValue(m.getReturnType());});
        String[] outcome={"none"};
        HttpServletResponse res=proxy(HttpServletResponse.class,(p,m,a)->{
            if(m.getName().equals("sendError"))outcome[0]=String.valueOf(a[0]);
            if(m.getName().equals("sendRedirect"))outcome[0]="redirect:"+a[0];
            return defaultValue(m.getReturnType());});
        new AccessFilter().doFilter(req,res,(a,b)->outcome[0]="allowed");return outcome[0];
    }
    private static void invalidMoney(String s){try{WebSupport.money(s,false);throw new AssertionError("accepted "+s);}catch(IllegalArgumentException expected){count++;}}
    public static void main(String[] args)throws Exception{
        String origin="http://localhost:8080";
        check(request(null,false,"/viewAccounts","GET",null,null).equals("redirect:/ebankdb/login.jsp"),"unauthenticated");
        check(request("Customer",true,"/viewAllTransactions","GET",null,null).equals("403"),"customer staff data");
        check(request("Customer",true,"/manager/dashboard.jsp","GET",null,null).equals("403"),"direct JSP cross-role");
        check(request("Employee",true,"/managerAccountAction","GET",null,null).equals("403"),"employee cannot use manager action");
        check(request("Customer",false,"/viewAccounts","GET",null,null).equals("redirect:/ebankdb/customer/profile.jsp"),"onboarding");
        check(request("Customer",false,"/saveCustomerProfile","POST",origin,null).equals("allowed"),"profile setup");
        check(request("Customer",true,"/transfer","POST",origin,null).equals("allowed"),"same origin write");
        check(request("Customer",true,"/transfer","POST",null,origin+"/ebankdb/customer/transfer.jsp").equals("allowed"),"referer fallback");
        check(request("Customer",true,"/transfer","POST","https://evil.test",origin).equals("403"),"cross origin denied");
        check(request("Customer",true,"/transfer","POST",null,null).equals("403"),"missing origin denied");
        check(request("Customer",true,"/transfer","POST","http://localhost:9999",null).equals("403"),"different port denied");
        check(request("Manager",true,"/viewAuditLogs","GET",null,null).equals("allowed"),"manager logs");
        check(request("Employee",true,"/viewAllTransactions","GET",null,null).equals("allowed"),"employee transactions");
        check(request("Customer",true,"/unknown","GET",null,null).equals("403"),"unknown route denied");
        check(request(null,false,"/css/style.css","GET",null,null).equals("allowed"),"static asset");
        check(request(null,false,"/signup","POST",origin,null).equals("allowed"),"signup");
        check(request("Manager",true,"/managerAccountAction","DELETE",origin,null).equals("405"),"unsupported method");
        for(String value:new String[]{null,"","-1","0","0.001","1e99","10000000000","1.234","NaN"})invalidMoney(value);
        check(WebSupport.money("1000.01",false).equals(new BigDecimal("1000.01")),"valid money");
        check(WebSupport.money(".50",false).compareTo(new BigDecimal("0.50"))==0,"fractional rupee");
        check(AccountDAO.validMoney(BigDecimal.ZERO,true),"zero opening amount");
        check(!AccountDAO.validMoney(BigDecimal.ZERO,false),"zero transfer");
        check(!new UserDAO().register("demo","test1234","Manager"),"public role escalation");
        check(!new UserDAO().register("demo","short","Customer"),"password minimum");
        check(WebSupport.positiveId("123")==123,"valid ID");
        for(String id:new String[]{null,"0","-1","1.5","2147483648"}){try{WebSupport.positiveId(id);throw new AssertionError("accepted invalid ID");}catch(IllegalArgumentException expected){count++;}}
        check(WebSupport.name("Satyajeet Singh"),"name");check(!WebSupport.name("---"),"name requires letter");check(!WebSupport.email("invalid"),"email");
        System.out.println("PASS: "+count+" backend validation and access-filter checks");
    }
}
