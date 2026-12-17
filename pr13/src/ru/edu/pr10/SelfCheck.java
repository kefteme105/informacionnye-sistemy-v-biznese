package ru.edu.pr10;
import java.time.*;
import java.util.*;
import java.nio.file.*;

public class SelfCheck {
    private static final LocalDateTime T = LocalDateTime.parse("2026-10-01T10:00");
    private static final LocalDateTime NOW = T.minusDays(1);
    private static int passed;

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--interactive")) {
            try (Scanner scanner = new Scanner(System.in)) {
                System.out.print("CSV path: ");
                csv(Path.of(scanner.nextLine()));
            }
            return;
        }
        BookingRepository repo = new BookingRepository();
        BookingService s = new BookingService(repo);
        Booking b = new Booking("B", "R1", T, T.plusHours(1));
        repo.save(b);
        check("duration", b.duration().equals(Duration.ofHours(1)));
        check("accessors", b.id().equals("B") && b.roomId().equals("R1") && b.start().equals(T) && b.end().equals(T.plusHours(1)));
        check("separate", !s.overlaps(b,T.plusHours(2),T.plusHours(3)));
        check("partial", s.overlaps(b,T.plusMinutes(30),T.plusHours(2)));
        check("touch", !s.overlaps(b,T.plusHours(1),T.plusHours(2)));
        check("inside", s.overlaps(b,T.plusMinutes(5),T.plusMinutes(20)));
        check("free room", s.isAvailable("R2",T,T.plusHours(1)));
        check("occupied", !s.isAvailable("R1",T,T.plusHours(1)));
        check("availability read only", repo.findAll().size() == 1);
        check("saved", repo.findByRoom("R2").isEmpty() && s.book("C","R2",T,T.plusHours(1),NOW).equals(repo.findByRoom("R2").get(0)));
        check("R1", rejects(() -> s.book("X","R3",T,T,NOW),"R1"));
        check("R2 14 min", rejects(() -> s.book("X","R3",T,T.plusMinutes(14),NOW),"R2"));
        check("R2 9 hours", rejects(() -> s.book("X","R3",T,T.plusHours(9),NOW),"R2"));
        check("R2 former minimum 15", rejects(() -> s.book("X","R3",T,T.plusMinutes(15),NOW),"R2"));
        check("R2 exactly 8 hours", s.book("L","R3",T,T.plusHours(8),NOW) != null);
        check("R5", rejects(() -> s.book("X","R4",T,T.plusHours(1),T.plusSeconds(1)),"R5"));
        check("R3", rejects(() -> s.book("X","R1",T,T.plusHours(1),NOW),"R3"));
        check("R4 adjacent", s.book("A","R1",T.plusHours(1),T.plusHours(2),NOW) != null);
        check("27A 29 min", rejects(() -> s.book("X","R4",T,T.plusMinutes(29),NOW),"R2"));
        check("27A 30 min", s.book("M","R4",T,T.plusMinutes(30),NOW) != null);
        check("27B start inclusive", s.addBusyRoomsAt(T).equals(List.of("R1","R2","R3","R4")));
        check("27B end exclusive", s.addBusyRoomsAt(T.plusHours(8)).isEmpty());
        check("27B adjacent unique", s.addBusyRoomsAt(T.plusHours(1)).size() == 2 && s.addBusyRoomsAt(T.plusHours(1)).containsAll(List.of("R1","R3")));
        check("midnight", s.book("N","R5",T.plusHours(13),T.plusHours(14),NOW).duration().equals(Duration.ofHours(1)));
        System.out.println("Unit PASS: " + passed);
        csv(Path.of(args.length == 0 ? "data/sample.csv" : args[0]));
    }

    private static void check(String name, boolean ok) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS " + ++passed + " " + name);
    }
    private static boolean rejects(Runnable action, String rule) {
        try { action.run(); return false; }
        catch (IllegalArgumentException ex) { return ex.getMessage().startsWith(rule); }
    }
    private static void csv(Path path) throws Exception {
        BookingService service = new BookingService(new BookingRepository());
        List<String> rows = Files.readAllLines(path);
        for (int i = 1; i < rows.size(); i++) {
            try {
                String[] row = rows.get(i).split(";", -1);
                if (row.length != 3 || row[0].isBlank()) throw new IllegalArgumentException("expected room;start;end");
                Booking b = service.book("CSV-" + i, row[0], LocalDateTime.parse(row[1]),
                        LocalDateTime.parse(row[2]), NOW);
                System.out.printf("CSV %d OK %s%n", i + 1, b.id());
            } catch (IllegalArgumentException | DateTimeException ex) {
                System.out.printf("CSV %d ERROR %s%n", i + 1, ex.getMessage());
            }
        }
    }
}
