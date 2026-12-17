package ru.edu.pr03;

public record Employee(String id, String fullName) {
    public Employee {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("employee id is null or blank");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("employee name is null or blank");
        }
    }
}
