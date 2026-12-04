package com.campus.loan.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** State pattern: the legal transitions of the loan lifecycle. */
class LoanStateTest {
    private static final LocalDate DAY = LocalDate.of(2026, 11, 2);

    private Loan newLoan() { return Loan.request("BR-1", "EQ-1", DAY); }

    @Test
    void happyPathRequestedToReturned() {
        Loan loan = newLoan();
        assertEquals(LoanStatus.REQUESTED, loan.getStatus());
        loan.approve();
        assertEquals(LoanStatus.APPROVED, loan.getStatus());
        loan.checkOut(DAY, 7);
        assertEquals(LoanStatus.CHECKED_OUT, loan.getStatus());
        assertEquals(DAY.plusDays(7), loan.getDueDate());
        loan.returnEquipment(DAY.plusDays(9), new BigDecimal("2.00"));
        assertEquals(LoanStatus.RETURNED, loan.getStatus());
        assertEquals(new BigDecimal("2.00"), loan.getLateFee());
        assertFalse(loan.isOpen());
    }

    @Test
    void rejectedIsTerminal() {
        Loan loan = newLoan();
        loan.reject("No stock");
        assertEquals(LoanStatus.REJECTED, loan.getStatus());
        assertEquals("No stock", loan.getRejectionReason());
        assertThrows(InvalidLoanTransitionException.class, loan::approve);
        assertThrows(InvalidLoanTransitionException.class, () -> loan.checkOut(DAY, 7));
    }

    @Test
    void illegalTransitionsAreRefused() {
        Loan loan = newLoan();
        assertThrows(InvalidLoanTransitionException.class, () -> loan.checkOut(DAY, 7));
        assertThrows(InvalidLoanTransitionException.class, () -> loan.returnEquipment(DAY, BigDecimal.ZERO));
        loan.approve();
        assertThrows(InvalidLoanTransitionException.class, () -> loan.reject("too late"));
    }

    @Test
    void overdueAndDaysLateCalculation() {
        Loan loan = newLoan();
        loan.approve();
        loan.checkOut(DAY, 7);
        assertFalse(loan.isOverdueOn(DAY.plusDays(7)));
        assertTrue(loan.isOverdueOn(DAY.plusDays(8)));
        assertEquals(0, loan.daysLateOn(DAY.plusDays(3)));
        assertEquals(5, loan.daysLateOn(DAY.plusDays(12)));
    }

    @Test
    void restoreRebuildsStateFromPersistedStatus() {
        Loan loan = Loan.restore("LN-1", "BR-1", "EQ-1", LoanStatus.APPROVED, DAY, null, null, null, null, null);
        assertEquals(LoanStatus.APPROVED, loan.getStatus());
        loan.checkOut(DAY, 14);
        assertEquals(LoanStatus.CHECKED_OUT, loan.getStatus());
    }
}
