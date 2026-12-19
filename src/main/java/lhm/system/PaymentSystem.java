package lhm.system;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lhm.model.InsurancePolicy;
import lhm.model.Money;
import lhm.model.Notification;
import lhm.model.Person;
import lhm.model.TreatmentCourse;
import lhm.model.ExternalProvider;
import lhm.ocl.Ocl;
import lhm.payment.ClientPayer;
import lhm.payment.Invoice;
import lhm.payment.InsurerPayer;
import lhm.payment.PayerProcessor;
import lhm.payment.Payment;
import lhm.payment.RestartFeePayment;
import lhm.payment.TreatmentPayment;

/**
 * The system class. It is the single entry point of the Process Treatment Payment
 * use case and coordinates the other classes (low coupling).
 */
public class PaymentSystem {
    /** Fixed LHM fee for restarting an existing treatment. */
    public static final double RESTART_FEE = 75.00;

    private final PayerChoiceProvider chooser;
    private final Map<String, TreatmentCourse> courses = new LinkedHashMap<>();
    private final Map<String, Invoice> invoices = new LinkedHashMap<>();
    private final Map<String, Payment> payments = new LinkedHashMap<>();
    private final Map<String, Payment> treatmentPayments = new HashMap<>();
    private final Map<String, Payment> restartPayments = new HashMap<>();
    private final List<Notification> notifications = new ArrayList<>();
    private final Map<String, Workspace> workspaces = new HashMap<>();
    private int paymentSeq;
    private int invoiceSeq;
    private int notificationSeq;

    /** Working figures for one course while its payment is being prepared. */
    private static final class Workspace {
        double external;
        double restartFee;
        double surcharge;
        boolean restartFeeSettled;
        String paymentMethod = "CARD";
        String payerType = PayerProcessor.CLIENT;
        InsurancePolicy policy;
    }

    public PaymentSystem(PayerChoiceProvider chooser) { this.chooser = chooser; }

    public void registerCourse(TreatmentCourse course) { courses.put(course.getCourseId(), course); }

    // ------------------------------------------------------------------ use case

    /** Runs the whole use case for a completed treatment and returns the treatment payment. */
    public Payment startPayment(String courseId) {
        TreatmentCourse course = courseOf(courseId);
        Ocl.pre(TreatmentCourse.ACTIVE.equals(course.getStatus()) && !course.getServices().isEmpty(), "BR31");
        Workspace w = workspace(courseId);

        double total = calculateTreatmentCost(courseId);
        if (!course.getExternalProviders().isEmpty()) w.external = addOtherHospitalCharges(courseId);
        if (course.isRestart() && !w.restartFeeSettled) w.restartFee = applyRestartFee(courseId);
        course.markComplete();

        PayerChoice choice = chooser.requestPayerType(course.getClient());
        w.paymentMethod = choice.paymentMethod() == null ? "CARD" : choice.paymentMethod();
        w.payerType = PayerProcessor.CLIENT;                 // default and fallback
        if (PayerProcessor.INSURER.equals(choice.payerType())) {
            Optional<InsurancePolicy> policy = course.getClient().findPolicy(choice.policyNumber());
            if (policy.isPresent() && policy.get().isValid()) {
                w.policy = policy.get();
                w.surcharge = applyInsuranceSurcharge(courseId, choice.policyNumber());
                w.payerType = PayerProcessor.INSURER;
            }
        }

        double finalCost = Money.round2(total + w.external + w.restartFee + w.surcharge);
        course.setFinalCost(finalCost);

        Payment payment = recordPayment(courseId, finalCost, w.payerType);
        if (Payment.APPROVED.equals(payment.getStatus())) {
            issueInvoice(courseId);
            course.markPaid();
        } else {
            payment.markPending();
        }
        sendPaymentNotification(courseId);

        if (Payment.APPROVED.equals(payment.getStatus())) {
            Ocl.post(invoices.get(courseId) != null
                    && invoices.get(courseId).getBalance() == 0
                    && TreatmentCourse.PAID.equals(course.getStatus()), "BR32");
        }
        return payment;
    }

    /** Totals the services of the course (the included use case Calculate Treatment Cost). */
    public double calculateTreatmentCost(String courseId) {
        return courseOf(courseId).calculateTotal();
    }

    /** Extension: charges set by other hospitals whose services are in the course. */
    public double addOtherHospitalCharges(String courseId) {
        TreatmentCourse course = courseOf(courseId);
        double sum = 0;
        for (ExternalProvider provider : course.getExternalProviders()) sum += provider.getCharge();
        double result = Money.round2(sum);
        double check = Money.round2(course.getExternalProviders().stream().mapToDouble(ExternalProvider::getAdditionalCharge).sum());
        Ocl.post(result == check, "BR35");
        return result;
    }

