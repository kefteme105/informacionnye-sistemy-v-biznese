package ru.edu.pr12;

public class InternalChannel implements NotificationChannel {
    public boolean supports(NotificationRequest r) {
        return r != null && r.recipient() != null && !r.recipient().isBlank() && r.recipient().equals(r.recipient().strip());
    }

    public NotificationResult send(NotificationRequest r) {
        if (!supports(r)) return new NotificationResult(false, "invalid recipient");
        if (r.message() == null || r.message().isBlank()) return new NotificationResult(false, "invalid message");
        return new NotificationResult(true, "INTERNAL sent");
    }
}
