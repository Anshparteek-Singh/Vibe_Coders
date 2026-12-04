package com.campus.loan.repository;

import com.campus.loan.domain.Equipment;

import java.util.List;
import java.util.Optional;

/** Repository abstraction: the application layer depends on this, never on MongoDB. */
public interface EquipmentRepository {
    void save(Equipment equipment);
    Optional<Equipment> findById(String id);
    List<Equipment> findAll();
}
