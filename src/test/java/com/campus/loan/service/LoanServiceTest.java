package com.campus.loan.service;

import com.campus.loan.domain.*;
import com.campus.loan.policy.BorrowingPolicyRegistry;
import com.campus.loan.repository.memory.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

/** Business-rule tests for the loan workflows (UC-01, UC-02, UC-03). Uses in-memory repositories only. */
class LoanServiceTest {
    private InMemoryLoanRepository loans;
    private InMemoryEquipmentRepository equipment;
    private InMemoryBorrowerRepository borrowers;
    private AdjustableClock clock;
    private LoanService service;

    private Borrower student, faculty;
    private Equipment laptop, camera, projector;

    @BeforeEach
    void setUp() {
        loans = new InMemoryLoanRepository();
        equipment = new InMemoryEquipmentRepository();
        borrowers = new InMemoryBorrowerRepository();
        clock = new AdjustableClock(Clock.fixed(Instant.parse("2026-11-02T10:00:00Z"), ZoneOffset.UTC));
        service = new LoanService(loans, equipment, borrowers, new BorrowingPolicyRegistry(),
                new EquipmentAvailability(loans), clock);

        student = new Borrower("BR-S", "Alice", "a@x.ca", BorrowerType.STUDENT);
        faculty = new Borrower("BR-F", "Dr. Brown", "b@x.ca", BorrowerType.FACULTY);
        borrowers.save(student);
        borrowers.save(faculty);
        laptop = new Equipment("EQ-1", "Laptop", "Laptop", EquipmentStatus.AVAILABLE);
        camera = new Equipment("EQ-2", "Camera", "Camera", EquipmentStatus.AVAILABLE);
        projector = new Equipment("EQ-3", "Projector", "Projector", EquipmentStatus.AVAILABLE);
        equipment.save(laptop);
        equipment.save(camera);
        equipment.save(projector);
    }

    private Loan checkedOut(String borrowerId, String equipmentId) {
        Loan l = service.requestLoan(borrowerId, equipmentId);
        service.approve(l.getId());
        return service.checkOut(l.getId());
    }

    // ---------- Behaviour 1: loan request eligibility ----------
    @Test @DisplayName("Eligible borrower can request available equipment")
    void requestCreatesRequestedLoan() {
        Loan loan = service.requestLoan("BR-S", "EQ-1");
        assertEquals(LoanStatus.REQUESTED, loan.getStatus());
        assertTrue(loans.findById(loan.getId()).isPresent());
    }

