package lhm.payment;

import lhm.ocl.Ocl;

/** ConcreteImplementorA: the client pays directly. */
public class ClientPayer implements PayerProcessor {
    private final String paymentMethod;

    public ClientPayer(String paymentMethod) { this.paymentMethod = paymentMethod; }

    @Override
    public boolean processPayment(double amount, String paymentId) {
        Ocl.pre(amount > 0, "BR25");
        // A real system would call a card gateway. Here the method "DECLINED" simulates a refused card.
        return !"DECLINED".equalsIgnoreCase(paymentMethod);
    }

    @Override
    public String getPayerType() { return CLIENT; }

    public String getPaymentMethod() { return paymentMethod; }
}
