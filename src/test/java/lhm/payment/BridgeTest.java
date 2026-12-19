package lhm.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import lhm.demo.SeedData;
import lhm.model.InsurancePolicy;
import lhm.ocl.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests of the Bridge pattern: Payment (abstraction) and PayerProcessor (implementor). */
class BridgeTest {
    private SeedData data;

    @BeforeEach
    void setUp() { data = new SeedData(); }

    @Test
    @DisplayName("A client payment by card is approved")
    void clientPayerApproves() {
        Payment p = new TreatmentPayment("P1", "TC-001", 100.00);
        p.setProcessor(new ClientPayer("CARD"));
        p.process();
        assertEquals(Payment.APPROVED, p.getStatus());
        assertEquals("CLIENT", p.getPayerType());
    }

    @Test
    @DisplayName("A refused card gives a DECLINED payment")
    void declinedCard() {
        Payment p = new TreatmentPayment("P2", "TC-004", 100.00);
        p.setProcessor(new ClientPayer("DECLINED"));
        p.process();
        assertEquals(Payment.DECLINED, p.getStatus());
    }

    @Test
    @DisplayName("An insurer payment under a valid policy is approved")
    void insurerPayerApproves() {
        InsurancePolicy policy = data.sara.findPolicy("POL-1001").orElseThrow();
        Payment p = new TreatmentPayment("P3", "TC-001", 500.00);
        p.setProcessor(new InsurerPayer(policy));
        p.process();
        assertEquals(Payment.APPROVED, p.getStatus());
        assertEquals("INSURER", p.getPayerType());
    }

    @Test
    @DisplayName("BR26 rejects an insurer payment under a policy the insurer does not know")
    void insurerPayerRejectsInvalidPolicy() {
        InsurancePolicy policy = data.lina.findPolicy("POL-9999").orElseThrow();
        Payment p = new TreatmentPayment("P4", "TC-003", 500.00);
        p.setProcessor(new InsurerPayer(policy));
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class, p::process);
        assertEquals("BR26", e.getRuleId());
    }

    @Test
    @DisplayName("The same kind of payment can use either implementor (the bridge)")
    void sameAbstractionDifferentImplementors() {
        Payment byClient = new TreatmentPayment("P5", "TC-001", 80.00);
        Payment byInsurer = new TreatmentPayment("P6", "TC-001", 80.00);
        byClient.setProcessor(new ClientPayer("CARD"));
        byInsurer.setProcessor(new InsurerPayer(data.sara.findPolicy("POL-1001").orElseThrow()));
        byClient.process();
        byInsurer.process();
        assertEquals("CLIENT", byClient.getPayerType());
        assertEquals("INSURER", byInsurer.getPayerType());
        assertEquals(byClient.calculateAmount(), byInsurer.calculateAmount(), 0.001);
    }

    @Test
    @DisplayName("A payment of the restart fee always charges the fixed fee")
    void restartFeePaymentAmount() {
        Payment p = new RestartFeePayment("P7", "TC-003", 75.00);
        p.setProcessor(new ClientPayer("CARD"));
        p.process();
        assertEquals(75.00, p.getAmount(), 0.001);
        assertEquals(Payment.APPROVED, p.getStatus());
    }

    @Test
    @DisplayName("BR25 rejects a client payment of zero")
    void zeroAmountRejected() {
        Payment p = new TreatmentPayment("P8", "TC-002", 0.00);
        p.setProcessor(new ClientPayer("CARD"));
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class, p::process);
        assertEquals("BR25", e.getRuleId());
    }

    @Test
    @DisplayName("BR21 rejects processing a payment that has no processor")
    void processNeedsProcessor() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> new TreatmentPayment("P9", "TC-002", 10).process());
        assertEquals("BR21", e.getRuleId());
    }

    @Test
    @DisplayName("BR21 rejects processing a payment twice")
    void cannotProcessTwice() {
        Payment p = new TreatmentPayment("P10", "TC-002", 10);
        p.setProcessor(new ClientPayer("CARD"));
        p.process();
        assertThrows(ConstraintViolationException.class, p::process);
    }

    @Test
    @DisplayName("markPending() puts a declined payment on hold (BR23, BR24)")
    void markPendingAfterDecline() {
        Payment p = new TreatmentPayment("P11", "TC-004", 10);
        p.setProcessor(new ClientPayer("DECLINED"));
        p.process();
        p.markPending();
        assertEquals(Payment.PENDING, p.getStatus());
    }

    @Test
    @DisplayName("BR23 rejects markPending() on an approved payment")
    void markPendingOnlyAfterDecline() {
        Payment p = new TreatmentPayment("P12", "TC-002", 10);
        p.setProcessor(new ClientPayer("CARD"));
        p.process();
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class, p::markPending);
        assertEquals("BR23", e.getRuleId());
    }

    @Test
    @DisplayName("A null processor cannot be attached")
    void nullProcessorRejected() {
        Payment p = new TreatmentPayment("P13", "TC-002", 10);
        assertThrows(IllegalArgumentException.class, () -> p.setProcessor(null));
    }

    @Test
    @DisplayName("A new payment starts as PENDING with a valid state (BR20)")
    void newPaymentIsPending() {
        Payment p = new TreatmentPayment("P14", "TC-002", 10);
        assertEquals(Payment.PENDING, p.getStatus());
        assertTrue(p.isValidState());
    }

    @Test
    @DisplayName("BR20 rejects a negative payment amount")
    void negativeAmountRejected() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> new TreatmentPayment("P15", "TC-002", -5));
        assertEquals("BR20", e.getRuleId());
    }
}
