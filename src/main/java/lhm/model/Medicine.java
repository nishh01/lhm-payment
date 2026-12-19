package lhm.model;

import lhm.ocl.Ocl;

/** Medicine or tablets. The base cost is the price of one unit. */
public class Medicine extends Service {
    private final String medicineName;
    private final String medicineType;
    private final String dosage;
    private final int quantity;

    public Medicine(String serviceId, String medicineName, String medicineType, String dosage,
                    double unitCost, int quantity) {
        super(serviceId, medicineName, unitCost);
        this.medicineName = medicineName;
        this.medicineType = medicineType;
        this.dosage = dosage;
        this.quantity = quantity;
        Ocl.inv(quantity > 0, "BR05");
    }

    @Override
    public double getCost() { return Money.round2(getBaseCost() * quantity); }

    public String getMedicineName() { return medicineName; }
    public String getMedicineType() { return medicineType; }
    public String getDosage() { return dosage; }
    public int getQuantity() { return quantity; }
}
