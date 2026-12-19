package lhm.demo;

import java.util.List;
import lhm.model.TreatmentCourse;
import lhm.ocl.ConstraintViolationException;
import lhm.ocl.OclRuleCatalogue;
import lhm.payment.Invoice;
import lhm.payment.Payment;
import lhm.system.PaymentSystem;
import lhm.validation.OclChecker;

/** Console demonstration of the Process Treatment Payment use case. */
public class Main {
    public static void main(String[] args) {
        SeedData data = new SeedData();
        PaymentSystem system = data.system;

        System.out.println("=== LHM Process Treatment Payment demo ===");
        for (TreatmentCourse course : List.of(data.tc1, data.tc2, data.tc3, data.tc4)) {
            System.out.println();
            System.out.println("--- Course " + course.getCourseId() + " for " + course.getClient().getName()
                    + " (practitioner " + course.getPractitioner().getName() + ")"
                    + (course.isRestart() ? " [restart]" : ""));
            System.out.printf("Services total      : %.2f%n", system.calculateTreatmentCost(course.getCourseId()));
            Payment payment = system.startPayment(course.getCourseId());
            System.out.printf("Final cost          : %.2f%n", course.getFinalCost());
            System.out.println("Payer               : " + payment.getPayerType());
            System.out.println("Payment status      : " + payment.getStatus() + " (" + payment.getClass().getSimpleName() + ")");
            Invoice invoice = system.invoiceFor(course.getCourseId());
            if (invoice != null) {
                System.out.printf("Invoice %s  : total %.2f, balance %.2f%n",
                        invoice.getInvoiceNumber(), invoice.getTotalAmount(), invoice.getBalance());
            } else {
                System.out.println("Invoice             : none (payment is " + system.getPaymentStatus(course.getCourseId()) + ")");
            }
            System.out.println("Course status       : " + course.getStatus());
        }

        System.out.println();
        System.out.println("--- Notifications received");
        System.out.println("Sara Ahmed       : " + data.sara.getNotifications().size());
        System.out.println("Dr Amira Khan    : " + data.amira.getNotifications().size());
        System.out.println("Total sent       : " + system.getNotifications().size());

        System.out.println();
        System.out.println("--- OCL check of the whole object graph");
        List<String> problems = OclChecker.validate(system);
        System.out.println(problems.isEmpty() ? "All invariants hold (0 violations)." : problems.toString());
        System.out.println("Rules in the catalogue: " + OclRuleCatalogue.all().size());

        System.out.println();
        System.out.println("--- OCL violation demonstration");
        try {
            system.startPayment("TC-001");   // already paid, so the precondition fails
        } catch (ConstraintViolationException e) {
            System.out.println("Caught: " + e.getMessage());
        }
    }
}
