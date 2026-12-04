package com.campus.loan.policy;

import com.campus.loan.domain.BorrowerType;

import java.util.EnumMap;
import java.util.Map;

/** Selects the {@link BorrowingPolicy} strategy for a borrower type. */
public class BorrowingPolicyRegistry {
    private final Map<BorrowerType, BorrowingPolicy> policies = new EnumMap<>(BorrowerType.class);

    public BorrowingPolicyRegistry() {
        policies.put(BorrowerType.STUDENT, new StudentPolicy());
        policies.put(BorrowerType.FACULTY, new FacultyPolicy());
        policies.put(BorrowerType.STAFF, new StaffPolicy());
    }

    public BorrowingPolicy forType(BorrowerType type) { return policies.get(type); }
}
