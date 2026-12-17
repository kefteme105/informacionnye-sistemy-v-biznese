package ru.edu.pr03;

public class Main {
    public static void main(String[] args) {
        ApprovalRouter router = new ApprovalRouter();
        ApprovalRoute route = router.route(35_000, true, RiskLevel.LOW, false, "HR");
        System.out.println("Маршрут согласования: " + route);
    }
}
