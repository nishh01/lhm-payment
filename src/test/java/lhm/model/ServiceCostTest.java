package lhm.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import lhm.ocl.ConstraintViolationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests of the polymorphic getCost() of the Service hierarchy and its invariants (BR03 to BR06). */
class ServiceCostTest {

    @Test
    @DisplayName("Consultation cost scales with the number of 30 minute slots")
    void consultationCostScalesWithDuration() {
        assertEquals(90.00, new Consultation("S1", "Check-up", 60.00, 45).getCost(), 0.001);
        assertEquals(60.00, new Consultation("S2", "Check-up", 60.00, 30).getCost(), 0.001);
    }

    @Test
    @DisplayName("Operation cost is the base cost plus the theatre fee")
    void operationAddsTheatreFee() {
        assertEquals(1500.00, new Operation("S3", "Surgery", 1200.00, 300.00).getCost(), 0.001);
    }

    @Test
    @DisplayName("Medicine cost is the unit cost times the quantity")
    void medicineMultipliesByQuantity() {
        assertEquals(63.00, new Medicine("S4", "Antibiotic", "tablet", "500 mg", 4.50, 14).getCost(), 0.001);
    }

    @Test
    @DisplayName("A Service reference calls the right getCost() (polymorphism)")
    void polymorphicCalls() {
        Service a = new Consultation("S1", "c", 60.00, 30);
        Service b = new Operation("S2", "o", 100.00, 50.00);
        Service c = new Medicine("S3", "m", "tablet", "10 mg", 2.00, 5);
        assertEquals(60.00 + 150.00 + 10.00, a.getCost() + b.getCost() + c.getCost(), 0.001);
    }

    @Test
    @DisplayName("BR03 rejects a negative base cost")
    void negativeBaseCostRejected() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> new Operation("S", "bad", -1.00, 0));
        assertEquals("BR03", e.getRuleId());
    }

    @Test
    @DisplayName("BR04 rejects a consultation of zero minutes")
    void zeroDurationRejected() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> new Consultation("S", "bad", 10, 0));
        assertEquals("BR04", e.getRuleId());
    }

    @Test
    @DisplayName("BR05 rejects a medicine quantity of zero")
    void zeroQuantityRejected() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> new Medicine("S", "bad", "tablet", "1 mg", 1.0, 0));
        assertEquals("BR05", e.getRuleId());
    }

    @Test
    @DisplayName("BR06 rejects a negative theatre fee")
    void negativeTheatreFeeRejected() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> new Operation("S", "bad", 10, -5));
        assertEquals("BR06", e.getRuleId());
    }

    @Test
    @DisplayName("BR16 rejects a negative other-hospital charge")
    void negativeProviderChargeRejected() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> new ExternalProvider("EP", "Clinic", -10));
        assertEquals("BR16", e.getRuleId());
    }
}