    /** Extension: the fixed fee for restarting an existing treatment. */
    public double applyRestartFee(String courseId) {
        Ocl.pre(courseOf(courseId).isRestart(), "BR33");
        double result = RESTART_FEE;
        Ocl.post(result == RESTART_FEE, "BR34");
        return result;
    }

    /** Extension: the surcharge a valid policy adds to the cost so far. */
    public double applyInsuranceSurcharge(String courseId, String policyNumber) {
        TreatmentCourse course = courseOf(courseId);
        InsurancePolicy policy = course.getClient().findPolicy(policyNumber).orElse(null);
        Ocl.pre(policy != null && policy.isValid(), "BR36");
        Workspace w = workspace(courseId);
        double costSoFar = Money.round2(calculateTreatmentCost(courseId) + w.external + w.restartFee);
        return policy.calculateSurcharge(costSoFar);
    }

    /**
     * Creates, processes and records a payment. A restarted course that is still
     * active pays the restart fee on its own (RestartFeePayment). Otherwise the
     * payment is for the final cost (TreatmentPayment).
     */
    public Payment recordPayment(String courseId, double amount, String payerType) {
        TreatmentCourse course = courseOf(courseId);
        Workspace w = workspace(courseId);
        boolean restartFeeOnly = course.isRestart() && TreatmentCourse.ACTIVE.equals(course.getStatus());
        String id = nextPaymentId();
        Payment payment = restartFeeOnly
                ? new RestartFeePayment(id, courseId, RESTART_FEE)
                : new TreatmentPayment(id, courseId, amount);
        payment.setProcessor(buildProcessor(w, payerType));   // bridge: choose the implementor
        payment.process();
        payments.put(id, payment);
        if (restartFeeOnly) {
            restartPayments.put(courseId, payment);
            if (Payment.APPROVED.equals(payment.getStatus())) w.restartFeeSettled = true;
        } else {
            treatmentPayments.put(courseId, payment);
        }
        return payment;
    }

    /** The included use case Issue Invoice. */
    public Invoice issueInvoice(String courseId) {
        TreatmentCourse course = courseOf(courseId);
        Invoice invoice = new Invoice(nextInvoiceNumber(), course);
        invoice.generate();
        Payment payment = treatmentPayments.get(courseId);
        if (payment != null) invoice.setPayment(payment);
        invoices.put(courseId, invoice);
        return invoice;
    }

    /** The included use case Send Payment Notification: one message each for client and practitioner. */
    public void sendPaymentNotification(String courseId) {
        int before = notifications.size();
        TreatmentCourse course = courseOf(courseId);
        String text = String.format("Payment for course %s is %s (total %.2f GBP).",
                courseId, getPaymentStatus(courseId), course.getFinalCost());
        for (Person recipient : List.<Person>of(course.getClient(), course.getPractitioner())) {
            Notification notification = new Notification(nextNotificationId(), text, recipient);
            notification.send();
            notifications.add(notification);
        }
        Ocl.post(notifications.size() == before + 2, "BR38");
    }

    public String getPaymentStatus(String courseId) {
        if (treatmentPayments.containsKey(courseId)) return treatmentPayments.get(courseId).getStatus();
        if (restartPayments.containsKey(courseId)) return restartPayments.get(courseId).getStatus();
        return "NO_PAYMENT";
    }

    // ------------------------------------------------------------------ helpers

    public TreatmentCourse courseOf(String courseId) {
        TreatmentCourse course = courses.get(courseId);
        if (course == null) throw new IllegalArgumentException("Unknown course " + courseId);
        return course;
    }

    public Invoice invoiceFor(String courseId) { return invoices.get(courseId); }

    public Collection<TreatmentCourse> getCourses() { return Collections.unmodifiableCollection(courses.values()); }
    public Collection<Invoice> getInvoices() { return Collections.unmodifiableCollection(invoices.values()); }
    public Collection<Payment> getPayments() { return Collections.unmodifiableCollection(payments.values()); }
    public List<Notification> getNotifications() { return Collections.unmodifiableList(notifications); }

    private Workspace workspace(String courseId) { return workspaces.computeIfAbsent(courseId, k -> new Workspace()); }

    private PayerProcessor buildProcessor(Workspace w, String payerType) {
        if (PayerProcessor.INSURER.equals(payerType)) {
            if (w.policy == null) throw new IllegalArgumentException("No valid insurance policy has been selected");
            return new InsurerPayer(w.policy);
        }
        return new ClientPayer(w.paymentMethod);
    }

    private String nextPaymentId() { return String.format("PAY-%04d", ++paymentSeq); }
    private String nextInvoiceNumber() { return String.format("INV-%04d", ++invoiceSeq); }
    private String nextNotificationId() { return String.format("NTF-%04d", ++notificationSeq); }
}
