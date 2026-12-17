public final class SelfCheck {
    private SelfCheck() { }

    public static void main(String[] args) {
        check(OrderCalculator.validationError(1, 1.0, 0.0) == null, "нижние границы");
        check(OrderCalculator.validationError(10_000, 5_000_000.0, 30.0) == null, "верхние границы");
        check(OrderCalculator.validationError(0, 100.0, 0.0) != null, "нулевое количество");
        check(OrderCalculator.validationError(5, -1.0, 0.0) != null, "отрицательная цена");
        check(OrderCalculator.validationError(5, 100.0, 30.01) != null, "слишком большая скидка");
        check(close(OrderCalculator.calculateProcessingFee(35_000.0), 0.0), "порог бесплатной обработки");
        check(close(OrderCalculator.calculateProcessingFee(34_999.99), 500.0), "обработка ниже порога");
        check(close(OrderCalculator.calculateVat(900.0, 0.20), 180.0), "НДС после скидки");
        System.out.println("SelfCheck: все проверки пройдены.");
    }

    private static boolean close(double actual, double expected) {
        return Math.abs(actual - expected) < 0.000001;
    }

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError("Не пройдена проверка: " + name);
    }
}
