package com.campus.loan.repository.memory;

import com.campus.loan.domain.Loan;
import com.campus.loan.domain.LoanStatus;
import com.campus.loan.repository.LoanRepository;

import java.util.*;
import java.util.stream.Collectors;

public class InMemoryLoanRepository implements LoanRepository {
    private final Map<String, Loan> store = new LinkedHashMap<>();

    @Override public void save(Loan loan) { store.put(loan.getId(), loan); }
    @Override public Optional<Loan> findById(String id) { return Optional.ofNullable(store.get(id)); }
    @Override public List<Loan> findByBorrowerId(String id) { return filter(l -> l.getBorrowerId().equals(id)); }
    @Override public List<Loan> findByEquipmentId(String id) { return filter(l -> l.getEquipmentId().equals(id)); }
    @Override public List<Loan> findByStatus(LoanStatus s) { return filter(l -> l.getStatus() == s); }
    @Override public List<Loan> findAll() { return new ArrayList<>(store.values()); }

    private List<Loan> filter(java.util.function.Predicate<Loan> p) {
        return store.values().stream().filter(p).collect(Collectors.toList());
    }
}
