package lhm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The contact practitioner, surgeon or consultant who runs a treatment course. */
public class Practitioner extends Person {
    private final String specialty;
    private final List<TreatmentCourse> courses = new ArrayList<>();

    public Practitioner(String personId, String name, String email, String phone, String specialty) {
        super(personId, name, email, phone);
        this.specialty = specialty;
    }

    void assign(TreatmentCourse course) { courses.add(course); }

    /** Estimate shown to the client at the start: the total of the services in the course. */
    public double estimateCost(String courseId) {
        return courses.stream()
                .filter(c -> c.getCourseId().equals(courseId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Course " + courseId + " is not assigned to " + getName()))
                .calculateTotal();
    }

    public String getSpecialty() { return specialty; }
    public List<TreatmentCourse> getCourses() { return Collections.unmodifiableList(courses); }
}
