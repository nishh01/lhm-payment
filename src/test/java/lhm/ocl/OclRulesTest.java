package lhm.ocl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import lhm.demo.SeedData;
import lhm.validation.OclChecker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests of the OCL support code: the rule catalogue, the helpers and the validator. */
class OclRulesTest {

    @Test
    @DisplayName("The catalogue holds 39 rules with unique IDs")
    void catalogueHasUniqueRules() {
        Set<String> ids = new HashSet<>();
        for (OclRuleCatalogue.Rule r : OclRuleCatalogue.all()) ids.add(r.id());
        assertEquals(39, OclRuleCatalogue.all().size());
        assertEquals(39, ids.size());
    }

    @Test
    @DisplayName("Every rule has a business rule text and an OCL statement that starts with 'context'")
    void everyRuleIsWellFormed() {
        for (OclRuleCatalogue.Rule r : OclRuleCatalogue.all()) {
            assertTrue(r.businessRule().length() > 10, r.id());
            assertTrue(r.ocl().startsWith("context "), r.id());
            assertTrue(Set.of("inv", "pre", "post").contains(r.kind()), r.id());
            assertTrue(r.ocl().contains(" " + r.kind() + " "), r.id() + " kind appears in the OCL text");
        }
    }

    @Test
    @DisplayName("A violated invariant carries its kind, rule ID and OCL text")
    void violationCarriesDetails() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class, () -> Ocl.inv(false, "BR03"));
        assertEquals("Invariant", e.getKind());
        assertEquals("BR03", e.getRuleId());
        assertTrue(e.getMessage().contains("self.baseCost >= 0"));
    }

    @Test
    @DisplayName("Preconditions and postconditions are reported with the right kind")
    void preAndPostKinds() {
        assertEquals("Precondition", assertThrows(ConstraintViolationException.class, () -> Ocl.pre(false, "BR08")).getKind());
        assertEquals("Postcondition", assertThrows(ConstraintViolationException.class, () -> Ocl.post(false, "BR09")).getKind());
    }

    @Test
    @DisplayName("A condition that holds does not throw")
    void trueConditionPasses() {
        Ocl.inv(true, "BR01");
        Ocl.pre(true, "BR08");
        Ocl.post(true, "BR09");
    }

    @Test
    @DisplayName("An unknown rule ID is rejected")
    void unknownRule() {
        assertThrows(IllegalArgumentException.class, () -> OclRuleCatalogue.get("BR99"));
    }

    @Test
    @DisplayName("The validator reports no problem for the seeded data")
    void validatorAcceptsSeedData() {
        assertTrue(OclChecker.validate(new SeedData().system).isEmpty());
    }
}
