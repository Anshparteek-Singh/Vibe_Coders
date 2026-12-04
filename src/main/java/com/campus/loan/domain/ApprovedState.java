package com.campus.loan.domain;

import java.time.LocalDate;

/** Loan approved; equipment has not yet been handed over. */
class ApprovedState extends AbstractLoanState {
    @Override public LoanStatus status() { return LoanStatus.APPROVED; }

    @Override public void checkOut(Loan loan, LocalDate today, int loanPeriodDays) {
        loan.setCheckedOutOn(today);
        loan.setDueDate(today.plusDays(loanPeriodDays));
        loan.setState(LoanStates.of(LoanStatus.CHECKED_OUT));
    }
}
