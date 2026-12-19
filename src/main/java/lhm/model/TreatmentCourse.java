package lhm.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lhm.ocl.Ocl;

/** One course of treatment. It owns its services (composition). */
public class TreatmentCourse {
    public static final String ACTIVE = "ACTIVE";
    public static final String COMPLETE = "COMPLETE";
    public static final String PAID = "PAID";

    private final String courseId;
    private final LocalDate startDate;
    private LocalDate completionDate;
    private final double estimatedCost;
    private double finalCost;
    private final boolean isRestart;
    private String status = ACTIVE;
    private final Client client;
    private final Practitioner practitioner;
    private final List<Service> services = new ArrayList<>();
    private final List<ExternalProvider> externalProviders = new ArrayList<>();

    public TreatmentCourse(String courseId, LocalDate startDate, double estimatedCost, boolean isRestart,
                           Client client, Practitioner practitioner) {
        this.courseId = courseId;
        this.startDate = startDate;
        this.estimatedCost = estimatedCost;
        this.isRestart = isRestart;
        this.client = client;
        this.practitioner = practitioner;
        Ocl.inv(client != null && practitioner != null, "BR14");
        client.addCourse(this);
        practitioner.assign(this);
    }

    public void addService(Service service) {
        Ocl.pre(service != null && ACTIVE.equals(status), "BR10");
        int before = services.size();
        services.add(service);
        Ocl.post(services.contains(service) && services.size() == before + 1, "BR11");
    }

    public void addExternalProvider(ExternalProvider provider) { externalProviders.add(provider); }

    /** Total of the services only. Other charges are added by PaymentSystem. */
    public double calculateTotal() {
        double sum = 0;
        for (Service s : services) sum += s.getCost();   // polymorphic call
        double result = Money.round2(sum);
        double check = Money.round2(services.stream().mapToDouble(Service::getCost).sum());
        Ocl.post(result == check, "BR12");
        return result;
    }

    public void markComplete() {
        Ocl.pre(ACTIVE.equals(status) && !services.isEmpty(), "BR08");
        status = COMPLETE;
        completionDate = LocalDate.now();
        Ocl.post(COMPLETE.equals(status) && completionDate != null, "BR09");
        Ocl.inv(!completionDate.isBefore(startDate), "BR13");
    }

    public void markPaid() { status = PAID; }

    public void setFinalCost(double finalCost) { this.finalCost = finalCost; }

    public String getCourseId() { return courseId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getCompletionDate() { return completionDate; }
    public double getEstimatedCost() { return estimatedCost; }
    public double getFinalCost() { return finalCost; }
    public boolean isRestart() { return isRestart; }
    public String getStatus() { return status; }
    public Client getClient() { return client; }
    public Practitioner getPractitioner() { return practitioner; }
    public List<Service> getServices() { return Collections.unmodifiableList(services); }
    public List<ExternalProvider> getExternalProviders() { return Collections.unmodifiableList(externalProviders); }
}
