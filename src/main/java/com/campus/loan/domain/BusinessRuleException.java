package com.campus.loan.domain;

/** Thrown when a business rule rejects an operation (e.g. borrower not eligible). */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) { super(message); }
}
