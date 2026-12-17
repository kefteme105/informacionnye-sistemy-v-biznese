# Практическая работа №14

## Вариант 27

### Часть А
Вариант 27А. Порог KPI изменён с 80% на 75%. При KPI ≥ 75 применяется ставка 0,15, ниже — 0,05. Надбавка за рейтинг 5 равна 0,05, за стаж более 5 лет — 0,02.

### Часть Б
Вариант 27Б. Метод addZeroSalaryTest() проверяет нулевую зарплату через assertEquals. Даже при максимальном рейтинге, повышенном KPI и надбавке за стаж итоговая премия должна равняться нулю.

## Решение 1
Разделить предметную логику, координацию и тестирование по отдельным классам. Альтернатива — сосредоточить всё в main, что усложняет тестирование и изменение требований.

## Решение 2
Проверять граничные значения независимо. Альтернатива — один типовой пример без проверки границ. Независимые проверки обнаруживают ошибки условий.

## Фрагмент кода для анализа
Условие kpiPercent > 80 в базовом алгоритме исключало ровно 80,00 из повышенного диапазона, хотя граница должна включаться. В исправленном варианте сравнение выполнено через >= и константу KPI_THRESHOLD, равную 75. Проверки 74,99, 75,00 и 75,01 подтверждают правильное поведение непосредственно около порога. Дополнительно отрицательная зарплата, KPI и стаж, а также рейтинг вне диапазона отклоняются исключением IllegalArgumentException.

## Ответы на контрольные вопросы
1. В методе BonusCalculator.calculate() сначала проверяется зарплата и остальные числовые показатели. Отрицательная зарплата не может использоваться как расчётная база, поэтому при таком значении программа выдаёт IllegalArgumentException. Тест negativeSalary() создаёт EmployeePerformance с зарплатой -1, KPI 80, рейтингом 4 и стажем 2 года, затем assertThrows проверяет ожидаемое исключение. Отдельная проверка нулевой зарплаты подтверждает, что ноль допустим.

2. Ключевое правило размещено в BonusCalculator.calculate(), поскольку именно этот класс отвечает за расчёт. Метод выбирает базовую ставку по KPI и прибавляет надбавки за рейтинг и стаж, после чего умножает итоговый коэффициент на зарплату. При зарплате 100000, KPI 80, рейтинге 5 и стаже 6 лет премия равна 22000. EmployeePerformance только передаёт значения, а тесты задают ожидаемое поведение.

3. Диаграмма показывает последовательность разработки через тесты: формулируется правило, выбирается крайнее значение, создаётся тест, исправляется условие и повторно запускается весь набор. Например, тест для KPI 75 должен получить премию 15000 при зарплате 100000 без дополнительных надбавок. Если сравнение было бы строгим, тест заметил бы ошибку. Повторный запуск проверяет совместимость исправления с остальными правилами.

4. При изменении порога KPI достаточно изменить KPI_THRESHOLD в BonusCalculator и обновить ожидаемые значения граничных тестов и CSV. Условия надбавок за рейтинг и стаж расположены отдельно, поэтому их логика не требует правок. При этом следует проверить значение непосредственно ниже порога, точно на пороге и выше него, а затем запустить весь набор Maven.

## Результаты
PASS 1 EmployeePerformance[salary=100000.0, kpiPercent=0.0, rating=4, years=2] -> 5000.0
PASS 2 EmployeePerformance[salary=100000.0, kpiPercent=74.99, rating=4, years=2] -> 5000.0
PASS 3 EmployeePerformance[salary=100000.0, kpiPercent=75.0, rating=4, years=2] -> 15000.0
PASS 4 EmployeePerformance[salary=100000.0, kpiPercent=75.01, rating=4, years=2] -> 15000.0
PASS 5 EmployeePerformance[salary=100000.0, kpiPercent=79.99, rating=4, years=2] -> 15000.0
PASS 6 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=4, years=2] -> 15000.0
PASS 7 EmployeePerformance[salary=100000.0, kpiPercent=100.0, rating=4, years=2] -> 15000.0
PASS 8 EmployeePerformance[salary=100000.0, kpiPercent=-1.0, rating=4, years=2] -> invalid KPI
PASS 9 EmployeePerformance[salary=100000.0, kpiPercent=101.0, rating=4, years=2] -> invalid KPI
PASS 10 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=0, years=2] -> invalid rating
PASS 11 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=6, years=2] -> invalid rating
PASS 12 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=1, years=0] -> 15000.0
PASS 13 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=5, years=2] -> 20000.0
PASS 14 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=4, years=5] -> 15000.0
PASS 15 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=4, years=6] -> 17000.0
PASS 16 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=5, years=6] -> 22000.0
PASS 17 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=4, years=-1] -> invalid years
PASS 18 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=4, years=0] -> 15000.0
PASS 19 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=4, years=2] -> 15000.0
PASS 20 EmployeePerformance[salary=0.0, kpiPercent=75.0, rating=4, years=2] -> 0.0
PASS 21 EmployeePerformance[salary=0.0, kpiPercent=100.0, rating=5, years=6] -> 0.0
PASS 22 EmployeePerformance[salary=-1.0, kpiPercent=75.0, rating=4, years=2] -> invalid salary
Unit PASS: 22
PASS 23 EmployeePerformance[salary=100000.0, kpiPercent=0.0, rating=4, years=2] -> 5000.0
PASS 24 EmployeePerformance[salary=100000.0, kpiPercent=74.99, rating=4, years=2] -> 5000.0
PASS 25 EmployeePerformance[salary=100000.0, kpiPercent=75.0, rating=4, years=2] -> 15000.0
PASS 26 EmployeePerformance[salary=100000.0, kpiPercent=75.01, rating=4, years=2] -> 15000.0
PASS 27 EmployeePerformance[salary=100000.0, kpiPercent=79.99, rating=4, years=2] -> 15000.0
PASS 28 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=4, years=2] -> 15000.0
PASS 29 EmployeePerformance[salary=100000.0, kpiPercent=100.0, rating=4, years=2] -> 15000.0
PASS 30 EmployeePerformance[salary=100000.0, kpiPercent=-1.0, rating=4, years=2] -> invalid KPI
PASS 31 EmployeePerformance[salary=100000.0, kpiPercent=101.0, rating=4, years=2] -> invalid KPI
PASS 32 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=0, years=2] -> invalid rating
PASS 33 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=6, years=2] -> invalid rating
PASS 34 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=1, years=0] -> 15000.0
PASS 35 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=5, years=2] -> 20000.0
PASS 36 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=4, years=5] -> 15000.0
PASS 37 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=4, years=6] -> 17000.0
PASS 38 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=5, years=6] -> 22000.0
PASS 39 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=4, years=-1] -> invalid years
PASS 40 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=4, years=0] -> 15000.0
PASS 41 EmployeePerformance[salary=100000.0, kpiPercent=80.0, rating=4, years=2] -> 15000.0
PASS 42 EmployeePerformance[salary=0.0, kpiPercent=75.0, rating=4, years=2] -> 0.0
PASS 43 EmployeePerformance[salary=0.0, kpiPercent=100.0, rating=5, years=6] -> 0.0
PASS 44 EmployeePerformance[salary=-1.0, kpiPercent=75.0, rating=4, years=2] -> invalid salary
Total PASS: 44
