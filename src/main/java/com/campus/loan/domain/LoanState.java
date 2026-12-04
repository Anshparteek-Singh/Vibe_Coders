package com.campus.loan.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * State pattern: one implementation per lifecycle state. A state decides which
 * operations are legal and performs the transition on the {@link Loan} context.
 */
public interface LoanState {
    LoanStatus status();
    void approve(Loan loan);
    void reject(Loan loan, String reason);
    void checkOut(Loan loan, LocalDate today, int loanPeriodDays);
    void returnEquipment(Loan loan, LocalDate today, BigDecimal lateFee);
}
