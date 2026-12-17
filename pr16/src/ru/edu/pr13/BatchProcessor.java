package ru.edu.pr13;

import java.util.*;
import java.util.concurrent.*;

public class BatchProcessor {
    private final DocumentProcessor processor;
    private ExecutorService lastExecutor;
    private int effectivePoolSize;

    public BatchProcessor(DocumentProcessor p) { processor = Objects.requireNonNull(p); }

    public BatchResult processAll(List<Document> docs, int poolSize) {
        Objects.requireNonNull(docs);
        effectivePoolSize = Math.max(1, Math.min(8, poolSize));
        ExecutorService executor = Executors.newFixedThreadPool(effectivePoolSize);
        lastExecutor = executor;
        BatchResult result = new BatchResult();
        List<Future<ProcessingResult>> futures = new ArrayList<>();
        try {
            for (Document doc : docs) {
                Callable<ProcessingResult> task = () -> processor.process(doc);
                futures.add(executor.submit(task));
            }
            for (int i = 0; i < futures.size(); i++) {
                Document document = docs.get(i);
                String id = document == null ? null : document.id();
                try {
                    futures.get(i).get();
                    result.registerSuccess();
                } catch (ExecutionException ex) {
                    result.registerError(id, ex.getCause().getMessage());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    for (int j=i;j<docs.size();j++) {
                        futures.get(j).cancel(true);
                        Document pending=docs.get(j);
                        result.registerError(pending == null ? null : pending.id(), "interrupted");
                    }
                    break;
                }
            }
            return result;
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) executor.shutdownNow();
            } catch (InterruptedException ex) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
    public boolean isShutdown() { return lastExecutor != null && lastExecutor.isShutdown(); }
    public int effectivePoolSize() { return effectivePoolSize; }
}
