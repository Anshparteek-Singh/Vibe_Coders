package com.campus.loan.policy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Students: 2 loans, 7 days, $1.00 per late day, capped at $20.00. */
public class StudentPolicy implements BorrowingPolicy {
    private static final BigDecimal PER_DAY = new BigDecimal("1.00");
    private static final BigDecimal CAP = new BigDecimal("20.00");

    @Override public String name() { return "Student"; }
    @Override public int maxActiveLoans() { return 2; }
    @Override public int loanPeriodDays() { return 7; }

    @Override public BigDecimal calculateLateFee(long daysLate) {
        if (daysLate <= 0) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return PER_DAY.multiply(BigDecimal.valueOf(daysLate)).min(CAP).setScale(2, RoundingMode.HALF_UP);
    }
}
