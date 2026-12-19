package lhm.system;

import lhm.payment.PayerProcessor;

/** What the client chooses when asked for the payer type. */
public record PayerChoice(String payerType, String policyNumber, String paymentMethod) {

    public static PayerChoice selfPay(String paymentMethod) {
        return new PayerChoice(PayerProcessor.CLIENT, null, paymentMethod);
    }

    public static PayerChoice insurer(String policyNumber) {
        return new PayerChoice(PayerProcessor.INSURER, policyNumber, "CARD");
    }
}
