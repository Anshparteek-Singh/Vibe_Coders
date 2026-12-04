package com.campus.loan.repository;

import com.campus.loan.domain.*;
import com.campus.loan.repository.mongo.*;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test against a real MongoDB. Skipped automatically unless MONGODB_URI is set.
 * Uses a separate scratch database (MONGODB_TEST_DATABASE, default "campus_equipment_loans_test")
 * so it never touches the application's data.
 */
class MongoRepositoryIT {
    private static MongoConnection connection;

    @BeforeAll
    static void connect() {
        Assumptions.assumeTrue(System.getenv("MONGODB_URI") != null && !System.getenv("MONGODB_URI").isBlank(),
                "MONGODB_URI not set - skipping MongoDB integration test");
        String testDb = System.getenv().getOrDefault("MONGODB_TEST_DATABASE", "campus_equipment_loans_test");
        connection = MongoConnection.fromEnvironment(testDb);
    }

    @AfterAll
    static void disconnect() {
        if (connection != null) {
            connection.getDatabase().drop();
            connection.close();
        }
    }

    @Test
    void equipmentRoundTrip() {
        MongoEquipmentRepository repo = new MongoEquipmentRepository(connection.getDatabase());
        Equipment e = Equipment.register("Test Laptop", "Laptop");
        repo.save(e);
        e.markOnLoan();
        repo.save(e); // upsert
        assertEquals(EquipmentStatus.ON_LOAN, repo.findById(e.getId()).orElseThrow().getStatus());
        assertTrue(repo.findAll().stream().anyMatch(x -> x.getId().equals(e.getId())));
    }

    @Test
    void borrowerRoundTrip() {
        MongoBorrowerRepository repo = new MongoBorrowerRepository(connection.getDatabase());
        Borrower b = Borrower.register("Test User", "t@x.ca", BorrowerType.FACULTY);
        repo.save(b);
        assertEquals(BorrowerType.FACULTY, repo.findById(b.getId()).orElseThrow().getType());
    }

    @Test
    void loanRoundTripPreservesStateDatesAndFee() {
        MongoLoanRepository repo = new MongoLoanRepository(connection.getDatabase());
        Loan loan = Loan.request("BR-X", "EQ-X", LocalDate.of(2026, 11, 2));
        loan.approve();
        loan.checkOut(LocalDate.of(2026, 11, 3), 7);
        loan.returnEquipment(LocalDate.of(2026, 11, 13), new BigDecimal("3.00"));
        repo.save(loan);

        Loan loaded = repo.findById(loan.getId()).orElseThrow();
        assertEquals(LoanStatus.RETURNED, loaded.getStatus());
        assertEquals(LocalDate.of(2026, 11, 10), loaded.getDueDate());
        assertEquals(new BigDecimal("3.00"), loaded.getLateFee());
        assertEquals(1, repo.findByBorrowerId("BR-X").size());
        assertEquals(1, repo.findByEquipmentId("EQ-X").size());
        assertTrue(repo.findByStatus(LoanStatus.RETURNED).stream().anyMatch(l -> l.getId().equals(loan.getId())));
    }
}
