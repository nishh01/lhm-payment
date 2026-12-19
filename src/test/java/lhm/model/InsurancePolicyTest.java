package lhm.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import lhm.demo.SeedData;
import lhm.ocl.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests of InsurancePolicy and Insurer (BR15, BR17, BR18, BR19). */
class InsurancePolicyTest {
    private SeedData data;

    @BeforeEach
    void setUp() { data = new SeedData(); }

    @Test
    @DisplayName("The surcharge is the cost times the surcharge rate, rounded to the penny (BR19)")
    void surchargeIsRate() {
        InsurancePolicy policy = data.sara.findPolicy("POL-1001").orElseThrow();
        assertEquals(177.30, policy.calculateSurcharge(1773.00), 0.001);
        assertEquals(0.00, policy.calculateSurcharge(0), 0.001);
    }

    @Test
    @DisplayName("BR18 rejects a negative cost")
    void negativeCostRejected() {
        InsurancePolicy policy = data.sara.findPolicy("POL-1001").orElseThrow();
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> policy.calculateSurcharge(-1));
        assertEquals("BR18", e.getRuleId());
    }

    @Test
    @DisplayName("BR17 rejects a surcharge rate above 100%")
    void rateAboveOneRejected() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> new InsurancePolicy("P", 1.5, data.insurer));
        assertEquals("BR17", e.getRuleId());
    }

    @Test
    @DisplayName("BR17 rejects a negative surcharge rate")
    void negativeRateRejected() {
        assertThrows(ConstraintViolationException.class, () -> new InsurancePolicy("P", -0.1, data.insurer));
    }

    @Test
    @DisplayName("A policy registered with the insurer is valid")
    void registeredPolicyIsValid() {
        assertTrue(data.sara.findPolicy("POL-1001").orElseThrow().isValid());
    }

    @Test
    @DisplayName("A policy the insurer does not know is not valid")
    void unregisteredPolicyIsInvalid() {
        assertFalse(data.lina.findPolicy("POL-9999").orElseThrow().isValid());
    }

    @Test
    @DisplayName("BR15 rejects a second policy with the same number")
    void duplicatePolicyRejected() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> data.sara.addPolicy(new InsurancePolicy("POL-1001", 0.05, data.insurer)));
        assertEquals("BR15", e.getRuleId());
        assertEquals(1, data.sara.getPolicies().size());
    }

    @Test
    @DisplayName("findPolicy() returns nothing for a policy the client does not hold")
    void unknownPolicyNotFound() {
        assertTrue(data.sara.findPolicy("POL-0000").isEmpty());
    }
}
