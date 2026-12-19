package lhm.payment;

import lhm.model.InsurancePolicy;
import lhm.ocl.Ocl;

/** ConcreteImplementorB: the insurer pays under a valid policy. */
public class InsurerPayer implements PayerProcessor {
    private final InsurancePolicy policy;

    public InsurerPayer(InsurancePolicy policy) { this.policy = policy; }

    @Override
    public boolean processPayment(double amount, String paymentId) {
        Ocl.pre(amount > 0 && policy != null && policy.isValid(), "BR26");
        return true;
    }

    @Override
    public String getPayerType() { return INSURER; }

    public InsurancePolicy getPolicy() { return policy; }
    public String getPolicyNumber() { return policy.getPolicyNumber(); }
}
