package com.ebankdb.dao;
import java.nio.file.*;
import java.util.regex.*;
public class PasswordSmoke {
    public static void main(String[] args)throws Exception{
        String first=PasswordHash.hash("demo-test-123"),second=PasswordHash.hash("demo-test-123");
        if(first.equals(second)||!PasswordHash.verify("demo-test-123",first)||PasswordHash.verify("wrong",first)||PasswordHash.verify("pass111","pass111"))throw new AssertionError("hash behavior");
        Matcher rows=Pattern.compile("SET password='([^']+)' WHERE username='[^']+' AND BINARY password='([^']+)'").matcher(Files.readString(Path.of(args[0])));
        int count=0;while(rows.find()){if(!PasswordHash.verify(rows.group(2),rows.group(1)))throw new AssertionError("seed hash mismatch");count++;}
        if(count!=6)throw new AssertionError("expected 6 demo users");
        System.out.println("PASS: randomized password hashing, invalid password rejection and all six demo credentials");
    }
}
