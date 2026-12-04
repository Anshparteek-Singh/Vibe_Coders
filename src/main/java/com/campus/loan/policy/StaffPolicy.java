package com.campus.loan.policy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Staff: 3 loans, 14 days, $0.75 per late day, capped at $15.00. */
public class StaffPolicy implements BorrowingPolicy {
    private static final BigDecimal PER_DAY = new BigDecimal("0.75");
    private static final BigDecimal CAP = new BigDecimal("15.00");

    @Override public String name() { return "Staff"; }
    @Override public int maxActiveLoans() { return 3; }
    @Override public int loanPeriodDays() { return 14; }

    @Override public BigDecimal calculateLateFee(long daysLate) {
        if (daysLate <= 0) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return PER_DAY.multiply(BigDecimal.valueOf(daysLate)).min(CAP).setScale(2, RoundingMode.HALF_UP);
    }
}
