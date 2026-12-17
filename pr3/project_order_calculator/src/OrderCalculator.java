import java.util.Locale;
import java.util.Scanner;

/** Расчёт предварительной стоимости заказа. */
public final class OrderCalculator {
    static final int MIN_QUANTITY = 1;
    static final int MAX_QUANTITY = 10_000;
    static final double MIN_PRICE = 0.01;
    static final double MAX_PRICE = 5_000_000.00;
    static final double MAX_DISCOUNT_PERCENT = 30.0;
    static final double VAT_RATE = 0.20;
    static final double FREE_PROCESSING_THRESHOLD = 35_000.00;
    static final double PROCESSING_FEE = 500.00;

    private OrderCalculator() { }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Количество: ");
            int quantity = scanner.nextInt();
            System.out.print("Цена за единицу, руб.: ");
            double price = scanner.nextDouble();
            System.out.print("Скидка, %: ");
            double discountPercent = scanner.nextDouble();

            String error = validationError(quantity, price, discountPercent);
            if (error != null) {
                System.out.println("Ошибка ввода: " + error);
                return;
            }

            double base = calculateBase(quantity, price);
            double discount = calculateDiscount(base, discountPercent);
            double afterDiscount = base - discount;
            double vat = calculateVat(afterDiscount, VAT_RATE);
            double processingFee = calculateProcessingFee(afterDiscount);
            double total = afterDiscount + vat + processingFee;

            System.out.printf(Locale.US, "Базовая сумма: %.2f руб.%n", base);
            System.out.printf(Locale.US, "Скидка: %.2f руб.%n", discount);
            System.out.printf(Locale.US, "НДС: %.2f руб.%n", vat);
            System.out.printf(Locale.US, "Обработка: %.2f руб.%n", processingFee);
            System.out.printf(Locale.US, "Итого: %.2f руб.%n", total);
        } catch (java.util.NoSuchElementException ex) {
            System.out.println("Ошибка ввода: ожидались количество, цена и скидка в числовом формате.");
        }
    }

    static String validationError(int quantity, double price, double discountPercent) {
        if (quantity < MIN_QUANTITY || quantity > MAX_QUANTITY) {
            return "количество должно быть от 1 до 10000.";
        }
        if (!Double.isFinite(price) || price < MIN_PRICE || price > MAX_PRICE) {
            return "цена должна быть больше 0 и не превышать 5000000 руб.";
        }
        if (!Double.isFinite(discountPercent)
                || discountPercent < 0 || discountPercent > MAX_DISCOUNT_PERCENT) {
            return "скидка должна быть от 0 до 30 процентов.";
        }
        return null;
    }

    static double calculateBase(int quantity, double price) {
        return quantity * price;
    }

    static double calculateDiscount(double base, double discountPercent) {
        return base * discountPercent / 100.0;
    }

    static double calculateVat(double afterDiscount, double vatRate) {
        return afterDiscount * vatRate;
    }

    static double calculateProcessingFee(double afterDiscount) {
        return afterDiscount >= FREE_PROCESSING_THRESHOLD ? 0.0 : PROCESSING_FEE;
    }
}
