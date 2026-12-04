package com.campus.loan.domain;

/** Loan has been requested and awaits a decision. */
class RequestedState extends AbstractLoanState {
    @Override public LoanStatus status() { return LoanStatus.REQUESTED; }

    @Override public void approve(Loan loan) { loan.setState(LoanStates.of(LoanStatus.APPROVED)); }

    @Override public void reject(Loan loan, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new BusinessRuleException("A rejection reason is required");
        }
        loan.setRejectionReason(reason.trim());
        loan.setState(LoanStates.of(LoanStatus.REJECTED));
    }
}
