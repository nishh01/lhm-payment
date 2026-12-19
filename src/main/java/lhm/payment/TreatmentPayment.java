package lhm.payment;

import lhm.model.Money;

/** RefinedAbstraction: a payment of the final cost of a treatment course. */
public class TreatmentPayment extends Payment {
    private final String courseId;

    public TreatmentPayment(String paymentId, String courseId, double amountDue) {
        super(paymentId, amountDue);
        this.courseId = courseId;
    }

    @Override
    public double calculateAmount() { return Money.round2(getAmount()); }

    public String getCourseId() { return courseId; }
}
