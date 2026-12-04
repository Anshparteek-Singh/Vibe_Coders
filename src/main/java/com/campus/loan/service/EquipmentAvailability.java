package com.campus.loan.service;

import com.campus.loan.domain.Equipment;
import com.campus.loan.repository.LoanRepository;

/**
 * Single place for the availability rule: equipment can be requested only when its status
 * is AVAILABLE and no open loan (requested, approved or checked out) already claims it.
 */
public class EquipmentAvailability {
    private final LoanRepository loans;

    public EquipmentAvailability(LoanRepository loans) { this.loans = loans; }

    public boolean isAvailable(Equipment equipment) {
        return equipment.isAvailable()
                && loans.findByEquipmentId(equipment.getId()).stream().noneMatch(l -> l.isOpen());
    }
}
