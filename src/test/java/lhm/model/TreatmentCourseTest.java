package lhm.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import lhm.demo.SeedData;
import lhm.ocl.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests of TreatmentCourse: composition of services, total, completion (BR07 to BR14, BR39). */
class TreatmentCourseTest {
    private SeedData data;

    @BeforeEach
    void setUp() { data = new SeedData(); }

    private TreatmentCourse emptyCourse() {
        return new TreatmentCourse("TC-X", LocalDate.now(), 0, false, data.james, data.daniel);
    }

    @Test
    @DisplayName("calculateTotal() adds up every service (BR12)")
    void totalOfSeededCourse() {
        assertEquals(1623.00, data.tc1.calculateTotal(), 0.001);
        assertEquals(114.00, data.tc2.calculateTotal(), 0.001);
    }

    @Test
    @DisplayName("addService() grows the course by exactly one service (BR11)")
    void addServiceGrowsCourse() {
        TreatmentCourse course = emptyCourse();
        course.addService(new Consultation("S1", "c", 60, 30));
        assertEquals(1, course.getServices().size());
        course.addService(new Medicine("S2", "m", "tablet", "5 mg", 1.0, 2));
        assertEquals(2, course.getServices().size());
    }

    @Test
    @DisplayName("BR10 rejects a null service")
    void nullServiceRejected() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> emptyCourse().addService(null));
        assertEquals("BR10", e.getRuleId());
    }

    @Test
    @DisplayName("BR10 rejects a new service once the course is complete")
    void cannotAddAfterComplete() {
        TreatmentCourse course = emptyCourse();
        course.addService(new Consultation("S1", "c", 60, 30));
        course.markComplete();
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> course.addService(new Consultation("S2", "c", 60, 30)));
        assertEquals("BR10", e.getRuleId());
    }

    @Test
    @DisplayName("BR08 rejects completing a course that has no services")
    void cannotCompleteEmptyCourse() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> emptyCourse().markComplete());
        assertEquals("BR08", e.getRuleId());
    }

    @Test
    @DisplayName("markComplete() sets the status and the completion date (BR09, BR13)")
    void markCompleteSetsStatusAndDate() {
        data.tc2.markComplete();
        assertEquals(TreatmentCourse.COMPLETE, data.tc2.getStatus());
        assertNotNull(data.tc2.getCompletionDate());
        assertTrue(!data.tc2.getCompletionDate().isBefore(data.tc2.getStartDate()));
    }

    @Test
    @DisplayName("BR08 rejects completing a course twice")
    void cannotCompleteTwice() {
        data.tc2.markComplete();
        assertThrows(ConstraintViolationException.class, () -> data.tc2.markComplete());
    }

    @Test
    @DisplayName("BR14 rejects a course without a client")
    void courseNeedsClient() {
        ConstraintViolationException e = assertThrows(ConstraintViolationException.class,
                () -> new TreatmentCourse("TC-Z", LocalDate.now(), 0, false, null, data.daniel));
        assertEquals("BR14", e.getRuleId());
    }

    @Test
    @DisplayName("A new course appears in the client history (BR39) and with its practitioner")
    void courseRegisteredWithClientAndPractitioner() {
        TreatmentCourse course = emptyCourse();
        assertTrue(data.james.getHistory().contains(course));
        assertTrue(data.daniel.getCourses().contains(course));
    }

    @Test
    @DisplayName("The practitioner's estimate is the total of the services")
    void practitionerEstimate() {
        assertEquals(1623.00, data.amira.estimateCost("TC-001"), 0.001);
    }

    @Test
    @DisplayName("A practitioner cannot estimate a course that is not assigned to them")
    void estimateForUnassignedCourse() {
        assertThrows(IllegalArgumentException.class, () -> data.daniel.estimateCost("TC-001"));
    }
}
