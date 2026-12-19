package lhm.model;

import lhm.ocl.Ocl;

/** An operation: the base cost plus the theatre fee. */
public class Operation extends Service {
    private final double theatreFee;

    public Operation(String serviceId, String description, double baseCost, double theatreFee) {
        super(serviceId, description, baseCost);
        this.theatreFee = theatreFee;
        Ocl.inv(theatreFee >= 0, "BR06");
    }

    @Override
    public double getCost() { return Money.round2(getBaseCost() + theatreFee); }

    public double getTheatreFee() { return theatreFee; }
}
