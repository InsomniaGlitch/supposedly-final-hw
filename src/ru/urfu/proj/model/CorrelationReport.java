package ru.urfu.proj.model;

import java.util.Objects;

public record CorrelationReport(
    String name,
    String methodName,
    double coefficient,
    CorrelationStrength strength,
    int sampleSize
) implements Comparable<CorrelationReport> {

    public CorrelationReport {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Report name must not be blank");
        }
        if (methodName == null || methodName.isBlank()) {
            throw new IllegalArgumentException("Method name must not be blank");
        }
        if (sampleSize < 2) {
            throw new IllegalArgumentException("Sample size must be at least 2");
        }
        Objects.requireNonNull(strength, "Strength must not be null");
    }

    // 6. Для демонстрации работы используйте запись и перечисление в рабочих сценариях проекта, а не просто в main. Есть ещё 2 момента.
    public String summary() {
        return strength.recommendation(coefficient) + " | Name: " + name
                + ", Method: " + methodName + ", n=" + sampleSize;
    }

    @Override
    public int compareTo(CorrelationReport other) {
        Objects.requireNonNull(other, "Cannot compare with null report");
        boolean thisNaN = Double.isNaN(this.coefficient);
        boolean otherNaN = Double.isNaN(other.coefficient);
        if (thisNaN && otherNaN) return 0;
        if (thisNaN) return 1;
        if (otherNaN) return -1;
        int byAbs = Double.compare(Math.abs(other.coefficient), Math.abs(this.coefficient));
        if (byAbs != 0) return byAbs;
        return Double.compare(other.coefficient, this.coefficient);
    }
}