    @Test @DisplayName("Request rejected when equipment already has an open request")
    void requestRejectedWhenEquipmentAlreadyClaimed() {
        service.requestLoan("BR-S", "EQ-1");
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.requestLoan("BR-F", "EQ-1"));
        assertTrue(ex.getMessage().contains("not available"));
    }

    @Test @DisplayName("Request rejected when equipment is in maintenance")
    void requestRejectedWhenInMaintenance() {
        equipment.save(new Equipment("EQ-9", "Broken", "Laptop", EquipmentStatus.MAINTENANCE));
        assertThrows(BusinessRuleException.class, () -> service.requestLoan("BR-S", "EQ-9"));
    }

    @Test @DisplayName("Student cannot exceed the 2 active loan limit; faculty limit is higher")
    void requestRejectedWhenLimitReached() {
        service.requestLoan("BR-S", "EQ-1");
        service.requestLoan("BR-S", "EQ-2");
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.requestLoan("BR-S", "EQ-3"));
        assertTrue(ex.getMessage().contains("at most 2"));
        assertDoesNotThrow(() -> service.requestLoan("BR-F", "EQ-3"));
    }

    @Test @DisplayName("Borrower with an overdue loan cannot request more equipment")
    void requestRejectedWhenBorrowerHasOverdueLoan() {
        checkedOut("BR-S", "EQ-1");
        clock.advanceDays(8); // student period is 7 days -> overdue by 1 day
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.requestLoan("BR-S", "EQ-2"));
        assertTrue(ex.getMessage().contains("overdue"));
        assertEquals(1, service.overdueLoans().size());
    }

    @Test @DisplayName("Unknown borrower or equipment is rejected")
    void requestRejectedForUnknownIds() {
        assertThrows(BusinessRuleException.class, () -> service.requestLoan("NOPE", "EQ-1"));
        assertThrows(BusinessRuleException.class, () -> service.requestLoan("BR-S", "NOPE"));
    }

    // ---------- Behaviour 2: approve / reject decision and lifecycle ----------
    @Test @DisplayName("Reject requires a reason and frees the equipment for others")
    void rejectNeedsReasonAndReleasesEquipment() {
        Loan loan = service.requestLoan("BR-S", "EQ-1");
        assertThrows(BusinessRuleException.class, () -> service.reject(loan.getId(), " "));
        assertEquals(LoanStatus.REQUESTED, loans.findById(loan.getId()).get().getStatus());

        service.reject(loan.getId(), "Needed for a class demo");
        assertEquals(LoanStatus.REJECTED, loans.findById(loan.getId()).get().getStatus());
        assertDoesNotThrow(() -> service.requestLoan("BR-F", "EQ-1"));
    }

    @Test @DisplayName("Check-out is impossible before approval")
    void checkOutBeforeApprovalIsRejected() {
        Loan loan = service.requestLoan("BR-S", "EQ-1");
        assertThrows(InvalidLoanTransitionException.class, () -> service.checkOut(loan.getId()));
        assertEquals(EquipmentStatus.AVAILABLE, equipment.findById("EQ-1").get().getStatus());
    }

    @Test @DisplayName("A loan cannot be approved twice")
    void cannotApproveTwice() {
        Loan loan = service.requestLoan("BR-S", "EQ-1");
        service.approve(loan.getId());
        assertThrows(InvalidLoanTransitionException.class, () -> service.approve(loan.getId()));
    }

    // ---------- Behaviour 3: check-out / return change equipment state ----------
    @Test @DisplayName("Check-out sets due date from the policy and marks equipment ON_LOAN")
    void checkOutSetsDueDateAndEquipmentState() {
        Loan loan = checkedOut("BR-S", "EQ-1");
        assertEquals(LoanStatus.CHECKED_OUT, loan.getStatus());
        assertEquals(LocalDate.of(2026, 11, 9), loan.getDueDate());
        assertEquals(EquipmentStatus.ON_LOAN, equipment.findById("EQ-1").get().getStatus());

        Loan facultyLoan = checkedOut("BR-F", "EQ-2");
        assertEquals(LocalDate.of(2026, 12, 2), facultyLoan.getDueDate()); // 30 days
    }

    @Test @DisplayName("On-time return has no fee and releases the equipment")
    void onTimeReturnReleasesEquipment() {
        Loan loan = checkedOut("BR-S", "EQ-1");
        clock.advanceDays(7);
        Loan returned = service.returnEquipment(loan.getId(), false);
        assertEquals(LoanStatus.RETURNED, returned.getStatus());
        assertEquals(0, returned.getLateFee().compareTo(BigDecimal.ZERO));
        assertEquals(EquipmentStatus.AVAILABLE, equipment.findById("EQ-1").get().getStatus());
    }

    @Test @DisplayName("Damaged return moves equipment to MAINTENANCE so it cannot be requested")
    void damagedReturnSendsEquipmentToMaintenance() {
        Loan loan = checkedOut("BR-S", "EQ-1");
        service.returnEquipment(loan.getId(), true);
        assertEquals(EquipmentStatus.MAINTENANCE, equipment.findById("EQ-1").get().getStatus());
        assertThrows(BusinessRuleException.class, () -> service.requestLoan("BR-F", "EQ-1"));
    }

    @Test @DisplayName("A returned loan cannot be returned again")
    void cannotReturnTwice() {
        Loan loan = checkedOut("BR-S", "EQ-1");
        service.returnEquipment(loan.getId(), false);
        assertThrows(InvalidLoanTransitionException.class, () -> service.returnEquipment(loan.getId(), false));
    }

    // ---------- Behaviour 4: late fee depends on borrower type (Strategy) ----------
    @Test @DisplayName("Student late return is charged $1.00 per day")
    void studentLateFee() {
        Loan loan = checkedOut("BR-S", "EQ-1");
        clock.advanceDays(10); // due after 7 days -> 3 days late
        Loan returned = service.returnEquipment(loan.getId(), false);
        assertEquals(new BigDecimal("3.00"), returned.getLateFee());
    }

    @Test @DisplayName("Faculty late return gets a 3-day grace period")
    void facultyGracePeriod() {
        Loan inGrace = checkedOut("BR-F", "EQ-1");
        clock.advanceDays(32); // 2 days late -> inside grace
        assertEquals(0, service.returnEquipment(inGrace.getId(), false).getLateFee().compareTo(BigDecimal.ZERO));

        Loan beyond = checkedOut("BR-F", "EQ-2");
        clock.advanceDays(35); // 5 days late -> 2 chargeable days
        assertEquals(new BigDecimal("1.00"), service.returnEquipment(beyond.getId(), false).getLateFee());
    }

    // ---------- Supporting queries ----------
    @Test @DisplayName("History lists a borrower's loans; unknown borrower is rejected")
    void historyListsLoans() {
        service.requestLoan("BR-S", "EQ-1");
        service.requestLoan("BR-S", "EQ-2");
        assertEquals(2, service.history("BR-S").size());
        assertThrows(BusinessRuleException.class, () -> service.history("NOPE"));
    }
}
