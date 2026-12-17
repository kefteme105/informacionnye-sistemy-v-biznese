package ru.edu.pr12;

import java.util.*;

public class NotificationService {
    private final ChannelFactory factory;
    private static final Map<ChannelType, List<ChannelType>> ROUTES = Map.of(
            ChannelType.EMAIL, List.of(ChannelType.EMAIL, ChannelType.SMS, ChannelType.INTERNAL),
            ChannelType.SMS, List.of(ChannelType.SMS),
            ChannelType.INTERNAL, List.of(ChannelType.INTERNAL));

    public NotificationService(ChannelFactory f) {
        factory = Objects.requireNonNull(f);
    }

    public NotificationResult notify(NotificationRequest r) {
        if (r == null || r.type() == null) throw new IllegalArgumentException("type is null");
        if (r.message() == null || r.message().isBlank())
            return new NotificationResult(false, "invalid message");
        List<ChannelType> route = ROUTES.getOrDefault(r.type(), List.of(r.type()));
        List<String> attempts = new ArrayList<>();
        NotificationResult result = new NotificationResult(false, "no channel");
        int switches = 0;
        for (ChannelType type : route) {
            NotificationRequest attempt = new NotificationRequest(type, r.recipient(), r.message());
            NotificationChannel channel = factory.get(type);
            result = channel.supports(attempt) ? channel.send(attempt)
                    : new NotificationResult(false, "invalid recipient");
            attempts.add(type + "=" + (result.success() ? "OK" : "FAIL") + " (" + result.details() + ")");
            if (result.success()) break;
            if (switches + 1 < route.size()) switches++;
        }
        if (route.size() == 1) return result;
        return new NotificationResult(result.success(), "switches=" + switches + "; " + String.join("; ", attempts));
    }
}
