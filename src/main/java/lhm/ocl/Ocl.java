package lhm.ocl;

/**
 * Small design-by-contract helper. Each call checks one OCL statement from the
 * rule catalogue and throws a ConstraintViolationException when it does not hold.
 */
public final class Ocl {
    private Ocl() { }

    /** Invariant: must hold for an object in every stable state. */
    public static void inv(boolean condition, String ruleId) {
        if (!condition) throw violation("Invariant", ruleId);
    }

    /** Precondition: must hold before an operation runs. */
    public static void pre(boolean condition, String ruleId) {
        if (!condition) throw violation("Precondition", ruleId);
    }

    /** Postcondition: must hold after an operation has run. */
    public static void post(boolean condition, String ruleId) {
        if (!condition) throw violation("Postcondition", ruleId);
    }

    private static ConstraintViolationException violation(String kind, String ruleId) {
        return new ConstraintViolationException(kind, ruleId, OclRuleCatalogue.get(ruleId).ocl());
    }
}
