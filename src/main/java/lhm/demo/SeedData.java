package lhm.demo;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lhm.model.Client;
import lhm.model.Consultation;
import lhm.model.ExternalProvider;
import lhm.model.InsurancePolicy;
import lhm.model.Insurer;
import lhm.model.Medicine;
import lhm.model.Operation;
import lhm.model.Practitioner;
import lhm.model.TreatmentCourse;
import lhm.system.PayerChoice;
import lhm.system.PaymentSystem;

/** Creates the test and demonstration data: four clients, two practitioners and four courses. */
public class SeedData {
    public final Insurer insurer = new Insurer("INS-001", "SafeLife Insurance");
    public final Practitioner amira = new Practitioner("PR-001", "Dr Amira Khan", "amira.khan@lhm.example", "020 7946 0101", "Surgeon");
    public final Practitioner daniel = new Practitioner("PR-002", "Dr Daniel Reed", "daniel.reed@lhm.example", "020 7946 0102", "Consultant");
    public final Client sara = new Client("CL-001", "Sara Ahmed", "sara.ahmed@example.com", "07700 900001", LocalDate.of(2024, 3, 12), List.of("Penicillin"));
    public final Client james = new Client("CL-002", "James Walker", "james.walker@example.com", "07700 900002", LocalDate.of(2025, 1, 20), List.of());
    public final Client lina = new Client("CL-003", "Lina Haddad", "lina.haddad@example.com", "07700 900003", LocalDate.of(2023, 9, 5), List.of("Latex"));
    public final Client omar = new Client("CL-004", "Omar Said", "omar.said@example.com", "07700 900004", LocalDate.of(2025, 6, 2), List.of());

    public final TreatmentCourse tc1;   // insured client, external provider, valid policy
    public final TreatmentCourse tc2;   // self-pay by card
    public final TreatmentCourse tc3;   // restarted treatment, policy not recognised by the insurer
    public final TreatmentCourse tc4;   // card declined

    public final Map<String, PayerChoice> choices = new HashMap<>();
    public final PaymentSystem system;

    public SeedData() {
        insurer.registerPolicy("POL-1001");
        sara.addPolicy(new InsurancePolicy("POL-1001", 0.10, insurer));
        lina.addPolicy(new InsurancePolicy("POL-9999", 0.08, insurer));   // not registered with the insurer

        tc1 = new TreatmentCourse("TC-001", LocalDate.of(2026, 10, 1), 1600.00, false, sara, amira);
        tc1.addService(new Consultation("SV-101", "Pre-operative consultation", 60.00, 30));
        tc1.addService(new Operation("SV-102", "Knee arthroscopy", 1200.00, 300.00));
        tc1.addService(new Medicine("SV-103", "Amoxicillin-free antibiotic", "tablet", "500 mg", 4.50, 14));
        tc1.addExternalProvider(new ExternalProvider("EP-1", "Harbour Imaging Centre", 150.00));

        tc2 = new TreatmentCourse("TC-002", LocalDate.of(2026, 10, 5), 100.00, false, james, daniel);
        tc2.addService(new Consultation("SV-201", "Check-up", 60.00, 45));
        tc2.addService(new Medicine("SV-202", "Ibuprofen", "tablet", "400 mg", 12.00, 2));

        tc3 = new TreatmentCourse("TC-003", LocalDate.of(2026, 10, 8), 1000.00, true, lina, amira);
        tc3.addService(new Operation("SV-301", "Follow-up surgery", 800.00, 150.00));
        tc3.addService(new Medicine("SV-302", "Painkiller", "tablet", "30 mg", 5.00, 10));

        tc4 = new TreatmentCourse("TC-004", LocalDate.of(2026, 10, 12), 120.00, false, omar, daniel);
        tc4.addService(new Consultation("SV-401", "Specialist consultation", 60.00, 60));

        choices.put("CL-001", PayerChoice.insurer("POL-1001"));
        choices.put("CL-002", PayerChoice.selfPay("CARD"));
        choices.put("CL-003", PayerChoice.insurer("POL-9999"));
        choices.put("CL-004", PayerChoice.selfPay("DECLINED"));

        system = new PaymentSystem(client -> choices.getOrDefault(client.getPersonId(), PayerChoice.selfPay("CARD")));
        for (TreatmentCourse c : List.of(tc1, tc2, tc3, tc4)) system.registerCourse(c);
    }
}
