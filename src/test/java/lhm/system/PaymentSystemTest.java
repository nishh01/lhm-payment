package lhm.system;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import lhm.demo.SeedData;
import lhm.model.TreatmentCourse;
import lhm.ocl.ConstraintViolationException;
import lhm.payment.Invoice;
import lhm.payment.Payment;
import lhm.payment.RestartFeePayment;
import lhm.payment.TreatmentPayment;
import lhm.validation.OclChecker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Scenario tests of the Process Treatment Payment use case (main, alternative and exception flows). */
class PaymentSystemTest {
    private SeedData data;
    private PaymentSystem system;

    @BeforeEach
    void setUp() {
        data = new SeedData();
        system = data.system;
    }

    // ---- main flow and alternative flows

    @Test
    @DisplayName("Self-pay: the client pays the total of the services")
    void selfPayMainFlow() {
        Payment p = system.startPayment("TC-002");
        assertEquals(Payment.APPROVED, p.getStatus());
        assertEquals("CLIENT", p.getPayerType());
        assertEquals(114.00, data.tc2.getFinalCost(), 0.001);
        assertEquals(TreatmentCourse.PAID, data.tc2.getStatus());
        assertEquals(0.00, system.invoiceFor("TC-002").getBalance(), 0.001);
    }

    @Test
    @DisplayName("Insured client with other-hospital services: total + provider charge + surcharge")
    void insuredWithExternalProvider() {
        Payment p = system.startPayment("TC-001");
        assertEquals(1950.30, data.tc1.getFinalCost(), 0.001);     // 1623.00 + 150.00 + 177.30
        assertEquals("INSURER", p.getPayerType());
        assertEquals(Payment.APPROVED, p.getStatus());
        assertInstanceOf(TreatmentPayment.class, p);
        assertEquals(1950.30, system.invoiceFor("TC-001").getTotalAmount(), 0.001);
    }

    @Test
    @DisplayName("Restarted course adds the restart fee, and an invalid policy falls back to the client")
    void restartAndInvalidPolicyFallback() {
        Payment p = system.startPayment("TC-003");
        assertEquals(1075.00, data.tc3.getFinalCost(), 0.001);     // 1000.00 + 75.00 restart fee, no surcharge
        assertEquals("CLIENT", p.getPayerType());
        assertEquals(Payment.APPROVED, p.getStatus());
    }

    @Test
    @DisplayName("Restart fee paid earlier is not charged again at completion")
    void restartFeePaidEarlierNotChargedTwice() {
        Payment fee = system.recordPayment("TC-003", 0, "CLIENT");
        assertInstanceOf(RestartFeePayment.class, fee);
        assertEquals(75.00, fee.getAmount(), 0.001);
        assertEquals(Payment.APPROVED, fee.getStatus());
        system.startPayment("TC-003");
        assertEquals(1000.00, data.tc3.getFinalCost(), 0.001);
    }

    // ---- exception flows

    @Test
    @DisplayName("Declined card: the payment is held as PENDING and no invoice is issued")
    void declinedPaymentIsPending() {
        Payment p = system.startPayment("TC-004");
        assertEquals(Payment.PENDING, p.getStatus());
        assertNull(system.invoiceFor("TC-004"));
        assertEquals(TreatmentCourse.COMPLETE, data.tc4.getStatus());
        assertEquals("PENDING", system.getPaymentStatus("TC-004"));
    }

    @Test
    @DisplayName("BR31 rejects paying for a course that is already paid")
    void cannotPayTwice() {
        system.startPayment("TC-002");
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> system.startPayment("TC-002"));
        assertEquals("BR31", e.getRuleId());
    }

    @Test
    @DisplayName("An unknown course ID is reported")
    void unknownCourse() {
        assertThrows(IllegalArgumentException.class, () -> system.startPayment("TC-404"));
    }

    // ---- individual operations

    @Test
    @DisplayName("calculateTreatmentCost() totals the services")
    void calculateTreatmentCost() {
        assertEquals(1623.00, system.calculateTreatmentCost("TC-001"), 0.001);
    }

    @Test
    @DisplayName("addOtherHospitalCharges() sums provider charges (BR35)")
    void otherHospitalCharges() {
        assertEquals(150.00, system.addOtherHospitalCharges("TC-001"), 0.001);
        assertEquals(0.00, system.addOtherHospitalCharges("TC-002"), 0.001);
    }

    @Test
    @DisplayName("applyRestartFee() returns the fixed fee for a restarted course (BR34)")
    void restartFeeForRestart() {
        assertEquals(PaymentSystem.RESTART_FEE, system.applyRestartFee("TC-003"), 0.001);
    }

    @Test
    @DisplayName("BR33 rejects the restart fee on a course that is not a restart")
    void restartFeeOnlyForRestart() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> system.applyRestartFee("TC-001"));
        assertEquals("BR33", e.getRuleId());
    }

    @Test
    @DisplayName("applyInsuranceSurcharge() is 10% of the cost so far for a valid policy")
    void insuranceSurcharge() {
        assertEquals(162.30, system.applyInsuranceSurcharge("TC-001", "POL-1001"), 0.001);   // 10% of 1623.00
    }

    @Test
    @DisplayName("BR36 rejects a surcharge under a policy the insurer does not recognise")
    void surchargeNeedsValidPolicy() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> system.applyInsuranceSurcharge("TC-003", "POL-9999"));
        assertEquals("BR36", e.getRuleId());
    }

    @Test
    @DisplayName("getPaymentStatus() reports NO_PAYMENT before anything is paid")
    void noPaymentYet() {
        assertEquals("NO_PAYMENT", system.getPaymentStatus("TC-002"));
    }

    // ---- notifications, invoices and validity

    @Test
    @DisplayName("Client and practitioner each receive one notification (BR38)")
    void notificationsToClientAndPractitioner() {
        system.startPayment("TC-002");
        assertEquals(2, system.getNotifications().size());
        assertEquals(1, data.james.getNotifications().size());
        assertEquals(1, data.daniel.getNotifications().size());
        assertTrue(data.james.getNotifications().get(0).getMessage().contains("APPROVED"));
    }

    @Test
    @DisplayName("A declined payment still notifies both people, with the PENDING status")
    void declinedStillNotifies() {
        system.startPayment("TC-004");
        assertEquals(2, system.getNotifications().size());
        assertTrue(data.omar.getNotifications().get(0).getMessage().contains("PENDING"));
    }

    @Test
    @DisplayName("Invoice numbers and payment IDs are numbered in order")
    void identifiersAreSequential() {
        Payment first = system.startPayment("TC-001");
        Payment second = system.startPayment("TC-002");
        assertEquals("PAY-0001", first.getPaymentId());
        assertEquals("PAY-0002", second.getPaymentId());
        Invoice invoice = system.invoiceFor("TC-002");
        assertNotNull(invoice);
        assertEquals("INV-0002", invoice.getInvoiceNumber());
    }

    @Test
    @DisplayName("After all four scenarios the whole object graph satisfies the OCL invariants")
    void allInvariantsHoldAfterAllScenarios() {
        for (String id : new String[] {"TC-001", "TC-002", "TC-003", "TC-004"}) system.startPayment(id);
        assertTrue(OclChecker.validate(system).isEmpty());
    }
}
