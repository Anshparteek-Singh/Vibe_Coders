package com.campus.loan.domain;

/** Terminal state: request was rejected. */
class RejectedState extends AbstractLoanState {
    @Override public LoanStatus status() { return LoanStatus.REJECTED; }
}
