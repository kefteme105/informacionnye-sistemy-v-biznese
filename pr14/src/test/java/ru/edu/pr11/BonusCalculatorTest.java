package ru.edu.pr11;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class BonusCalculatorTest {
    @ParameterizedTest
    @CsvSource({"74.99, 5000", "75.00, 15000", "75.01, 15000"})
    void kpiBoundary(double kpi, double expected) {
        assertEquals(expected, new BonusCalculator().calculate(new EmployeePerformance(100000, kpi, 4, 2)), 0.01);
    }
    @Test void zeroKpi() {
        BonusCalculator calculator = new BonusCalculator();
        assertEquals(5000, calculator.calculate(new EmployeePerformance(100000, 0, 4, 2)), 0.01);
    }
    @Test void aboveNewThreshold() {
        BonusCalculator calculator = new BonusCalculator();
        assertEquals(15000, calculator.calculate(new EmployeePerformance(100000, 79.99, 4, 2)), 0.01);
    }
    @Test void oldThreshold() {
        BonusCalculator calculator = new BonusCalculator();
        assertEquals(15000, calculator.calculate(new EmployeePerformance(100000, 80, 4, 2)), 0.01);
    }
    @Test void maximumKpi() {
        BonusCalculator calculator = new BonusCalculator();
        assertEquals(15000, calculator.calculate(new EmployeePerformance(100000, 100, 4, 2)), 0.01);
    }
    @Test void negativeKpi() {
        BonusCalculator calculator = new BonusCalculator();
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(new EmployeePerformance(100000, -1, 4, 2)));
    }
    @Test void excessKpi() {
        BonusCalculator calculator = new BonusCalculator();
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(new EmployeePerformance(100000, 101, 4, 2)));
    }
    @Test void ratingTooLow() {
        BonusCalculator calculator = new BonusCalculator();
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(new EmployeePerformance(100000, 80, 0, 2)));
    }
    @Test void ratingTooHigh() {
        BonusCalculator calculator = new BonusCalculator();
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(new EmployeePerformance(100000, 80, 6, 2)));
    }
    @Test void minimumRating() {
        BonusCalculator calculator = new BonusCalculator();
        assertEquals(15000, calculator.calculate(new EmployeePerformance(100000, 80, 1, 0)), 0.01);
    }
    @Test void ratingBonus() {
        BonusCalculator calculator = new BonusCalculator();
        assertEquals(20000, calculator.calculate(new EmployeePerformance(100000, 80, 5, 2)), 0.01);
    }
    @Test void fiveYears() {
        BonusCalculator calculator = new BonusCalculator();
        assertEquals(15000, calculator.calculate(new EmployeePerformance(100000, 80, 4, 5)), 0.01);
    }
    @Test void sixYears() {
        BonusCalculator calculator = new BonusCalculator();
        assertEquals(17000, calculator.calculate(new EmployeePerformance(100000, 80, 4, 6)), 0.01);
    }
    @Test void combinedBonuses() {
        BonusCalculator calculator = new BonusCalculator();
        assertEquals(22000, calculator.calculate(new EmployeePerformance(100000, 80, 5, 6)), 0.01);
    }
    @Test void negativeYears() {
        BonusCalculator calculator = new BonusCalculator();
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(new EmployeePerformance(100000, 80, 4, -1)));
    }
    @Test void zeroYears() {
        BonusCalculator calculator = new BonusCalculator();
        assertEquals(15000, calculator.calculate(new EmployeePerformance(100000, 80, 4, 0)), 0.01);
    }
    @Test void typicalCalculation() {
        BonusCalculator calculator = new BonusCalculator();
        assertEquals(15000, calculator.calculate(new EmployeePerformance(100000, 80, 4, 2)), 0.01);
    }
    @Test void addZeroSalaryTest() {
        BonusCalculator calculator = new BonusCalculator();
        assertEquals(0, calculator.calculate(new EmployeePerformance(0, 75, 4, 2)), 0.01);
    }
    @Test void zeroSalaryWithBonuses() {
        BonusCalculator calculator = new BonusCalculator();
        assertEquals(0, calculator.calculate(new EmployeePerformance(0, 100, 5, 6)), 0.01);
    }
    @Test void negativeSalary() {
        BonusCalculator calculator = new BonusCalculator();
        EmployeePerformance performance = new EmployeePerformance(-1, 80, 4, 2);
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(performance));
    }
}
