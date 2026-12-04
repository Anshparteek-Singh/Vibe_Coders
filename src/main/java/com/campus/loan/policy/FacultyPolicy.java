package com.campus.loan.policy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Faculty: 5 loans, 30 days, 3-day grace period, then $0.50 per day, capped at $10.00. */
public class FacultyPolicy implements BorrowingPolicy {
    private static final long GRACE_DAYS = 3;
    private static final BigDecimal PER_DAY = new BigDecimal("0.50");
    private static final BigDecimal CAP = new BigDecimal("10.00");

    @Override public String name() { return "Faculty"; }
    @Override public int maxActiveLoans() { return 5; }
    @Override public int loanPeriodDays() { return 30; }

    @Override public BigDecimal calculateLateFee(long daysLate) {
        long chargeable = daysLate - GRACE_DAYS;
        if (chargeable <= 0) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return PER_DAY.multiply(BigDecimal.valueOf(chargeable)).min(CAP).setScale(2, RoundingMode.HALF_UP);
    }
}
