package ru.edu.pr10;
import java.time.*;
import java.util.*;

public class BookingService {
    private static final Duration MIN = Duration.ofMinutes(30);
    private static final Duration MAX = Duration.ofHours(8);
    private final BookingRepository repo;

    public BookingService(BookingRepository repo) { this.repo = Objects.requireNonNull(repo); }

    public Booking book(String id, String room, LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("R1: end must be after start");
        }
        Duration duration = Duration.between(start, end);
        if (duration.compareTo(MIN) < 0 || duration.compareTo(MAX) > 0) {
            throw new IllegalArgumentException("R2: duration must be between 30 minutes and 8 hours");
        }
        if (now == null || start.isBefore(now)) throw new IllegalArgumentException("R5: start must not be in the past");
        if (!isAvailable(room, start, end)) throw new IllegalArgumentException("R3: room is not available");
        Booking booking = new Booking(id, room, start, end);
        repo.save(booking);
        return booking;
    }

    public boolean isAvailable(String room, LocalDateTime start, LocalDateTime end) {
        if (room == null || room.isBlank()) throw new IllegalArgumentException("room is blank");
        if (start == null || end == null || !end.isAfter(start)) throw new IllegalArgumentException("R1: end must be after start");
        return repo.findByRoom(room).stream().noneMatch(b -> overlaps(b, start, end));
    }

    boolean overlaps(Booking b, LocalDateTime start, LocalDateTime end) {
        return start.isBefore(b.end()) && b.start().isBefore(end);
    }

    public List<String> addBusyRoomsAt(LocalDateTime t) {
        Objects.requireNonNull(t, "t");
        return repo.findAll().stream()
                .filter(b -> !t.isBefore(b.start()) && t.isBefore(b.end()))
                .map(Booking::roomId).distinct().toList();
    }
}
