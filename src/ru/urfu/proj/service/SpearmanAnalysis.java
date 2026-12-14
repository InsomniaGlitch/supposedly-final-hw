package ru.urfu.proj.service;

import java.util.Arrays;

public final class SpearmanAnalysis extends CorrelationAnalysis {
    private final boolean averageTies;

    public SpearmanAnalysis(String name, double[] x, double[] y, boolean averageTies) {
        super(name, x, y);
        this.averageTies = averageTies;
    }

    @Override
    public double calculate() {
        double[] ranksX = ranks(getX());
        double[] ranksY = ranks(getY());
        PearsonAnalysis rankCorrelation = new PearsonAnalysis("rank correlation", ranksX, ranksY, true);
        return rankCorrelation.calculate();
    }

    private double[] ranks(double[] values) {
        Integer[] order = new Integer[values.length];
        for (int i = 0; i < order.length; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> Double.compare(values[a], values[b]));
        double[] ranks = new double[values.length];
        int start = 0;
        while (start < order.length) {
            int end = start;
            while (end + 1 < order.length
                    && Double.compare(values[order[end]], values[order[end + 1]]) == 0) {
                end++;
            }
            double rank = averageTies ? ((start + 1) + (end + 1)) / 2.0 : start + 1;
            for (int i = start; i <= end; i++) ranks[order[i]] = rank;
            start = end + 1;
        }
        return ranks;
    }

    @Override
    public String toString() {
        return super.toString().replaceFirst("\\}$", ", averageTies=" + averageTies + "}");
    }

    @Override
    public boolean equals(Object object) {
        return super.equals(object)
                && averageTies == ((SpearmanAnalysis) object).averageTies;
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + Boolean.hashCode(averageTies);
    }
}
