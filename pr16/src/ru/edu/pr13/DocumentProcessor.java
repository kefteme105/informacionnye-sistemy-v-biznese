package ru.edu.pr13;

public class DocumentProcessor {
    public ProcessingResult process(Document d) {
        if (d == null || d.id() == null || d.id().isBlank() || d.id().matches(".*\\s.*"))
            throw new IllegalArgumentException("id");
        if (d.sizeKb() < 0) throw new IllegalArgumentException("size");
        long checksum = (long) d.id().hashCode() * 31 + d.sizeKb();
        return new ProcessingResult(d.id(), checksum);
    }
}
