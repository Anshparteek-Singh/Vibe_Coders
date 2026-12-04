package com.campus.loan.ui;

import com.campus.loan.policy.BorrowingPolicyRegistry;
import com.campus.loan.repository.memory.*;
import com.campus.loan.service.*;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Integration smoke test: scripted console input drives UI -> services -> repositories. */
class ConsoleAppTest {
    private String run(String script) {
        var loans = new InMemoryLoanRepository();
        var equipment = new InMemoryEquipmentRepository();
        var borrowers = new InMemoryBorrowerRepository();
        var clock = new AdjustableClock(Clock.fixed(Instant.parse("2026-11-02T10:00:00Z"), ZoneOffset.UTC));
        var availability = new EquipmentAvailability(loans);
        var app = new ConsoleApp(new EquipmentService(equipment, availability), new BorrowerService(borrowers),
                new LoanService(loans, equipment, borrowers, new BorrowingPolicyRegistry(), availability, clock),
                equipment, borrowers, clock,
                new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)), sink());
        app.run();
        return lastOutput.toString(StandardCharsets.UTF_8);
    }

    private final ByteArrayOutputStream lastOutput = new ByteArrayOutputStream();

    private PrintStream sink() { return new PrintStream(lastOutput, true, StandardCharsets.UTF_8); }

    @Test
    void sampleDataSearchRequestAndDuplicateRequestRejected() {
        // Loan ids are random, so this script only uses paths that do not need a generated loan id.
        String out = run(String.join("\n",
                "12",              // load sample data
                "3", "camera",     // search
                "4", "BR-S1", "EQ-003", // request
                "11",              // pending requests
                "4", "BR-F1", "EQ-003", // same equipment again -> rejected
                "0", ""));
        assertTrue(out.contains("Sample data loaded"));
        assertTrue(out.contains("Canon DSLR Camera"));
        assertTrue(out.contains("Request created"));
        assertTrue(out.contains("REQUESTED"));
        assertTrue(out.contains("NOT ALLOWED: Equipment EQ-003 is not available"));
        assertTrue(out.contains("Goodbye."));
    }
}
