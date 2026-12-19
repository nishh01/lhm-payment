package lhm.ocl;

/** Thrown when an OCL invariant, precondition or postcondition is violated. */
public class ConstraintViolationException extends RuntimeException {
    private final String kind;
    private final String ruleId;

    public ConstraintViolationException(String kind, String ruleId, String message) {
        super(kind + " " + ruleId + " violated: " + message);
        this.kind = kind;
        this.ruleId = ruleId;
    }

    public String getKind() { return kind; }
    public String getRuleId() { return ruleId; }
}
