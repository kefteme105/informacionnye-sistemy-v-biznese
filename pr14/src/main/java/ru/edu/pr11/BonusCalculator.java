package ru.edu.pr11;

public class BonusCalculator {
    private static final double KPI_THRESHOLD = 75.0;

    public double calculate(EmployeePerformance p) {
        if (p == null) throw new IllegalArgumentException("performance is required");
        if (!Double.isFinite(p.salary()) || p.salary() < 0) throw new IllegalArgumentException("invalid salary");
        if (!Double.isFinite(p.kpiPercent()) || p.kpiPercent() < 0 || p.kpiPercent() > 100)
            throw new IllegalArgumentException("invalid KPI");
        if (p.rating() < 1 || p.rating() > 5) throw new IllegalArgumentException("invalid rating");
        if (p.years() < 0) throw new IllegalArgumentException("invalid years");
        double rate = p.kpiPercent() >= KPI_THRESHOLD ? 0.15 : 0.05;
        if (p.rating() == 5) rate += 0.05;
        if (p.years() > 5) rate += 0.02;
        return p.salary() * rate;
    }
}
