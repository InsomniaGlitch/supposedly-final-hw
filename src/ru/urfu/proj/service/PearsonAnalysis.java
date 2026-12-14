package ru.urfu.proj.service;

public final class PearsonAnalysis extends CorrelationAnalysis {
    private final boolean clampToUnitInterval;

    public PearsonAnalysis(String name, double[] x, double[] y, boolean clampToUnitInterval) {
        super(name, x, y);
        this.clampToUnitInterval = clampToUnitInterval;
    }

    @Override
    public double calculate() {
        double[] x = getX();
        double[] y = getY();
        double meanX = mean(x);
        double meanY = mean(y);
        double numerator = 0.0, sumX = 0.0, sumY = 0.0;
        for (int i = 0; i < x.length; i++) {
            double dx = x[i] - meanX;
            double dy = y[i] - meanY;
            numerator += dx * dy;
            sumX += dx * dx;
            sumY += dy * dy;
        }
        if (sumX == 0.0 || sumY == 0.0) return Double.NaN;
        double result = numerator / Math.sqrt(sumX * sumY);
        return clampToUnitInterval ? Math.max(-1.0, Math.min(1.0, result)) : result;
    }

    private static double mean(double[] values) {
        double sum = 0.0;
        for (double value : values) sum += value;
        return sum / values.length;
    }

    @Override
    public String toString() {
        return super.toString().replaceFirst("\\}$", ", clampToUnitInterval=" + clampToUnitInterval + "}");
    }

    @Override
    public boolean equals(Object object) {
        return super.equals(object)
                && clampToUnitInterval == ((PearsonAnalysis) object).clampToUnitInterval;
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + Boolean.hashCode(clampToUnitInterval);
    }
}