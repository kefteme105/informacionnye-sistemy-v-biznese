package ru.edu.pr02;
import java.nio.file.*;
import java.util.*;
import static ru.edu.pr02.TimesheetAnalyzer.*;

public class SelfCheck {
    private static int passed, failed;
    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + name);
        if (ok) passed++; else failed++;
    }
    private static boolean close(double a, double b) { return Math.abs(a-b) < 0.00001; }
    private static boolean error(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException ex) { return true; }
    }
    private static String calculate(String input) {
        int[] h = parseHours(input);
        return String.format(Locale.US, "%d;%.2f;%d;%d;%d",total(h),average(h),overtimeDays(h),weeklyOvertime(h),addDayOffCount(h));
    }
    public static void main(String[] args) throws Exception {
        if(args.length>0 && args[0].equals("--interactive")) {
            try(Scanner scanner=new Scanner(System.in)) {
                while(scanner.hasNextLine()) {
                    String line=scanner.nextLine();
                    if(line.equalsIgnoreCase("exit")||line.isEmpty()) break;
                    try { System.out.println(calculate(line)); }
                    catch(IllegalArgumentException ex) { System.out.println(ex.getMessage()); }
                }
            }
            return;
        }
        check("parse ok", java.util.Arrays.equals(parseHours("8;9;10;8;8"),new int[]{8,9,10,8,8}));
        check("parse error 1", error(() -> parseHours("")));
        check("parse error 2", error(() -> parseHours("8;8;17;8;8")));
        check("parse error 3", error(() -> parseHours("8;abc;8;8;8")));
        check("parse error 4", error(() -> parseHours("8;8;8;8")));
        check("parse error 5", error(() -> parseHours("8;8;8;8;8;")));
        check("parse error 6", error(() -> parseHours("08;8;8;8;8")));
        check("total typical", total(parseHours("8;9;10;8;8"))==43);
        check("total min", total(parseHours("0;0;0;0;0"))==0);
        check("total max", total(parseHours("16;16;16;16;16"))==80);
        check("average typical", close(average(parseHours("8;9;10;8;8")),8.6));
        check("average equal", close(average(parseHours("8;8;8;8;8")),8));
        check("average fractional", close(average(parseHours("7;8;9;8;7")),7.8));
        check("no overtime", overtimeDays(parseHours("8;8;8;8;8"))==0);
        check("two days", overtimeDays(parseHours("9;8;7;10;8"))==2);
        check("daily boundary", overtimeDays(parseHours("8;9;8;8;8"))==1);
        check("week 40", weeklyOvertime(parseHours("8;8;8;8;8"))==0);
        check("week 50", weeklyOvertime(parseHours("10;10;10;10;10"))==10);
        check("week below", weeklyOvertime(parseHours("6;6;6;6;6"))==0);
        check("day off parsed", parseHours("8;-1;8;8;8")[1] == -1);
        check("day off count", addDayOffCount(parseHours("8;-1;-1;8;8")) == 2);
        check("day off not overtime", overtimeDays(parseHours("8;-1;9;8;8")) == 1);
        check("average excludes day off", close(average(parseHours("8;-1;8;8;8")), 8));
        check("all days off", close(average(parseHours("-1;-1;-1;-1;-1")), 0));
        check("null array", error(() -> total(null)));
        check("short array", error(() -> total(new int[4])));
        check("spaces", error(() -> parseHours("8; 8;8;8;8")));
        check("negative below day off", error(() -> parseHours("8;-2;8;8;8")));
        System.out.println("Unit PASS: " + passed);
        int row=0;
        for(String line:Files.readAllLines(Path.of("data/sample.csv"))) {
            String[] parts=line.split("\\|",-1);
            String actual;
            try { actual=calculate(parts[0]); } catch(IllegalArgumentException ex) { actual="ERROR"; }
            check("data/"+(++row),actual.equals(parts[1]));
        }
        System.out.printf("PASS=%d FAIL=%d%n",passed,failed);
        if(failed>0) System.exit(1);
    }
}
