package com.campus.loan.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Default behaviour: every operation is illegal until a concrete state allows it. */
abstract class AbstractLoanState implements LoanState {
    @Override public void approve(Loan loan) { throw new InvalidLoanTransitionException("approve", status()); }
    @Override public void reject(Loan loan, String reason) { throw new InvalidLoanTransitionException("reject", status()); }
    @Override public void checkOut(Loan loan, LocalDate today, int days) { throw new InvalidLoanTransitionException("check out", status()); }
    @Override public void returnEquipment(Loan loan, LocalDate today, BigDecimal fee) { throw new InvalidLoanTransitionException("return", status()); }
}
