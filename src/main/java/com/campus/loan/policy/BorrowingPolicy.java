package com.campus.loan.policy;

import java.math.BigDecimal;

/**
 * Strategy pattern: the rules that differ per borrower type (limits, loan period,
 * late-fee algorithm) are hidden behind one interface so LoanService contains no
 * type-specific conditional logic.
 */
public interface BorrowingPolicy {
    String name();
    int maxActiveLoans();
    int loanPeriodDays();
    /** Fee (2 decimal places, never negative) for returning {@code daysLate} days after the due date. */
    BigDecimal calculateLateFee(long daysLate);
}
