# Вариант 5

## Часть А
Вариант 5А: average() возвращает взвешенную сумму, делённую на сумму весов 5. Веса понедельника–пятницы: 1, 1, 1,2, 1, 0,8. Округление выполняется до двух знаков.

## Часть Б
Вариант 5Б: addWeightedScore(int[] hours) возвращает сумму произведений часов на веса. Метод проверяет массив через requireHours. Для 0;0;10;0;0 результат 12, среднее 2,4. Для 0;0;0;0;10 результат 8, среднее 1,6.

## Решение 1
Валидация входных данных выполняется до расчётов. Альтернатива — продолжать с неверными данными, что даёт неоднозначный результат.

## Решение 2
Правило варианта сосредоточено в одном методе. Альтернатива — повторять условия и формулы в разных участках, что усложняет изменение правила.

## Анализ
Ошибка в проверке формата возникает, если split выполняется без -1 или используется trim. Пустой последний элемент пропадает, а пробелы становятся допустимыми. Здесь используется split(";", -1) и проверка регулярным выражением 0|[1-9][0-9]* перед parseInt.

## Контрольные вопросы
Проверка parseHours защищает от неверного формата. Сначала проверяется ровно пять элементов. Затем каждый элемент проверяется на целочисленный формат и диапазон. При первой ошибке выбрасывается исключение с номером позиции.

Метод addWeightedScore содержит правило варианта. Он использует один массив весов, поэтому average вызывает его и делит сумму на 5. Это исключает дублирование формулы.

Activity-диаграмма показывает проверку количества элементов, затем их формата и диапазона. Только при корректном вводе вычисляются показатели.

Для изменения норматива недельной переработки требуется изменить WEEKLY_NORM в TimesheetAnalyzer и ожидаемые результаты проверок. Остальные методы не зависят от недельной нормы.

## Проверки
PASS parse ok
PASS parse error 1
PASS parse error 2
PASS parse error 3
PASS parse error 4
PASS parse error 5
PASS parse error 6
PASS total typical
PASS total min
PASS total max
PASS average typical
PASS average equal
PASS average fractional
PASS no overtime
PASS two days
PASS daily boundary
PASS week 40
PASS week 50
PASS week below
PASS variant A Wednesday
PASS variant A Friday
PASS variant B Wednesday
PASS variant B Friday
PASS null array
PASS short array
PASS spaces
PASS negative
Unit PASS: 27
PASS data/1
PASS data/2
PASS data/3
PASS data/4
PASS data/5
PASS data/6
PASS data/7
PASS data/8
PASS data/9
PASS data/10
PASS data/11
PASS data/12
PASS data/13
PASS data/14
PASS data/15
PASS data/16
PASS data/17
PASS=44 FAIL=0
