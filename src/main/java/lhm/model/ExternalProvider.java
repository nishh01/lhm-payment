package lhm.model;

import lhm.ocl.Ocl;

/** Another hospital or medical centre that supplies a service in a course. */
public class ExternalProvider {
    private final String providerId;
    private final String providerName;
    private final double additionalCharge;

    public ExternalProvider(String providerId, String providerName, double additionalCharge) {
        this.providerId = providerId;
        this.providerName = providerName;
        this.additionalCharge = additionalCharge;
        Ocl.inv(additionalCharge >= 0, "BR16");
    }

    public double getCharge() { return additionalCharge; }

    public String getProviderId() { return providerId; }
    public String getProviderName() { return providerName; }
    public double getAdditionalCharge() { return additionalCharge; }
}
