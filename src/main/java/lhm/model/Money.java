package lhm.model;

/** Money helper: all amounts are doubles rounded to the penny. */
public final class Money {
    private Money() { }

    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
