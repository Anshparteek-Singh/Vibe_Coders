package com.campus.loan.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** A request to borrow one piece of equipment and its lifecycle (State pattern context). */
public class Loan {
    private final String id;
    private final String borrowerId;
    private final String equipmentId;
    private final LocalDate requestedOn;
    private LoanState state;
    private LocalDate checkedOutOn;
    private LocalDate dueDate;
    private LocalDate returnedOn;
    private String rejectionReason;
    private BigDecimal lateFee = BigDecimal.ZERO;

    private Loan(String id, String borrowerId, String equipmentId, LocalDate requestedOn, LoanState state) {
        this.id = Objects.requireNonNull(id);
        this.borrowerId = Objects.requireNonNull(borrowerId);
        this.equipmentId = Objects.requireNonNull(equipmentId);
        this.requestedOn = Objects.requireNonNull(requestedOn);
        this.state = Objects.requireNonNull(state);
    }

    /** Creates a new loan request in the REQUESTED state. */
    public static Loan request(String borrowerId, String equipmentId, LocalDate today) {
        return new Loan(Ids.next("LN"), borrowerId, equipmentId, today, LoanStates.of(LoanStatus.REQUESTED));
    }

    /** Rebuilds a loan from stored data (used by repositories). */
    public static Loan restore(String id, String borrowerId, String equipmentId, LoanStatus status,
                               LocalDate requestedOn, LocalDate checkedOutOn, LocalDate dueDate,
                               LocalDate returnedOn, String rejectionReason, BigDecimal lateFee) {
        Loan loan = new Loan(id, borrowerId, equipmentId, requestedOn, LoanStates.of(status));
        loan.checkedOutOn = checkedOutOn;
        loan.dueDate = dueDate;
        loan.returnedOn = returnedOn;
        loan.rejectionReason = rejectionReason;
        loan.lateFee = lateFee == null ? BigDecimal.ZERO : lateFee;
        return loan;
    }

    // ---- behaviour delegated to the current state ----
    public void approve() { state.approve(this); }
    public void reject(String reason) { state.reject(this, reason); }
    public void checkOut(LocalDate today, int loanPeriodDays) { state.checkOut(this, today, loanPeriodDays); }
    public void returnEquipment(LocalDate today, BigDecimal lateFee) { state.returnEquipment(this, today, lateFee); }

    // ---- queries ----
    public LoanStatus getStatus() { return state.status(); }

    /** Open = still occupies the equipment or counts against the borrower's limit. */
    public boolean isOpen() {
        LoanStatus s = getStatus();
        return s == LoanStatus.REQUESTED || s == LoanStatus.APPROVED || s == LoanStatus.CHECKED_OUT;
    }

    public boolean isOverdueOn(LocalDate day) {
        return getStatus() == LoanStatus.CHECKED_OUT && dueDate != null && dueDate.isBefore(day);
    }

    /** Whole days past the due date (0 when on time or not yet checked out). */
    public long daysLateOn(LocalDate day) {
        if (dueDate == null) return 0;
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, day));
    }

    public String getId() { return id; }
    public String getBorrowerId() { return borrowerId; }
    public String getEquipmentId() { return equipmentId; }
    public LocalDate getRequestedOn() { return requestedOn; }
    public LocalDate getCheckedOutOn() { return checkedOutOn; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnedOn() { return returnedOn; }
    public String getRejectionReason() { return rejectionReason; }
    public BigDecimal getLateFee() { return lateFee; }

    // ---- package-private mutators used only by LoanState implementations ----
    void setState(LoanState next) { this.state = next; }
    void setCheckedOutOn(LocalDate d) { this.checkedOutOn = d; }
    void setDueDate(LocalDate d) { this.dueDate = d; }
    void setReturnedOn(LocalDate d) { this.returnedOn = d; }
    void setRejectionReason(String r) { this.rejectionReason = r; }
    void setLateFee(BigDecimal fee) { this.lateFee = fee == null ? BigDecimal.ZERO : fee; }

    @Override
    public String toString() { return id + " " + getStatus() + " borrower=" + borrowerId + " equipment=" + equipmentId; }
}
