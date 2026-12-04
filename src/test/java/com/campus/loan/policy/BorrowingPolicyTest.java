package com.campus.loan.policy;

import com.campus.loan.domain.BorrowerType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** Each Strategy implementation applies its own limits, loan period and fee algorithm. */
class BorrowingPolicyTest {
    private final BorrowingPolicyRegistry registry = new BorrowingPolicyRegistry();

    @Test
    void registrySelectsStrategyByBorrowerType() {
        assertInstanceOf(StudentPolicy.class, registry.forType(BorrowerType.STUDENT));
        assertInstanceOf(FacultyPolicy.class, registry.forType(BorrowerType.FACULTY));
        assertInstanceOf(StaffPolicy.class, registry.forType(BorrowerType.STAFF));
    }

    @Test
    void limitsAndPeriodsDifferPerType() {
        assertEquals(2, registry.forType(BorrowerType.STUDENT).maxActiveLoans());
        assertEquals(7, registry.forType(BorrowerType.STUDENT).loanPeriodDays());
        assertEquals(5, registry.forType(BorrowerType.FACULTY).maxActiveLoans());
        assertEquals(30, registry.forType(BorrowerType.FACULTY).loanPeriodDays());
        assertEquals(3, registry.forType(BorrowerType.STAFF).maxActiveLoans());
        assertEquals(14, registry.forType(BorrowerType.STAFF).loanPeriodDays());
    }

    @Test
    void studentFeeIsPerDayAndCapped() {
        BorrowingPolicy p = new StudentPolicy();
        assertEquals(new BigDecimal("0.00"), p.calculateLateFee(0));
        assertEquals(new BigDecimal("4.00"), p.calculateLateFee(4));
        assertEquals(new BigDecimal("20.00"), p.calculateLateFee(500));
    }

    @Test
    void facultyFeeStartsAfterGraceAndIsCapped() {
        BorrowingPolicy p = new FacultyPolicy();
        assertEquals(new BigDecimal("0.00"), p.calculateLateFee(3));
        assertEquals(new BigDecimal("0.50"), p.calculateLateFee(4));
        assertEquals(new BigDecimal("10.00"), p.calculateLateFee(100));
    }

    @Test
    void staffFeeIsPerDayAndCapped() {
        BorrowingPolicy p = new StaffPolicy();
        assertEquals(new BigDecimal("1.50"), p.calculateLateFee(2));
        assertEquals(new BigDecimal("15.00"), p.calculateLateFee(60));
        assertEquals(new BigDecimal("0.00"), p.calculateLateFee(-5));
    }
}
