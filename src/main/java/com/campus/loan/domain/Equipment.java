package com.campus.loan.domain;

import java.util.Objects;

/** A loanable item (laptop, projector, camera...). */
public class Equipment {
    private final String id;
    private final String name;
    private final String category;
    private EquipmentStatus status;

    public Equipment(String id, String name, String category, EquipmentStatus status) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.category = requireText(category, "category");
        this.status = Objects.requireNonNull(status, "status");
    }

    public static Equipment register(String name, String category) {
        return new Equipment(Ids.next("EQ"), name, category, EquipmentStatus.AVAILABLE);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public EquipmentStatus getStatus() { return status; }

    public boolean isAvailable() { return status == EquipmentStatus.AVAILABLE; }

    public void markOnLoan() {
        if (!isAvailable()) {
            throw new BusinessRuleException("Equipment " + id + " is not available (status " + status + ")");
        }
        status = EquipmentStatus.ON_LOAN;
    }

    public void markAvailable() { status = EquipmentStatus.AVAILABLE; }

    public void sendToMaintenance() { status = EquipmentStatus.MAINTENANCE; }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException("Equipment " + field + " must not be empty");
        }
        return value.trim();
    }

    @Override
    public String toString() { return id + " " + name + " [" + category + "] " + status; }
}
