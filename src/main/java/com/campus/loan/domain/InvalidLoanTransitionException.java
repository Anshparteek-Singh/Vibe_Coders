package com.campus.loan.domain;

/** Thrown when an operation is not allowed in the loan's current state. */
public class InvalidLoanTransitionException extends BusinessRuleException {
    public InvalidLoanTransitionException(String action, LoanStatus current) {
        super("Cannot " + action + " a loan that is " + current);
    }
}
