package lhm.payment;

import java.time.LocalDate;
import lhm.ocl.Ocl;

/**
 * Abstraction of the Bridge pattern. A payment knows what is being paid
 * (calculateAmount, supplied by the refined classes) and delegates how it is
 * paid to its PayerProcessor.
 */
public abstract class Payment {
    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String DECLINED = "DECLINED";

    private final String paymentId;
    private double amount;
    private LocalDate paymentDate;
    private String status = PENDING;
    private PayerProcessor processor;   // the bridge

    protected Payment(String paymentId, double amount) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.paymentDate = LocalDate.now();
        Ocl.inv(isValidState(), "BR20");
    }

    public void setProcessor(PayerProcessor processor) {
        if (processor == null) throw new IllegalArgumentException("A payer processor is required");
        this.processor = processor;
    }

    /** Works out the amount and asks the processor to carry the payment out. */
    public void process() {
        Ocl.pre(processor != null && PENDING.equals(status), "BR21");
        this.amount = calculateAmount();
        boolean accepted = processor.processPayment(amount, paymentId);
        this.status = accepted ? APPROVED : DECLINED;
        this.paymentDate = LocalDate.now();
        Ocl.post(APPROVED.equals(status) || DECLINED.equals(status), "BR22");
        Ocl.inv(isValidState(), "BR20");
    }

    /** Holds a declined payment for follow-up. */
    public void markPending() {
        Ocl.pre(DECLINED.equals(status), "BR23");
        this.status = PENDING;
        Ocl.post(PENDING.equals(status), "BR24");
    }

    /** Supplied by the refined abstractions. */
    public abstract double calculateAmount();

    public boolean isValidState() {
        boolean knownStatus = PENDING.equals(status) || APPROVED.equals(status) || DECLINED.equals(status);
        return knownStatus && amount >= 0;
    }

    public String getPayerType() { return processor == null ? null : processor.getPayerType(); }
    public String getPaymentId() { return paymentId; }
    public double getAmount() { return amount; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public String getStatus() { return status; }
    public PayerProcessor getProcessor() { return processor; }
}
