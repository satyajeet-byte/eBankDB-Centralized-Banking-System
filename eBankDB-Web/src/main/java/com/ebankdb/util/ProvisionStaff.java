package com.ebankdb.util;

import com.ebankdb.dao.UserDAO;
import java.io.Console;
import java.util.Arrays;

/** Run locally by a trusted database administrator; never accepts a password as a command argument. */
public final class ProvisionStaff {
    private ProvisionStaff() {}
    public static void main(String[] args) {
        if(args.length!=2 || !("Employee".equals(args[1]) || "Manager".equals(args[1]))) {
            System.err.println("Usage: ProvisionStaff <username> <Employee|Manager>"); System.exit(2); return;
        }
        Console console=System.console();
        if(console==null){System.err.println("Use a terminal with an interactive console.");System.exit(2);return;}
        char[] password=console.readPassword("New staff password (8-128 characters): ");
        if(password==null){System.exit(2);return;}
        boolean ok;
        try{ok=new UserDAO().provisionStaff(args[0].trim(),new String(password),args[1]);}
        finally{Arrays.fill(password,'\0');}
        if(!ok){System.err.println("Staff provisioning failed. Check username, password and DB settings.");System.exit(1);}
        else System.out.println("Staff login created. Complete the authorized profile on first login.");
    }
}
