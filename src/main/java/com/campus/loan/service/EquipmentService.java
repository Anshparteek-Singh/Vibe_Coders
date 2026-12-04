package com.campus.loan.service;

import com.campus.loan.domain.Equipment;
import com.campus.loan.repository.EquipmentRepository;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Supporting operations: register equipment and search what can be borrowed now. */
public class EquipmentService {
    private final EquipmentRepository equipment;
    private final EquipmentAvailability availability;

    public EquipmentService(EquipmentRepository equipment, EquipmentAvailability availability) {
        this.equipment = equipment;
        this.availability = availability;
    }

    public Equipment register(String name, String category) {
        Equipment e = Equipment.register(name, category);
        equipment.save(e);
        return e;
    }

    /** Equipment that can be requested right now whose name or category contains the keyword (blank = all). */
    public List<Equipment> searchAvailable(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return equipment.findAll().stream()
                .filter(availability::isAvailable)
                .filter(e -> k.isEmpty()
                        || e.getName().toLowerCase(Locale.ROOT).contains(k)
                        || e.getCategory().toLowerCase(Locale.ROOT).contains(k))
                .collect(Collectors.toList());
    }

    public List<Equipment> listAll() { return equipment.findAll(); }
}
