package lhm.model;

import java.util.HashSet;
import java.util.Set;

/** The company that issues policies. Its own system is simulated by a set of registered policies. */
public class Insurer {
    private final String insurerId;
    private final String name;
    private final Set<String> registeredPolicies = new HashSet<>();

    public Insurer(String insurerId, String name) {
        this.insurerId = insurerId;
        this.name = name;
    }

    public void registerPolicy(String policyNumber) { registeredPolicies.add(policyNumber); }

    /** Stands for the call to the insurer's system. */
    public boolean validatePolicy(String policyNumber) {
        return policyNumber != null && registeredPolicies.contains(policyNumber);
    }

    public String getInsurerId() { return insurerId; }
    public String getName() { return name; }
}
