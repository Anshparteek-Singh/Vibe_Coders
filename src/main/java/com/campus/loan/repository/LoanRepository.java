package com.campus.loan.repository;

import com.campus.loan.domain.Loan;
import com.campus.loan.domain.LoanStatus;

import java.util.List;
import java.util.Optional;

public interface LoanRepository {
    void save(Loan loan);
    Optional<Loan> findById(String id);
    List<Loan> findByBorrowerId(String borrowerId);
    List<Loan> findByEquipmentId(String equipmentId);
    List<Loan> findByStatus(LoanStatus status);
    List<Loan> findAll();
}
