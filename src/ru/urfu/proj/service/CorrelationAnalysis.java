package ru.urfu.proj.service;

import ru.urfu.proj.model.CorrelationReport;
import ru.urfu.proj.model.CorrelationStrength;
import java.util.Arrays;
import java.util.Objects;

public abstract class CorrelationAnalysis {
    private final String name;
    private final double[] x;
    private final double[] y;

    protected CorrelationAnalysis(String name, double[] x, double[] y) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name must not be blank");
        }
        if (x == null || y == null) {
            throw new IllegalArgumentException("Data arrays must not be null");
        }
        if (x.length < 2 || x.length != y.length) {
            throw new IllegalArgumentException("Arrays must have equal lengths of at least 2");
        }
        validateFinite(x, "X");
        validateFinite(y, "Y");
        this.name = name.trim();
        this.x = x.clone();
        this.y = y.clone();
    }

    private static void validateFinite(double[] values, String label) {
        for (double value : values) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(label + " values must be finite numbers");
            }
        }
    }

    public final String getName() { return name; }
    protected final double[] getX() { return x.clone(); }
    protected final double[] getY() { return y.clone(); }

    public abstract double calculate();

    // 6. Для демонстрации работы используйте запись и перечисление в рабочих сценариях проекта, а не просто в main. Есть ещё 2 момента.
    public CorrelationReport evaluate(String reportName) {
        double r = calculate();
        CorrelationStrength strength = CorrelationStrength.fromCoefficient(r);
        return new CorrelationReport(reportName, name, r, strength, x.length);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{name='" + name + "', x="
                + Arrays.toString(x) + ", y=" + Arrays.toString(y) + '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        CorrelationAnalysis other = (CorrelationAnalysis) object;
        return name.equals(other.name)
                && Arrays.equals(x, other.x)
                && Arrays.equals(y, other.y);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(getClass(), name);
        result = 31 * result + Arrays.hashCode(x);
        result = 31 * result + Arrays.hashCode(y);
        return result;
    }
}