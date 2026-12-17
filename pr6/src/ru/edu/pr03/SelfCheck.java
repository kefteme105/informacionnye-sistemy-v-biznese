package ru.edu.pr03;
import java.nio.file.*;
import java.util.*;

public class SelfCheck {
    private static int passed, failed;
    private static final ApprovalRouter router=new ApprovalRouter();
    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + name);
        if(ok) passed++; else failed++;
    }
    private static boolean bool(String s) {
        if(!s.equals("true")&&!s.equals("false")) throw new IllegalArgumentException("boolean");
        return Boolean.parseBoolean(s);
    }
    private static String result(String[] a) {
        try {
            if(a.length<4) throw new IllegalArgumentException("format");
            return router.route(Long.parseLong(a[0]),bool(a[1]),a[2].equals("null")?null:RiskLevel.valueOf(a[2]),bool(a[3]),a.length>5?a[4]:null).name();
        } catch(IllegalArgumentException ex) { return "ERROR"; }
    }
    private static void verify(String name,String line) {
        String[] a=line.split(";",-1);
        check(name,result(a).equals(a[a.length-1]));
    }
    public static void main(String[] args) throws Exception {
        if(args.length>0 && args[0].equals("--interactive")) {
            try(Scanner sc=new Scanner(System.in)) {
                while(sc.hasNextLine()) {
                    String line=sc.nextLine();
                    if(line.isEmpty()||line.equalsIgnoreCase("exit")) break;
                    System.out.println(result(line.split(";",-1)));
                }
            }
            return;
        }
        verify("personal highest priority", "10000;true;LOW;true;HR;SECURITY_REVIEW");
        verify("high risk", "10000;true;HIGH;false;HR;DIRECTOR_REVIEW");
        verify("finance", "600000;false;LOW;false;HR;FINANCE_REVIEW");
        verify("IT urgent over limit", "600000;true;LOW;false;IT;FAST_TRACK");
        verify("IT not urgent", "600000;false;LOW;false;IT;FINANCE_REVIEW");
        verify("ordinary urgent", "10000;true;LOW;false;HR;FAST_TRACK");
        verify("ordinary standard", "10000;false;LOW;false;HR;STANDARD");
        verify("negative amount", "-1;true;LOW;false;IT;ERROR");
        verify("null risk", "10000;true;null;false;IT;ERROR");
        check("priority IT urgent",router.addDepartmentPriority("IT",true)==1);
        check("priority null",router.addDepartmentPriority(null,true)==0);
        check("priority ordinary",router.addDepartmentPriority("HR",true)==0);
        System.out.println("Unit PASS: " + passed);
        int row=0;
        for(String line:Files.readAllLines(Path.of("data/sample.csv")).subList(1,Files.readAllLines(Path.of("data/sample.csv")).size()))
            verify("data/"+(++row),line);
        System.out.printf("PASS=%d FAIL=%d%n",passed,failed);
        if(failed>0) System.exit(1);
    }
}
