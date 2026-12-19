package lhm.payment;

import java.time.LocalDate;
import lhm.model.Money;
import lhm.model.TreatmentCourse;
import lhm.ocl.Ocl;

/** The bill issued for a completed treatment course. */
public class Invoice {
    private final String invoiceNumber;
    private final TreatmentCourse course;
    private LocalDate issueDate;
    private double totalAmount;
    private Payment payment;

    public Invoice(String invoiceNumber, TreatmentCourse course) {
        this.invoiceNumber = invoiceNumber;
        this.course = course;
    }

    /** Creates the bill for the final cost of the course. */
    public void generate() {
        Ocl.pre(TreatmentCourse.COMPLETE.equals(course.getStatus()), "BR28");
        this.issueDate = LocalDate.now();
        this.totalAmount = course.getFinalCost();
        Ocl.post(totalAmount == course.getFinalCost(), "BR29");
        Ocl.inv(totalAmount >= 0, "BR27");
    }

    public void setPayment(Payment payment) { this.payment = payment; }

    /** What is still unpaid: the total minus an approved payment. */
    public double getBalance() {
        double paid = (payment != null && Payment.APPROVED.equals(payment.getStatus())) ? payment.getAmount() : 0;
        double result = Money.round2(totalAmount - paid);
        Ocl.post(Math.abs(result - (totalAmount - paid)) < 0.005 + 1e-9, "BR30");
        return result;
    }

    public String getInvoiceNumber() { return invoiceNumber; }
    public TreatmentCourse getCourse() { return course; }
    public LocalDate getIssueDate() { return issueDate; }
    public double getTotalAmount() { return totalAmount; }
    public Payment getPayment() { return payment; }
}
