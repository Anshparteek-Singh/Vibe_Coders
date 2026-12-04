package com.campus.loan.service;

import com.campus.loan.domain.*;
import com.campus.loan.repository.BorrowerRepository;
import com.campus.loan.repository.EquipmentRepository;

/** Idempotent demo data with fixed ids so the demo is easy to type. */
public final class SampleData {
    private SampleData() { }

    /** @return true if data was loaded, false if the database already contained equipment. */
    public static boolean load(EquipmentRepository equipment, BorrowerRepository borrowers) {
        if (!equipment.findAll().isEmpty()) return false;
        equipment.save(new Equipment("EQ-001", "Dell Laptop", "Laptop", EquipmentStatus.AVAILABLE));
        equipment.save(new Equipment("EQ-002", "Epson Projector", "Projector", EquipmentStatus.AVAILABLE));
        equipment.save(new Equipment("EQ-003", "Canon DSLR Camera", "Camera", EquipmentStatus.AVAILABLE));
        equipment.save(new Equipment("EQ-004", "Arduino Kit", "Electronics", EquipmentStatus.AVAILABLE));
        equipment.save(new Equipment("EQ-005", "Tripod", "Camera", EquipmentStatus.AVAILABLE));
        if (borrowers.findAll().isEmpty()) {
            borrowers.save(new Borrower("BR-S1", "Alice Student", "alice@campus.example", BorrowerType.STUDENT));
            borrowers.save(new Borrower("BR-F1", "Dr. Brown", "brown@campus.example", BorrowerType.FACULTY));
            borrowers.save(new Borrower("BR-T1", "Chen Staff", "chen@campus.example", BorrowerType.STAFF));
        }
        return true;
    }
}
