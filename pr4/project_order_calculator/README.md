# Order Calculator

Компиляция и запуск:

```sh
javac -d out src/OrderCalculator.java src/SelfCheck.java
java -cp out SelfCheck
java -cp out OrderCalculator
```

Для денежных сумм в учебной работе используется `double`, как требует задание. В реальной финансовой системе для точного десятичного представления следовало бы использовать `BigDecimal`.
