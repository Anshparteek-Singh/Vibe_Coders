package com.campus.loan.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Equipment is with the borrower. */
class CheckedOutState extends AbstractLoanState {
    @Override public LoanStatus status() { return LoanStatus.CHECKED_OUT; }

    @Override public void returnEquipment(Loan loan, LocalDate today, BigDecimal lateFee) {
        loan.setReturnedOn(today);
        loan.setLateFee(lateFee);
        loan.setState(LoanStates.of(LoanStatus.RETURNED));
    }
}
