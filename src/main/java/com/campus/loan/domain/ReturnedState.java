package com.campus.loan.domain;

/** Terminal state: equipment came back. */
class ReturnedState extends AbstractLoanState {
    @Override public LoanStatus status() { return LoanStatus.RETURNED; }
}
