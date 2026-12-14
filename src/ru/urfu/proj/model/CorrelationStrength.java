package ru.urfu.proj.model;

public enum CorrelationStrength {
    NONE("Absent", 0.0),
    WEAK("Meager", 0.1),
    MODERATE("Moderate", 0.3),
    STRONG("Major", 0.5),
    VERY_STRONG("Most certain", 0.7),
    UNDEFINED("Undefined", -1.0);

    // 3. Расширьте enum дополнительным полем.
    private final String label;
    private final double minAbsValue;

    CorrelationStrength(String label, double minAbsValue) {
        this.label = label;
        this.minAbsValue = minAbsValue;
    }

    public String getLabel() {
        return label;
    }

    public double getMinAbsValue() {
        return minAbsValue;
    }

    public static CorrelationStrength fromCoefficient(double r) {
        if (Double.isNaN(r) || !Double.isFinite(r)) {
            return UNDEFINED;
        }
        double abs = Math.abs(r);
        if (abs >= VERY_STRONG.minAbsValue) return VERY_STRONG;
        if (abs >= STRONG.minAbsValue) return STRONG;
        if (abs >= MODERATE.minAbsValue) return MODERATE;
        if (abs >= WEAK.minAbsValue) return WEAK;
        return NONE;
    }

    // 2. Используйте enum в switch-инструкции или выражении минимум в одном осмысленном сценарии проекта.
    // 6. Для демонстрации работы используйте запись и перечисление в рабочих сценариях проекта, а не просто в main. Есть ещё 2 момента.
    public String recommendation(double r) {
        return switch (this) {
            case VERY_STRONG -> String.format("[%s, floor %.2f] Perfect corr. (r=%.4f): use it as you will.", label, minAbsValue, r);
            case STRONG -> String.format("[%s, floor %.2f] Strong corr. (r=%.4f): consider using it if that's the best there is.", label, minAbsValue, r);
            case MODERATE -> String.format("[%s, floor %.2f] Noticeable corr. (r=%.4f): check if a side factor produces noise.", label, minAbsValue, r);
            case WEAK -> String.format("[%s, floor %.2f] Weak corr. (r=%.4f): ttest on a bigger volume.", label, minAbsValue, r);
            case NONE -> String.format("[%s, floor %.2f] Nothing here correlates (r=%.4f).", label, minAbsValue, r);
            case UNDEFINED -> String.format("[%s] Undefined (a row has 0 dispersion).", label);
        };
    }
}