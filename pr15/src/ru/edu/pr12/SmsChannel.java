package ru.edu.pr12;

public class SmsChannel implements NotificationChannel {
    public boolean supports(NotificationRequest r) {
        return r != null && r.recipient() != null && r.recipient().matches("\\+[0-9]{10,}");
    }

    public NotificationResult send(NotificationRequest r) {
        if (!supports(r)) return new NotificationResult(false, "invalid recipient");
        if (r.message() == null || r.message().isBlank()) return new NotificationResult(false, "invalid message");
        return new NotificationResult(true, "SMS sent");
    }
}
