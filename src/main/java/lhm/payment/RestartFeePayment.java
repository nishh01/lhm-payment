package lhm.payment;

/** RefinedAbstraction: a payment of the restart fee on its own. */
public class RestartFeePayment extends Payment {
    private final String courseId;
    private final double restartFee;

    public RestartFeePayment(String paymentId, String courseId, double restartFee) {
        super(paymentId, restartFee);
        this.courseId = courseId;
        this.restartFee = restartFee;
    }

    @Override
    public double calculateAmount() { return restartFee; }

    public String getCourseId() { return courseId; }
    public double getRestartFee() { return restartFee; }
}
