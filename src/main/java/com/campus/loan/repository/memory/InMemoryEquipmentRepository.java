package com.campus.loan.repository.memory;

import com.campus.loan.domain.Equipment;
import com.campus.loan.repository.EquipmentRepository;

import java.util.*;

/** Non-persistent implementation used by unit tests and the --memory development mode. */
public class InMemoryEquipmentRepository implements EquipmentRepository {
    private final Map<String, Equipment> store = new LinkedHashMap<>();

    @Override public void save(Equipment e) { store.put(e.getId(), e); }
    @Override public Optional<Equipment> findById(String id) { return Optional.ofNullable(store.get(id)); }
    @Override public List<Equipment> findAll() { return new ArrayList<>(store.values()); }
}
