package com.campus.loan.repository;

import com.campus.loan.domain.Borrower;

import java.util.List;
import java.util.Optional;

public interface BorrowerRepository {
    void save(Borrower borrower);
    Optional<Borrower> findById(String id);
    List<Borrower> findAll();
}
