package com.campus.loan.service;

import com.campus.loan.domain.*;
import com.campus.loan.policy.BorrowingPolicy;
import com.campus.loan.policy.BorrowingPolicyRegistry;
import com.campus.loan.repository.BorrowerRepository;
import com.campus.loan.repository.EquipmentRepository;
import com.campus.loan.repository.LoanRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Application service orchestrating the loan workflows and enforcing business rules. */
public class LoanService {
    private final LoanRepository loans;
    private final EquipmentRepository equipment;
    private final BorrowerRepository borrowers;
    private final BorrowingPolicyRegistry policies;
    private final EquipmentAvailability availability;
    private final Clock clock;

    public LoanService(LoanRepository loans, EquipmentRepository equipment, BorrowerRepository borrowers,
                       BorrowingPolicyRegistry policies, EquipmentAvailability availability, Clock clock) {
        this.loans = loans;
        this.equipment = equipment;
        this.borrowers = borrowers;
        this.policies = policies;
        this.availability = availability;
        this.clock = clock;
    }

    /** UC-01: request a loan after checking availability, overdue loans and the borrower's loan limit. */
    public Loan requestLoan(String borrowerId, String equipmentId) {
        Borrower borrower = findBorrower(borrowerId);
        Equipment item = findEquipment(equipmentId);
        LocalDate today = today();

        if (!availability.isAvailable(item)) {
            throw new BusinessRuleException("Equipment " + item.getId()
                    + " is not available (on loan, already requested, or in maintenance)");
        }
        List<Loan> existing = loans.findByBorrowerId(borrowerId);
        if (existing.stream().anyMatch(l -> l.isOverdueOn(today))) {
            throw new BusinessRuleException("Borrower " + borrowerId + " has an overdue loan and cannot borrow");
        }
        BorrowingPolicy policy = policies.forType(borrower.getType());
        long open = existing.stream().filter(Loan::isOpen).count();
        if (open >= policy.maxActiveLoans()) {
            throw new BusinessRuleException(policy.name() + " borrowers may have at most "
                    + policy.maxActiveLoans() + " active loans");
        }
        Loan loan = Loan.request(borrowerId, equipmentId, today);
        loans.save(loan);
        return loan;
    }

    /** UC-02 (approve branch). */
    public Loan approve(String loanId) {
        Loan loan = findLoan(loanId);
        loan.approve();
        loans.save(loan);
        return loan;
    }

    /** UC-02 (reject branch): a reason is mandatory. */
    public Loan reject(String loanId, String reason) {
        Loan loan = findLoan(loanId);
        loan.reject(reason);
        loans.save(loan);
        return loan;
    }

    /** Hand the equipment over: sets the due date from the borrower's policy and marks equipment ON_LOAN. */
    public Loan checkOut(String loanId) {
        Loan loan = findLoan(loanId);
        Borrower borrower = findBorrower(loan.getBorrowerId());
        Equipment item = findEquipment(loan.getEquipmentId());
        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new InvalidLoanTransitionException("check out", loan.getStatus());
        }
        if (!item.isAvailable()) {
            throw new BusinessRuleException("Equipment " + item.getId() + " is not available (status "
                    + item.getStatus() + ")");
        }
        loan.checkOut(today(), policies.forType(borrower.getType()).loanPeriodDays());
        item.markOnLoan();
        loans.save(loan);
        equipment.save(item);
        return loan;
    }

    /** UC-03: return equipment, apply the late fee strategy, and release or quarantine the item. */
    public Loan returnEquipment(String loanId, boolean damaged) {
        Loan loan = findLoan(loanId);
        if (loan.getStatus() != LoanStatus.CHECKED_OUT) {
            throw new InvalidLoanTransitionException("return", loan.getStatus());
        }
        Borrower borrower = findBorrower(loan.getBorrowerId());
        Equipment item = findEquipment(loan.getEquipmentId());
        LocalDate today = today();

        BigDecimal fee = policies.forType(borrower.getType()).calculateLateFee(loan.daysLateOn(today));
        loan.returnEquipment(today, fee);
        if (damaged) item.sendToMaintenance(); else item.markAvailable();
        loans.save(loan);
        equipment.save(item);
        return loan;
    }

    public List<Loan> history(String borrowerId) {
        findBorrower(borrowerId);
        return loans.findByBorrowerId(borrowerId).stream()
                .sorted(Comparator.comparing(Loan::getRequestedOn)).collect(Collectors.toList());
    }

    public List<Loan> pendingRequests() { return loans.findByStatus(LoanStatus.REQUESTED); }

    public List<Loan> approvedAwaitingPickup() { return loans.findByStatus(LoanStatus.APPROVED); }

    public List<Loan> overdueLoans() {
        LocalDate today = today();
        return loans.findByStatus(LoanStatus.CHECKED_OUT).stream()
                .filter(l -> l.isOverdueOn(today)).collect(Collectors.toList());
    }

    private LocalDate today() { return LocalDate.now(clock); }

    private Borrower findBorrower(String id) {
        return borrowers.findById(id).orElseThrow(() -> new BusinessRuleException("Borrower not found: " + id));
    }

    private Equipment findEquipment(String id) {
        return equipment.findById(id).orElseThrow(() -> new BusinessRuleException("Equipment not found: " + id));
    }

    private Loan findLoan(String id) {
        return loans.findById(id).orElseThrow(() -> new BusinessRuleException("Loan not found: " + id));
    }
}
