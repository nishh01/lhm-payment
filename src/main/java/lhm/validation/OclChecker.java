package lhm.validation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lhm.model.Client;
import lhm.model.InsurancePolicy;
import lhm.model.TreatmentCourse;
import lhm.payment.Invoice;
import lhm.payment.Payment;
import lhm.system.PaymentSystem;

/**
 * Checks the OCL invariants over a whole object graph and reports every rule that
 * is broken. It is used after a run to prove that the system is in a valid state.
 */
public final class OclChecker {
    private OclChecker() { }

    /** Returns one message per violated invariant. An empty list means everything holds. */
    public static List<String> validate(PaymentSystem system) {
        List<String> problems = new ArrayList<>();
        Set<Client> clients = new HashSet<>();
        for (TreatmentCourse c : system.getCourses()) {
            if (c.getClient() == null || c.getPractitioner() == null)
                problems.add("BR14 course " + c.getCourseId() + " needs a client and a practitioner");
            if (!TreatmentCourse.ACTIVE.equals(c.getStatus()) && c.getServices().isEmpty())
                problems.add("BR07 course " + c.getCourseId() + " has no services");
            if (c.getCompletionDate() != null && c.getCompletionDate().isBefore(c.getStartDate()))
                problems.add("BR13 course " + c.getCourseId() + " completes before it starts");
            if (c.getClient() != null) {
                clients.add(c.getClient());
                if (!c.getClient().getHistory().contains(c))
                    problems.add("BR39 course " + c.getCourseId() + " is missing from its client's history");
            }
        }
        for (Client client : clients) {
            long distinct = client.getPolicies().stream().map(InsurancePolicy::getPolicyNumber).distinct().count();
            if (distinct != client.getPolicies().size())
                problems.add("BR15 client " + client.getPersonId() + " has duplicate policy numbers");
        }
        for (Payment p : system.getPayments()) {
            if (!p.isValidState()) problems.add("BR20 payment " + p.getPaymentId() + " is in an invalid state");
        }
        for (Invoice i : system.getInvoices()) {
            if (i.getTotalAmount() < 0) problems.add("BR27 invoice " + i.getInvoiceNumber() + " has a negative total");
            if (i.getBalance() < 0) problems.add("BR30 invoice " + i.getInvoiceNumber() + " has a negative balance");
        }
        return problems;
    }
}
