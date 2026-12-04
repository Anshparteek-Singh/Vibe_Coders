package com.campus.loan.ui;

import com.campus.loan.domain.*;
import com.campus.loan.repository.BorrowerRepository;
import com.campus.loan.repository.EquipmentRepository;
import com.campus.loan.service.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Console user interface. Talks only to the service layer (plus SampleData for demo seeding). */
public class ConsoleApp {
    private final EquipmentService equipmentService;
    private final BorrowerService borrowerService;
    private final LoanService loanService;
    private final EquipmentRepository equipmentRepository;
    private final BorrowerRepository borrowerRepository;
    private final AdjustableClock clock;
    private final BufferedReader in;
    private final PrintStream out;

    public ConsoleApp(EquipmentService equipmentService, BorrowerService borrowerService, LoanService loanService,
                      EquipmentRepository equipmentRepository, BorrowerRepository borrowerRepository,
                      AdjustableClock clock, InputStream input, PrintStream output) {
        this.equipmentService = equipmentService;
        this.borrowerService = borrowerService;
        this.loanService = loanService;
        this.equipmentRepository = equipmentRepository;
        this.borrowerRepository = borrowerRepository;
        this.clock = clock;
        this.in = new BufferedReader(new InputStreamReader(input));
        this.out = output;
    }

    public void run() {
        out.println("=== Campus Equipment Loan System ===");
        while (true) {
            printMenu();
            String choice = prompt("Choose an option");
            if (choice == null || choice.equals("0")) {
                out.println("Goodbye.");
                return;
            }
            try {
                dispatch(choice.trim());
            } catch (BusinessRuleException e) {
                out.println("NOT ALLOWED: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        out.println();
        out.println("System date: " + LocalDate.now(clock));
        out.println(" 1) Register equipment          8) Return equipment");
        out.println(" 2) Register borrower           9) Borrower loan history");
        out.println(" 3) Search available equipment 10) Overdue loans");
        out.println(" 4) Request a loan             11) Pending requests");
        out.println(" 5) Approve a loan             12) Load sample data");
        out.println(" 6) Reject a loan              13) Advance system date (demo)");
        out.println(" 7) Check out equipment        14) List all equipment / borrowers");
        out.println(" 0) Exit");
    }

    private void dispatch(String choice) {
        switch (choice) {
            case "1" -> {
                Equipment e = equipmentService.register(prompt("Name"), prompt("Category"));
                out.println("Registered: " + e);
            }
            case "2" -> {
                String name = prompt("Name");
                String email = prompt("Email");
                BorrowerType type = BorrowerType.valueOf(prompt("Type (STUDENT/FACULTY/STAFF)").trim().toUpperCase());
                out.println("Registered: " + borrowerService.register(name, email, type));
            }
            case "3" -> {
                List<Equipment> found = equipmentService.searchAvailable(prompt("Keyword (blank = all)"));
                if (found.isEmpty()) out.println("No available equipment found.");
                found.forEach(e -> out.println("  " + e));
            }
            case "4" -> printLoan("Request created", loanService.requestLoan(prompt("Borrower id"), prompt("Equipment id")));
            case "5" -> printLoan("Approved", loanService.approve(prompt("Loan id")));
            case "6" -> printLoan("Rejected", loanService.reject(prompt("Loan id"), prompt("Reason")));
            case "7" -> printLoan("Checked out", loanService.checkOut(prompt("Loan id")));
            case "8" -> {
                String id = prompt("Loan id");
                boolean damaged = prompt("Damaged? (y/n)").trim().equalsIgnoreCase("y");
                printLoan("Returned", loanService.returnEquipment(id, damaged));
            }
            case "9" -> {
                List<Loan> history = loanService.history(prompt("Borrower id"));
                if (history.isEmpty()) out.println("No loans.");
                history.forEach(l -> out.println("  " + describe(l)));
            }
            case "10" -> {
                List<Loan> overdue = loanService.overdueLoans();
                if (overdue.isEmpty()) out.println("No overdue loans.");
                overdue.forEach(l -> out.println("  " + describe(l)));
            }
            case "11" -> {
                List<Loan> pending = loanService.pendingRequests();
                if (pending.isEmpty()) out.println("No pending requests.");
                pending.forEach(l -> out.println("  " + describe(l)));
            }
            case "12" -> out.println(SampleData.load(equipmentRepository, borrowerRepository)
                    ? "Sample data loaded (EQ-001..EQ-005, BR-S1 student, BR-F1 faculty, BR-T1 staff)."
                    : "Sample data not loaded: the database already contains equipment.");
            case "13" -> {
                int days = Integer.parseInt(prompt("Days to advance").trim());
                clock.advanceDays(days);
                out.println("System date is now " + LocalDate.now(clock) + " (demo only; not persisted).");
            }
            case "14" -> {
                out.println("Equipment:");
                equipmentService.listAll().forEach(e -> out.println("  " + e));
                out.println("Borrowers:");
                borrowerService.listAll().forEach(b -> out.println("  " + b));
            }
            default -> out.println("Unknown option.");
        }
    }

    private void printLoan(String heading, Loan loan) { out.println(heading + ": " + describe(loan)); }

    private String describe(Loan l) {
        StringBuilder sb = new StringBuilder(l.getId()).append(" | ").append(l.getStatus())
                .append(" | borrower ").append(l.getBorrowerId())
                .append(" | equipment ").append(l.getEquipmentId());
        if (l.getDueDate() != null) sb.append(" | due ").append(l.getDueDate());
        if (l.getReturnedOn() != null) sb.append(" | returned ").append(l.getReturnedOn());
        if (l.getRejectionReason() != null) sb.append(" | reason: ").append(l.getRejectionReason());
        if (l.getLateFee().signum() > 0) sb.append(" | late fee $").append(l.getLateFee());
        return sb.toString();
    }

    private String prompt(String label) {
        out.print(label + ": ");
        out.flush();
        try {
            String line = in.readLine();
            return line == null ? null : line.trim();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
