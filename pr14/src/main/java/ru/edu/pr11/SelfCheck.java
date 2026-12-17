package ru.edu.pr11;
import java.nio.file.*;
import java.util.*;

public class SelfCheck {
    private static int passed;
    public static void main(String[] args) throws Exception {
        verify(new EmployeePerformance(100000, 0, 4, 2), 5000.0);
        verify(new EmployeePerformance(100000, 74.99, 4, 2), 5000.0);
        verify(new EmployeePerformance(100000, 75, 4, 2), 15000.0);
        verify(new EmployeePerformance(100000, 75.01, 4, 2), 15000.0);
        verify(new EmployeePerformance(100000, 79.99, 4, 2), 15000.0);
        verify(new EmployeePerformance(100000, 80, 4, 2), 15000.0);
        verify(new EmployeePerformance(100000, 100, 4, 2), 15000.0);
        verify(new EmployeePerformance(100000, -1, 4, 2), null);
        verify(new EmployeePerformance(100000, 101, 4, 2), null);
        verify(new EmployeePerformance(100000, 80, 0, 2), null);
        verify(new EmployeePerformance(100000, 80, 6, 2), null);
        verify(new EmployeePerformance(100000, 80, 1, 0), 15000.0);
        verify(new EmployeePerformance(100000, 80, 5, 2), 20000.0);
        verify(new EmployeePerformance(100000, 80, 4, 5), 15000.0);
        verify(new EmployeePerformance(100000, 80, 4, 6), 17000.0);
        verify(new EmployeePerformance(100000, 80, 5, 6), 22000.0);
        verify(new EmployeePerformance(100000, 80, 4, -1), null);
        verify(new EmployeePerformance(100000, 80, 4, 0), 15000.0);
        verify(new EmployeePerformance(100000, 80, 4, 2), 15000.0);
        verify(new EmployeePerformance(0, 75, 4, 2), 0.0);
        verify(new EmployeePerformance(0, 100, 5, 6), 0.0);
        verify(new EmployeePerformance(-1, 75, 4, 2), null);
        System.out.println("Unit PASS: " + passed);
        Path path = Path.of("data/sample.csv");
        if (args.length > 0 && args[0].equals("--interactive")) {
            try (Scanner scanner = new Scanner(System.in)) {
                System.out.print("CSV path: ");
                path = Path.of(scanner.nextLine());
            }
        }
        List<String> rows = Files.readAllLines(path);
        for (int i = 1; i < rows.size(); i++) {
            String[] r = rows.get(i).split(";", -1);
            if (r.length != 5) throw new IllegalArgumentException("CSV line " + (i + 1));
            verify(new EmployeePerformance(Double.parseDouble(r[0]), Double.parseDouble(r[1]),
                    Integer.parseInt(r[2]), Integer.parseInt(r[3])),
                    r[4].equals("ERROR") ? null : Double.valueOf(r[4]));
        }
        System.out.println("Total PASS: " + passed);
    }
    private static void verify(EmployeePerformance p, Double expected) {
        try {
            double actual = new BonusCalculator().calculate(p);
            if (expected == null || Math.abs(actual - expected) > 0.01) throw new AssertionError(p + ": " + actual);
            System.out.println("PASS " + ++passed + " " + p + " -> " + actual);
        } catch (IllegalArgumentException ex) {
            if (expected != null) throw ex;
            System.out.println("PASS " + ++passed + " " + p + " -> " + ex.getMessage());
        }
    }
}
