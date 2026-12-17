package ru.edu.pr03;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public final class SelfCheck {
    private interface Action { void run(); }

    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && "--interactive".equals(args[0])) {
            runInteractive();
            return;
        }
        runUnitChecks();
        runDataDriven(Path.of("data", "sample.csv"));
        System.out.println("ИТОГО: PASS=" + passed + ", FAIL=" + failed);
        if (failed > 0) System.exit(1);
    }

    private static void runUnitChecks() {
        final Product monitor = new Product("M01", "Monitor", 32990);
        check("01 Product: корректные данные", monitor.getPrice() == 32990);
        expect("02 Product: null id", IllegalArgumentException.class, "id is null", new Action() {
            public void run() { new Product(null, "X", 101); }
        });
        expect("03 Product: blank name", IllegalArgumentException.class, "name is null", new Action() {
            public void run() { new Product("X", " ", 101); }
        });
        expect("04 Product: price=0", IllegalArgumentException.class, "price must", new Action() {
            public void run() { new Product("X", "X", 0); }
        });
        check("05 OrderItem: quantity=1", new OrderItem(monitor, 1).getQuantity() == 1);
        check("06 OrderItem: quantity=100", new OrderItem(monitor, 100).getQuantity() == 100);
        expect("07 OrderItem: quantity=0", IllegalArgumentException.class, "[1, 100]", new Action() {
            public void run() { new OrderItem(monitor, 0); }
        });
        final OrderItem increased = new OrderItem(monitor, 2);
        increased.increase(3);
        check("08 OrderItem.increase", increased.getQuantity() == 5);
        expect("09 OrderItem.increase: превышение", IllegalArgumentException.class, "[1, 100]", new Action() {
            public void run() { new OrderItem(monitor, 100).increase(1); }
        });
        check("10 OrderItem.getLineTotal", new OrderItem(monitor, 2).getLineTotal() == 65980);
        expect("11 Order: employee=null", NullPointerException.class, "employee", new Action() {
            public void run() { new Order(null); }
        });

        Order historyOrder = order();
        historyOrder.addProduct(monitor, 1);
        historyOrder.removeProduct("M01");
        historyOrder.addProduct(monitor, 1);
        historyOrder.confirm();
        check("27 history records mutations", historyOrder.getHistory().size() == 4);
        check("27 addHistorySize", historyOrder.addHistorySize(historyOrder) == 4);

        Order basic = order();
        basic.addProduct(monitor, 2);
        check("12 Order.addProduct", basic.getItems().size() == 1);
        basic.addProduct(new Product("M01", "Другое имя", 101), 1);
        check("13 Order: объединение по id", basic.getItems().size() == 1 && basic.getItems().get(0).getQuantity() == 3);
        basic.removeProduct("M01");
        check("14 Order.removeProduct", basic.getItems().isEmpty());

        Order totals = order();
        totals.addProduct(new Product("A", "A", 200), 2);
        totals.addProduct(new Product("B", "B", 150), 3);
        check("15 Order.total", totals.total() == 850);
        expect("16 Order.confirm: пустой", IllegalStateException.class, "empty", new Action() {
            public void run() { order().confirm(); }
        });
        totals.confirm();
        check("17 Order.confirm", totals.getStatus() == OrderStatus.CONFIRMED);
        final Order confirmed = totals;
        expect("18 add после confirm", IllegalStateException.class, "confirmed", new Action() {
            public void run() { confirmed.addProduct(monitor, 1); }
        });
        expect("19 remove после confirm", IllegalStateException.class, "confirmed", new Action() {
            public void run() { confirmed.removeProduct("A"); }
        });
        expect("20 повторный confirm", IllegalStateException.class, "confirmed", new Action() {
            public void run() { confirmed.confirm(); }
        });
        final List<OrderItem> copy = confirmed.getItems();
        expect("21 getItems неизменяем", UnsupportedOperationException.class, null, new Action() {
            public void run() { copy.clear(); }
        });
        OrderService service = new OrderService();
        check("22 OrderService.createOrder", service.createOrder(new Employee("E2", "Петров П.П.")) != null);

        check("23 вариант 27: 100 разрешено", new Product("P100", "Boundary", 100).getPrice() == 100);
        check("24 вариант 27: история увеличивается", basic.addHistorySize(basic) == 3);
    }

    private static Order order() {
        return new Order(new Employee("E1", "Иванов И.И."));
    }

    private static void runDataDriven(Path path) throws IOException {
        if (!Files.exists(path)) {
            fail("data-driven: файл не найден " + path);
            return;
        }
        Order order = order();
        int caseNumber = 0;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#") || line.startsWith("productId;")) continue;
                caseNumber++;
                String[] p = line.split(";", -1);
                if ("TOTAL".equals(p[0])) {
                    int positions = Integer.parseInt(p[1].substring("positions=".length()));
                    double sum = Double.parseDouble(p[2].substring("sum=".length()));
                    check("data/" + caseNumber + " TOTAL", order.getItems().size() == positions && Math.abs(order.total() - sum) < 0.001);
                    continue;
                }
                String expected = p[4];
                try {
                    Product product = new Product(p[0], p[1], Double.parseDouble(p[2]));
                    order.addProduct(product, Integer.parseInt(p[3]));
                    int quantity = findQuantity(order, p[0]);
                    if (expected.startsWith("OK:")) {
                        int expectedQty = Integer.parseInt(expected.substring(expected.lastIndexOf("qty=") + 4));
                        check("data/" + caseNumber + " " + p[0], quantity == expectedQty);
                    } else {
                        fail("data/" + caseNumber + ": ожидалась ошибка");
                    }
                } catch (IllegalArgumentException ex) {
                    check("data/" + caseNumber + " ожидаемая ошибка", expected.startsWith("SKIP:"));
                }
            }
        }
    }

    private static int findQuantity(Order order, String productId) {
        for (OrderItem item : order.getItems()) {
            if (item.getProduct().getId().equals(productId)) return item.getQuantity();
        }
        return -1;
    }

    private static void runInteractive() {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        Order order = order();
        System.out.println("Команды: add <id> <name> <price> <qty>, remove <id>, items, total, history, confirm, status, exit");
        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) break;
            String line = scanner.nextLine().trim();
            if (line.isEmpty() || "exit".equalsIgnoreCase(line)) break;
            String[] p = line.split("\\s+");
            try {
                if ("add".equalsIgnoreCase(p[0]) && p.length == 5) {
                    order.addProduct(new Product(p[1], p[2], Double.parseDouble(p[3])), Integer.parseInt(p[4]));
                    System.out.println("OK: товар добавлен");
                } else if ("remove".equalsIgnoreCase(p[0]) && p.length == 2) {
                    order.removeProduct(p[1]);
                    System.out.println("OK: удаление выполнено");
                } else if ("items".equalsIgnoreCase(p[0])) {
                    for (OrderItem item : order.getItems()) {
                        System.out.println(item.getProduct().getId() + " " + item.getProduct().getName() + " x" + item.getQuantity());
                    }
                } else if ("total".equalsIgnoreCase(p[0])) {
                    System.out.println(order.total());
                } else if ("history".equalsIgnoreCase(p[0])) {
                    System.out.println(order.getHistory());
                } else if ("confirm".equalsIgnoreCase(p[0])) {
                    order.confirm();
                    System.out.println("OK: заказ подтверждён");
                } else if ("status".equalsIgnoreCase(p[0])) {
                    System.out.println(order.getStatus());
                } else {
                    System.out.println("Неизвестная команда или неверное число аргументов");
                }
            } catch (RuntimeException ex) {
                System.out.println("ERROR: " + ex.getMessage());
            }
        }
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            fail(name);
        }
    }

    private static void expect(String name, Class<? extends Throwable> type, String messagePart, Action action) {
        try {
            action.run();
            fail(name + ": исключение не выброшено");
        } catch (Throwable ex) {
            boolean typeOk = type.isInstance(ex);
            boolean messageOk = messagePart == null || (ex.getMessage() != null && ex.getMessage().contains(messagePart));
            check(name, typeOk && messageOk);
        }
    }

    private static void fail(String name) {
        failed++;
        System.out.println("FAIL " + name);
    }
}
