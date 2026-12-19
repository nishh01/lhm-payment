package lhm.model;

import lhm.ocl.Ocl;

/** A consultation or check-up. The base cost is the price of a 30 minute slot. */
public class Consultation extends Service {
    private static final double SLOT_MINUTES = 30.0;
    private final int durationMinutes;

    public Consultation(String serviceId, String description, double baseCost, int durationMinutes) {
        super(serviceId, description, baseCost);
        this.durationMinutes = durationMinutes;
        Ocl.inv(durationMinutes > 0, "BR04");
    }

    @Override
    public double getCost() { return Money.round2(getBaseCost() * durationMinutes / SLOT_MINUTES); }

    public int getDurationMinutes() { return durationMinutes; }
}
