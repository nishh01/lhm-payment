package lhm.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lhm.ocl.Ocl;

/** A person who receives treatment (the case study also calls clients patients). */
public class Client extends Person {
    private final LocalDate registrationDate;
    private final List<String> allergies;
    private final List<TreatmentCourse> courses = new ArrayList<>();
    private final List<InsurancePolicy> policies = new ArrayList<>();

    public Client(String personId, String name, String email, String phone,
                  LocalDate registrationDate, List<String> allergies) {
        super(personId, name, email, phone);
        this.registrationDate = registrationDate;
        this.allergies = new ArrayList<>(allergies);
    }

    /** Returns the previous treatment courses of this client (their medical history). */
    public List<TreatmentCourse> getHistory() { return Collections.unmodifiableList(courses); }

    void addCourse(TreatmentCourse course) {
        courses.add(course);
        Ocl.inv(courses.stream().allMatch(c -> c.getClient() == this), "BR39");
    }

    public void addPolicy(InsurancePolicy policy) {
        policies.add(policy);
        long distinct = policies.stream().map(InsurancePolicy::getPolicyNumber).distinct().count();
        if (distinct != policies.size()) {
            policies.remove(policy);
            Ocl.inv(false, "BR15");
        }
    }

    public Optional<InsurancePolicy> findPolicy(String policyNumber) {
        return policies.stream().filter(p -> p.getPolicyNumber().equals(policyNumber)).findFirst();
    }

    public List<InsurancePolicy> getPolicies() { return Collections.unmodifiableList(policies); }
    public List<String> getAllergies() { return Collections.unmodifiableList(allergies); }
    public LocalDate getRegistrationDate() { return registrationDate; }
}
