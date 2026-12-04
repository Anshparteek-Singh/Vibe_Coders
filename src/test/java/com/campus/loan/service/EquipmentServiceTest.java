package com.campus.loan.service;

import com.campus.loan.domain.*;
import com.campus.loan.repository.memory.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Search/registration behaviour: only genuinely available equipment is offered. */
class EquipmentServiceTest {
    private InMemoryLoanRepository loans;
    private InMemoryEquipmentRepository equipment;
    private EquipmentService service;

    @BeforeEach
    void setUp() {
        loans = new InMemoryLoanRepository();
        equipment = new InMemoryEquipmentRepository();
        service = new EquipmentService(equipment, new EquipmentAvailability(loans));
    }

    @Test
    void registeredEquipmentIsAvailableAndSearchable() {
        Equipment e = service.register("Canon Camera", "Camera");
        assertEquals(EquipmentStatus.AVAILABLE, e.getStatus());
        assertEquals(1, service.searchAvailable("camera").size());
        assertEquals(1, service.searchAvailable("").size());
        assertTrue(service.searchAvailable("laptop").isEmpty());
    }

    @Test
    void searchExcludesEquipmentOnLoanMaintenanceOrRequested() {
        Equipment a = service.register("Laptop A", "Laptop");
        equipment.save(new Equipment("EQ-M", "Laptop B", "Laptop", EquipmentStatus.MAINTENANCE));
        equipment.save(new Equipment("EQ-L", "Laptop C", "Laptop", EquipmentStatus.ON_LOAN));
        Equipment d = service.register("Laptop D", "Laptop");
        loans.save(Loan.request("BR-1", d.getId(), java.time.LocalDate.of(2026, 11, 2))); // pending request

        var found = service.searchAvailable("laptop");
        assertEquals(1, found.size());
        assertEquals(a.getId(), found.get(0).getId());
    }

    @Test
    void registrationRejectsBlankFields() {
        assertThrows(BusinessRuleException.class, () -> service.register(" ", "Laptop"));
        assertThrows(BusinessRuleException.class, () -> service.register("Laptop", ""));
    }
}
