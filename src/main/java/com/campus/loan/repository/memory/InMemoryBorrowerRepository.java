package com.campus.loan.repository.memory;

import com.campus.loan.domain.Borrower;
import com.campus.loan.repository.BorrowerRepository;

import java.util.*;

public class InMemoryBorrowerRepository implements BorrowerRepository {
    private final Map<String, Borrower> store = new LinkedHashMap<>();

    @Override public void save(Borrower b) { store.put(b.getId(), b); }
    @Override public Optional<Borrower> findById(String id) { return Optional.ofNullable(store.get(id)); }
    @Override public List<Borrower> findAll() { return new ArrayList<>(store.values()); }
}
