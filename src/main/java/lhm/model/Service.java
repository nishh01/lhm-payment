package lhm.model;

import lhm.ocl.Ocl;

/** Abstract item of a treatment course. Each subclass works out its own cost. */
public abstract class Service {
    private final String serviceId;
    private final String description;
    private final double baseCost;

    protected Service(String serviceId, String description, double baseCost) {
        this.serviceId = serviceId;
        this.description = description;
        this.baseCost = baseCost;
        Ocl.inv(baseCost >= 0, "BR03");
    }

    /** Polymorphic cost of this service. */
    public abstract double getCost();

    public String getServiceId() { return serviceId; }
    public String getDescription() { return description; }
    public double getBaseCost() { return baseCost; }
}
