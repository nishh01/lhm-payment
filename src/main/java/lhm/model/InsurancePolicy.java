package lhm.model;

import lhm.ocl.Ocl;

/** A policy held by a client and issued by an insurer. */
public class InsurancePolicy {
    private final String policyNumber;
    private final double surchargeRate;
    private final Insurer insurer;

    public InsurancePolicy(String policyNumber, double surchargeRate, Insurer insurer) {
        this.policyNumber = policyNumber;
        this.surchargeRate = surchargeRate;
        this.insurer = insurer;
        Ocl.inv(surchargeRate >= 0 && surchargeRate <= 1, "BR17");
    }

    public double calculateSurcharge(double cost) {
        Ocl.pre(cost >= 0, "BR18");
        double result = Money.round2(cost * surchargeRate);
        Ocl.post(Math.abs(result - cost * surchargeRate) < 0.005 + 1e-9, "BR19");
        return result;
    }

    /** A policy can be used when its insurer recognises the policy number. */
    public boolean isValid() {
        return insurer != null && insurer.validatePolicy(policyNumber);
    }

    public String getPolicyNumber() { return policyNumber; }
    public double getSurchargeRate() { return surchargeRate; }
    public Insurer getInsurer() { return insurer; }
}
