package lhm.ocl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The list of business rules and the OCL statement that expresses each one. */
public final class OclRuleCatalogue {

    /** One business rule with its OCL statement. */
    public record Rule(String id, String kind, String contextName, String businessRule, String ocl) { }

    private static final Map<String, Rule> RULES = new LinkedHashMap<>();

    private static void add(String id, String kind, String ctx, String rule, String ocl) {
        RULES.put(id, new Rule(id, kind, ctx, rule, ocl));
    }

    static {
        add("BR01", "inv", "Person", "Every person has an ID and a name.",
            "context Person inv HasIdentity: self.personId.size() > 0 and self.name.size() > 0");
        add("BR02", "inv", "Person", "A person's email address must contain an @ sign.",
            "context Person inv ValidEmail: self.email.indexOf('@') > 0");
        add("BR03", "inv", "Service", "A service cannot have a negative base cost.",
            "context Service inv NonNegativeBaseCost: self.baseCost >= 0");
        add("BR04", "inv", "Consultation", "A consultation lasts for a positive number of minutes.",
            "context Consultation inv PositiveDuration: self.durationMinutes > 0");
        add("BR05", "inv", "Medicine", "At least one unit of a medicine is supplied.",
            "context Medicine inv PositiveQuantity: self.quantity > 0");
        add("BR06", "inv", "Operation", "A theatre fee cannot be negative.",
            "context Operation inv NonNegativeTheatreFee: self.theatreFee >= 0");
        add("BR07", "inv", "TreatmentCourse", "A course that has left the active state contains at least one service (multiplicity 1..*).",
            "context TreatmentCourse inv ServicesWhenStarted: self.status <> 'ACTIVE' implies self.services->size() >= 1");
        add("BR08", "pre", "TreatmentCourse::markComplete()", "Only an active course with at least one service can be completed.",
            "context TreatmentCourse::markComplete() pre CanComplete: self.status = 'ACTIVE' and self.services->notEmpty()");
        add("BR09", "post", "TreatmentCourse::markComplete()", "After completion the course is COMPLETE and has a completion date.",
            "context TreatmentCourse::markComplete() post Completed: self.status = 'COMPLETE' and not self.completionDate.oclIsUndefined()");
        add("BR10", "pre", "TreatmentCourse::addService(s)", "A service can only be added to an active course, and it must exist.",
            "context TreatmentCourse::addService(s : Service) pre CanAdd: not s.oclIsUndefined() and self.status = 'ACTIVE'");
        add("BR11", "post", "TreatmentCourse::addService(s)", "After adding, the service is in the course and the count has grown by one.",
            "context TreatmentCourse::addService(s : Service) post ServiceAdded: self.services->includes(s) and self.services->size() = self.services@pre->size() + 1");
        add("BR12", "post", "TreatmentCourse::calculateTotal()", "The course total is the sum of the costs of its services.",
            "context TreatmentCourse::calculateTotal() : Real post TotalIsSum: result = self.services->collect(s : Service | s.getCost())->sum()");
        add("BR13", "inv", "TreatmentCourse", "A completion date, when present, is not before the start date.",
            "context TreatmentCourse inv DatesInOrder: self.completionDate.oclIsUndefined() or self.completionDate >= self.startDate");
        add("BR14", "inv", "TreatmentCourse", "A course belongs to exactly one client and has exactly one contact practitioner (multiplicity 1 and 1).",
            "context TreatmentCourse inv HasClientAndPractitioner: not self.client.oclIsUndefined() and not self.practitioner.oclIsUndefined()");
        add("BR15", "inv", "Client", "A client cannot hold two policies with the same number.",
            "context Client inv UniquePolicies: self.policies->isUnique(p : InsurancePolicy | p.policyNumber)");
        add("BR16", "inv", "ExternalProvider", "An other-hospital charge cannot be negative.",
            "context ExternalProvider inv NonNegativeCharge: self.additionalCharge >= 0");
        add("BR17", "inv", "InsurancePolicy", "A surcharge rate is between 0 and 1 (0% to 100%).",
            "context InsurancePolicy inv SurchargeRange: self.surchargeRate >= 0 and self.surchargeRate <= 1");
        add("BR18", "pre", "InsurancePolicy::calculateSurcharge(cost)", "A surcharge is only calculated for a cost that is not negative.",
            "context InsurancePolicy::calculateSurcharge(cost : Real) : Real pre NonNegativeCost: cost >= 0");
        add("BR19", "post", "InsurancePolicy::calculateSurcharge(cost)", "The surcharge is the cost multiplied by the surcharge rate (rounded to the penny).",
            "context InsurancePolicy::calculateSurcharge(cost : Real) : Real post SurchargeIsRate: result = cost * self.surchargeRate");
        add("BR20", "inv", "Payment", "A payment is PENDING, APPROVED or DECLINED and its amount is not negative.",
            "context Payment inv ValidState: Set{'PENDING', 'APPROVED', 'DECLINED'}->includes(self.status) and self.amount >= 0");
        add("BR21", "pre", "Payment::process()", "A payment is processed only when it has a payer processor and is still PENDING.",
            "context Payment::process() pre ReadyToProcess: not self.processor.oclIsUndefined() and self.status = 'PENDING'");
        add("BR22", "post", "Payment::process()", "After processing, a payment is either APPROVED or DECLINED.",
            "context Payment::process() post Processed: self.status = 'APPROVED' or self.status = 'DECLINED'");
        add("BR23", "pre", "Payment::markPending()", "Only a declined payment can be put on hold.",
            "context Payment::markPending() pre WasDeclined: self.status = 'DECLINED'");
        add("BR24", "post", "Payment::markPending()", "A held payment is PENDING.",
            "context Payment::markPending() post OnHold: self.status = 'PENDING'");
        add("BR25", "pre", "ClientPayer::processPayment(amount, paymentId)", "A client payment must be for a positive amount.",
            "context ClientPayer::processPayment(amount : Real, paymentId : String) : Boolean pre PositiveAmount: amount > 0");
        add("BR26", "pre", "InsurerPayer::processPayment(amount, paymentId)", "An insurer pays only a positive amount and only under a valid policy.",
            "context InsurerPayer::processPayment(amount : Real, paymentId : String) : Boolean pre ValidPolicy: amount > 0 and self.policy.isValid()");
        add("BR27", "inv", "Invoice", "An invoice total cannot be negative.",
            "context Invoice inv NonNegativeTotal: self.totalAmount >= 0");
        add("BR28", "pre", "Invoice::generate()", "An invoice is generated only for a completed course.",
            "context Invoice::generate() pre CourseComplete: self.course.status = 'COMPLETE'");
        add("BR29", "post", "Invoice::generate()", "The invoice total equals the final cost of the course.",
            "context Invoice::generate() post TotalMatchesFinalCost: self.totalAmount = self.course.finalCost");
        add("BR30", "post", "Invoice::getBalance()", "The balance is the total minus an approved payment (if any).",
            "context Invoice::getBalance() : Real post BalanceCorrect: result = self.totalAmount - (if self.payment.oclIsUndefined() or self.payment.status <> 'APPROVED' then 0 else self.payment.amount endif)");
        add("BR31", "pre", "PaymentSystem::startPayment(courseId)", "A payment can start only for an active course that has at least one service.",
            "context PaymentSystem::startPayment(courseId : String) : Payment pre CourseReady: self.courses->exists(c : TreatmentCourse | c.courseId = courseId and c.status = 'ACTIVE' and c.services->notEmpty())");
        add("BR32", "post", "PaymentSystem::startPayment(courseId)", "An approved payment leaves the invoice with a zero balance and the course PAID.",
            "context PaymentSystem::startPayment(courseId : String) : Payment post ApprovedMeansPaid: result.status = 'APPROVED' implies (self.invoiceFor(courseId).getBalance() = 0 and self.courseOf(courseId).status = 'PAID')");
        add("BR33", "pre", "PaymentSystem::applyRestartFee(courseId)", "The restart fee applies only to a restarted treatment.",
            "context PaymentSystem::applyRestartFee(courseId : String) : Real pre IsRestart: self.courseOf(courseId).isRestart");
        add("BR34", "post", "PaymentSystem::applyRestartFee(courseId)", "The restart fee is the fixed LHM restart fee.",
            "context PaymentSystem::applyRestartFee(courseId : String) : Real post FixedFee: result = PaymentSystem::RESTART_FEE");
        add("BR35", "post", "PaymentSystem::addOtherHospitalCharges(courseId)", "Other-hospital charges are the sum of the charges of the providers used.",
            "context PaymentSystem::addOtherHospitalCharges(courseId : String) : Real post SumOfCharges: result = self.courseOf(courseId).externalProviders->collect(p : ExternalProvider | p.additionalCharge)->sum()");
        add("BR36", "pre", "PaymentSystem::applyInsuranceSurcharge(courseId, policyNumber)", "A surcharge is applied only under a valid policy held by the client.",
            "context PaymentSystem::applyInsuranceSurcharge(courseId : String, policyNumber : String) : Real pre PolicyIsValid: self.courseOf(courseId).client.policies->exists(p : InsurancePolicy | p.policyNumber = policyNumber and p.isValid())");
        add("BR37", "inv", "Notification", "Every notification has a recipient.",
            "context Notification inv HasRecipient: not self.recipient.oclIsUndefined()");
        add("BR38", "post", "PaymentSystem::sendPaymentNotification(courseId)", "Each payment notification round sends two notifications (client and practitioner).",
            "context PaymentSystem::sendPaymentNotification(courseId : String) post TwoSent: self.notifications->size() = self.notifications@pre->size() + 2");
        add("BR39", "inv", "Client", "Every course in a client's history belongs to that client.",
            "context Client inv OwnCourses: self.courses->forAll(c : TreatmentCourse | c.client = self)");
    }

    private OclRuleCatalogue() { }

    public static Rule get(String id) {
        Rule r = RULES.get(id);
        if (r == null) throw new IllegalArgumentException("Unknown rule " + id);
        return r;
    }

    public static List<Rule> all() {
        return Collections.unmodifiableList(new ArrayList<>(RULES.values()));
    }
}
