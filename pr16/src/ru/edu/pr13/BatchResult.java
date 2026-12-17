package ru.edu.pr13;

import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public class BatchResult {
    private final AtomicInteger success = new AtomicInteger();
    private final AtomicInteger logged = new AtomicInteger();
    private final ConcurrentMap<String,String> errors = new ConcurrentHashMap<>();
    public void registerSuccess() { success.incrementAndGet(); }
    public void registerError(String id, String msg) {
        String key = id == null ? "<null>" : id;
        String reason = msg == null ? "unknown error" : msg;
        String uniqueKey = key;
        for (int i=2; errors.putIfAbsent(uniqueKey, reason) != null; i++) uniqueKey = key + "#" + i;
        System.err.println("FAILED " + uniqueKey + ": " + reason);
        logged.incrementAndGet();
    }
    public int successCount() { return success.get(); }
    public ConcurrentMap<String,String> errors() { return new ConcurrentHashMap<>(errors); }
    public int loggedErrorCount() { return logged.get(); }
}
