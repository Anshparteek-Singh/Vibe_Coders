package com.campus.loan.domain;

import java.util.EnumMap;
import java.util.Map;

/** Maps a persisted {@link LoanStatus} to its stateless {@link LoanState} object. */
final class LoanStates {
    private static final Map<LoanStatus, LoanState> STATES = new EnumMap<>(LoanStatus.class);
    static {
        STATES.put(LoanStatus.REQUESTED, new RequestedState());
        STATES.put(LoanStatus.APPROVED, new ApprovedState());
        STATES.put(LoanStatus.CHECKED_OUT, new CheckedOutState());
        STATES.put(LoanStatus.RETURNED, new ReturnedState());
        STATES.put(LoanStatus.REJECTED, new RejectedState());
    }

    private LoanStates() { }

    static LoanState of(LoanStatus status) { return STATES.get(status); }
}
