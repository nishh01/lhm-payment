package lhm.payment;

/** Implementor of the Bridge pattern: carries out a payment for one kind of payer. */
public interface PayerProcessor {
    String CLIENT = "CLIENT";
    String INSURER = "INSURER";

    /** Returns true when the payer accepts the payment. */
    boolean processPayment(double amount, String paymentId);

    String getPayerType();
}
