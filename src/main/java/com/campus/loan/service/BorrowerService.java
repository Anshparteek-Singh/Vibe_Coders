package com.campus.loan.service;

import com.campus.loan.domain.Borrower;
import com.campus.loan.domain.BorrowerType;
import com.campus.loan.repository.BorrowerRepository;

import java.util.List;

public class BorrowerService {
    private final BorrowerRepository borrowers;

    public BorrowerService(BorrowerRepository borrowers) { this.borrowers = borrowers; }

    public Borrower register(String name, String email, BorrowerType type) {
        Borrower b = Borrower.register(name, email, type);
        borrowers.save(b);
        return b;
    }

    public List<Borrower> listAll() { return borrowers.findAll(); }
}
