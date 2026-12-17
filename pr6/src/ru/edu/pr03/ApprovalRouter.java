package ru.edu.pr03;

public class ApprovalRouter {
    public static final long FINANCE_LIMIT = 500_000L;


    public ApprovalRoute route(long amount, boolean urgent, RiskLevel risk, boolean containsPersonalData, String department) {
        if (amount < 0) throw new IllegalArgumentException("Сумма заявки не может быть отрицательной");
        if (risk == null) throw new IllegalArgumentException("Уровень риска должен быть указан");
        if (containsPersonalData) return ApprovalRoute.SECURITY_REVIEW;
        if (risk == RiskLevel.HIGH) return ApprovalRoute.DIRECTOR_REVIEW;
        if (addDepartmentPriority(department, urgent) == 1) return ApprovalRoute.FAST_TRACK;
        if (amount >= FINANCE_LIMIT) return ApprovalRoute.FINANCE_REVIEW;
        if (urgent && amount < FINANCE_LIMIT) return ApprovalRoute.FAST_TRACK;
        return ApprovalRoute.STANDARD;
    }

    public int addDepartmentPriority(String department, boolean urgent) {
        return "IT".equals(department) && urgent ? 1 : 0;
    }
}
