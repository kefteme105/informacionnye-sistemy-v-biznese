package ru.edu.pr03;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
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
        LocalDate today = LocalDate.now();
        BusinessTrip valid = new BusinessTrip("T-01", today.plusDays(1), today.plusDays(2));
        check("01 Конструктор: корректные данные", valid.getStatus() == TripStatus.DRAFT);
        expect("02 Конструктор: id=null", IllegalArgumentException.class, "id is null", new Action() {
            public void run() { new BusinessTrip(null, LocalDate.now(), LocalDate.now().plusDays(1)); }
        });
        expect("03 Конструктор: id blank", IllegalArgumentException.class, "id is null", new Action() {
            public void run() { new BusinessTrip(" ", LocalDate.now(), LocalDate.now().plusDays(1)); }
        });
        expect("04 Конструктор: start=null", IllegalArgumentException.class, "start must", new Action() {
            public void run() { new BusinessTrip("T", null, LocalDate.now()); }
        });
        expect("05 Конструктор: start>end", IllegalArgumentException.class, "start must", new Action() {
            public void run() { new BusinessTrip("T", LocalDate.now().plusDays(1), LocalDate.now()); }
        });

        BusinessTrip submitted = new BusinessTrip("T-02", today, today.plusDays(1));
        submitted.submit();
        check("06 submit: DRAFT->SUBMITTED", submitted.getStatus() == TripStatus.SUBMITTED);
        final BusinessTrip submittedFinal = submitted;
        expect("07 submit: повтор запрещён", IllegalStateException.class, "SUBMITTED", new Action() {
            public void run() { submittedFinal.submit(); }
        });
        submitted.approve();
        check("08 approve: SUBMITTED->APPROVED", submitted.getStatus() == TripStatus.APPROVED);
        expect("09 approve из DRAFT", IllegalStateException.class, "APPROVED", new Action() {
            public void run() { futureTrip("T-03").approve(); }
        });

        BusinessTrip rejected = futureTrip("T-04");
        rejected.submit();
        rejected.reject("R-001: Недопустимо");
        check("10 reject: причина с кодом", rejected.getStatus() == TripStatus.REJECTED);
        System.out.println(rejected.getStatus() + " — " + rejected.getRejectionReason());
        final BusinessTrip shortReason = futureTrip("T-05");
        shortReason.submit();
        expect("11 reject: причина короткая", IllegalArgumentException.class, "at least 15", new Action() {
            public void run() { shortReason.reject("нет"); }
        });
        expect("12 reject из DRAFT", IllegalStateException.class, "REJECTED", new Action() {
            public void run() { futureTrip("T-06").reject("R-003: достаточная причина"); }
        });

        BusinessTrip cancelled = futureTrip("T-07");
        cancelled.cancel();
        check("13 cancel из DRAFT", cancelled.getStatus() == TripStatus.CANCELLED);
        final BusinessTrip completed = new BusinessTrip("T-08", today.minusDays(3), today.minusDays(1));
        completed.submit();
        completed.approve();
        completed.complete();
        expect("14 cancel из COMPLETED", IllegalStateException.class, "CANCELLED", new Action() {
            public void run() { completed.cancel(); }
        });
        check("15 complete из APPROVED", completed.getStatus() == TripStatus.COMPLETED);
        final BusinessTrip onlySubmitted = new BusinessTrip("T-09", today.minusDays(2), today.minusDays(1));
        onlySubmitted.submit();
        expect("16 complete из SUBMITTED", IllegalStateException.class, "COMPLETED", new Action() {
            public void run() { onlySubmitted.complete(); }
        });
        final BusinessTrip futureApproved = new BusinessTrip("T-10", today.plusDays(1), today.plusDays(2));
        futureApproved.submit();
        futureApproved.approve();
        expect("17 complete до даты end", IllegalStateException.class, "только после", new Action() {
            public void run() { futureApproved.complete(); }
        });
        check("18 getRejectionReason", "R-001: Недопустимо".equals(rejected.getRejectionReason()));

        BusinessTripService service = new BusinessTripService();
        service.create("S-01", today.plusDays(1), today.plusDays(2));
        BusinessTrip serviceSubmitted = service.create("S-02", today.plusDays(2), today.plusDays(3));
        serviceSubmitted.submit();
        check("19 Service.findByStatus DRAFT", service.findByStatus(TripStatus.DRAFT).size() == 1);
        final List<BusinessTrip> immutable = service.findByStatus(TripStatus.DRAFT);
        expect("20 Service: результат неизменяем", UnsupportedOperationException.class, null, new Action() {
            public void run() { immutable.clear(); }
        });

        final BusinessTrip variantTrip = futureTrip("V27-01");
        variantTrip.submit();
        expect("21 вариант 27: отсутствует код", IllegalArgumentException.class, "requires code", new Action() {
            public void run() { variantTrip.reject("Достаточно длинная причина"); }
        });
        check("22 вариант 27: код извлечён", "R-001".equals(BusinessTrip.addRejectCode("R-001: причина отклонения")));
        check("23 вариант 27: код отсутствует", BusinessTrip.addRejectCode("без кода") == null);
        variantTrip.reject("R-001: Недостаточно бюджета");
        check("24 вариант 27: отклонение", variantTrip.getStatus() == TripStatus.REJECTED);
    }

    private static BusinessTrip futureTrip(String id) {
        return new BusinessTrip(id, LocalDate.now().plusDays(1), LocalDate.now().plusDays(2));
    }

    private static void runDataDriven(Path path) throws IOException {
        if (!Files.exists(path)) {
            fail("data-driven: файл не найден " + path);
            return;
        }
        int caseNumber = 0;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#") || line.startsWith("id;")) continue;
                caseNumber++;
                String[] p = line.split(";", -1);
                String expected = p[4];
                try {
                    BusinessTrip trip = new BusinessTrip(p[0], LocalDate.parse(p[1]), LocalDate.parse(p[2]));
                    performAction(trip, p[3]);
                    if (expected.startsWith("OK:status=")) {
                        String expectedStatus = expected.substring("OK:status=".length());
                        check("data/" + caseNumber + " " + p[0], trip.getStatus() == TripStatus.valueOf(expectedStatus));
                    } else if (expected.startsWith("OK:minDuration=")) {
                        boolean actual = new BusinessTripService().addMinDuration(trip);
                        boolean expectedValue = Boolean.parseBoolean(expected.substring("OK:minDuration=".length()));
                        check("data/" + caseNumber + " minDuration", actual == expectedValue);
                    } else {
                        fail("data/" + caseNumber + ": ожидалась ошибка");
                    }
                } catch (IllegalArgumentException ex) {
                    check("data/" + caseNumber + " ожидаемая IAE", expected.startsWith("SKIP:") || expected.contains("IllegalArgumentException"));
                } catch (IllegalStateException ex) {
                    check("data/" + caseNumber + " ожидаемая ISE", expected.contains("IllegalStateException"));
                }
            }
        }
    }

    private static void performAction(BusinessTrip trip, String action) {
        if ("SUBMIT".equals(action)) {
            trip.submit();
        } else if ("APPROVE".equals(action)) {
            trip.approve();
        } else if ("REJECT".equals(action)) {
            trip.reject("R-002: Недостаточно бюджета");
        } else if ("CANCEL".equals(action)) {
            trip.cancel();
        } else if ("COMPLETE".equals(action)) {
            trip.complete();
        } else if ("MIN_DURATION".equals(action)) {
            // Проверяется после возврата в runDataDriven.
        } else {
            throw new IllegalArgumentException("unknown action: " + action);
        }
    }

    private static void runInteractive() {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        BusinessTrip trip = null;
        System.out.println("Команды: create <id> <start> <end>, submit, approve, reject <reason>, cancel, complete, status, duration, exit");
        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) break;
            String line = scanner.nextLine().trim();
            if (line.isEmpty() || "exit".equalsIgnoreCase(line)) break;
            String[] p = line.split("\\s+", 2);
            try {
                if ("create".equalsIgnoreCase(p[0])) {
                    String[] args = p[1].split("\\s+");
                    trip = new BusinessTrip(args[0], LocalDate.parse(args[1]), LocalDate.parse(args[2]));
                    System.out.println("OK: создано, status=" + trip.getStatus());
                } else if (trip == null) {
                    System.out.println("ERROR: сначала выполните create");
                } else if ("submit".equalsIgnoreCase(p[0])) {
                    trip.submit();
                    System.out.println("OK: " + trip.getStatus());
                } else if ("approve".equalsIgnoreCase(p[0])) {
                    trip.approve();
                    System.out.println("OK: " + trip.getStatus());
                } else if ("reject".equalsIgnoreCase(p[0]) && p.length == 2) {
                    trip.reject(p[1]);
                    System.out.println("OK: " + trip.getStatus());
                } else if ("cancel".equalsIgnoreCase(p[0])) {
                    trip.cancel();
                    System.out.println("OK: " + trip.getStatus());
                } else if ("complete".equalsIgnoreCase(p[0])) {
                    trip.complete();
                    System.out.println("OK: " + trip.getStatus());
                } else if ("status".equalsIgnoreCase(p[0])) {
                    System.out.println(trip.getStatus());
                } else if ("duration".equalsIgnoreCase(p[0])) {
                    System.out.println(new BusinessTripService().addMinDuration(trip));
                } else {
                    System.out.println("Неизвестная команда");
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
