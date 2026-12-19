package lhm.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import lhm.demo.SeedData;
import lhm.model.TreatmentCourse;
import lhm.ocl.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests of Invoice (BR27 to BR30). */
class InvoiceTest {
    private SeedData data;
    private TreatmentCourse course;

    @BeforeEach
    void setUp() {
        data = new SeedData();
        course = data.tc2;
        course.markComplete();
        course.setFinalCost(114.00);
    }

    @Test
    @DisplayName("BR28 rejects generating an invoice for a course that is still active")
    void needsCompleteCourse() {
        Invoice invoice = new Invoice("INV-X", data.tc1);
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class, invoice::generate);
        assertEquals("BR28", e.getRuleId());
    }

    @Test
    @DisplayName("generate() copies the final cost and sets the issue date (BR29)")
    void generateCopiesFinalCost() {
        Invoice invoice = new Invoice("INV-1", course);
        invoice.generate();
        assertEquals(114.00, invoice.getTotalAmount(), 0.001);
        assertNotNull(invoice.getIssueDate());
    }

    @Test
    @DisplayName("Without a payment the balance equals the total (BR30)")
    void balanceWithoutPayment() {
        Invoice invoice = new Invoice("INV-2", course);
        invoice.generate();
        assertEquals(114.00, invoice.getBalance(), 0.001);
    }

    @Test
    @DisplayName("An approved payment brings the balance to zero (BR30)")
    void balanceAfterApprovedPayment() {
        Invoice invoice = new Invoice("INV-3", course);
        invoice.generate();
        Payment p = new TreatmentPayment("P1", "TC-002", 114.00);
        p.setProcessor(new ClientPayer("CARD"));
        p.process();
        invoice.setPayment(p);
        assertEquals(0.00, invoice.getBalance(), 0.001);
    }

    @Test
    @DisplayName("A declined payment leaves the balance unpaid (BR30)")
    void balanceAfterDeclinedPayment() {
        Invoice invoice = new Invoice("INV-4", course);
        invoice.generate();
        Payment p = new TreatmentPayment("P2", "TC-002", 114.00);
        p.setProcessor(new ClientPayer("DECLINED"));
        p.process();
        invoice.setPayment(p);
        assertEquals(114.00, invoice.getBalance(), 0.001);
    }
}
