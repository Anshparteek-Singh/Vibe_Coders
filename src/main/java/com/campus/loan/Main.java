package com.campus.loan;

import com.campus.loan.policy.BorrowingPolicyRegistry;
import com.campus.loan.repository.BorrowerRepository;
import com.campus.loan.repository.EquipmentRepository;
import com.campus.loan.repository.LoanRepository;
import com.campus.loan.repository.memory.InMemoryBorrowerRepository;
import com.campus.loan.repository.memory.InMemoryEquipmentRepository;
import com.campus.loan.repository.memory.InMemoryLoanRepository;
import com.campus.loan.repository.mongo.MongoBorrowerRepository;
import com.campus.loan.repository.mongo.MongoConnection;
import com.campus.loan.repository.mongo.MongoEquipmentRepository;
import com.campus.loan.repository.mongo.MongoLoanRepository;
import com.campus.loan.service.*;
import com.campus.loan.ui.ConsoleApp;

import java.time.Clock;
import java.util.Arrays;

/**
 * Composition root. Default: MongoDB persistence (MONGODB_URI environment variable).
 * Use {@code --memory} for a throw-away in-memory run (development only).
 */
public class Main {
    public static void main(String[] args) {
        if (Arrays.asList(args).contains("--memory")) {
            System.out.println("[development mode: in-memory storage, nothing is persisted]");
            start(new InMemoryEquipmentRepository(), new InMemoryBorrowerRepository(), new InMemoryLoanRepository());
            return;
        }
        try (MongoConnection connection = MongoConnection.fromEnvironment()) {
            start(new MongoEquipmentRepository(connection.getDatabase()),
                  new MongoBorrowerRepository(connection.getDatabase()),
                  new MongoLoanRepository(connection.getDatabase()));
        } catch (IllegalStateException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }

    static void start(EquipmentRepository equipment, BorrowerRepository borrowers, LoanRepository loans) {
        AdjustableClock clock = new AdjustableClock(Clock.systemDefaultZone());
        EquipmentAvailability availability = new EquipmentAvailability(loans);
        EquipmentService equipmentService = new EquipmentService(equipment, availability);
        BorrowerService borrowerService = new BorrowerService(borrowers);
        LoanService loanService = new LoanService(loans, equipment, borrowers,
                new BorrowingPolicyRegistry(), availability, clock);
        new ConsoleApp(equipmentService, borrowerService, loanService, equipment, borrowers,
                clock, System.in, System.out).run();
    }
}
