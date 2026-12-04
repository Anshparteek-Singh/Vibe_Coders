package com.campus.loan.repository.mongo;

import com.campus.loan.domain.Loan;
import com.campus.loan.domain.LoanStatus;
import com.campus.loan.repository.LoanRepository;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** MongoDB implementation of {@link LoanRepository}; collection "loans". Dates are stored as ISO-8601 strings. */
public class MongoLoanRepository implements LoanRepository {
    private final MongoCollection<Document> collection;

    public MongoLoanRepository(MongoDatabase database) {
        this.collection = database.getCollection("loans");
    }

    @Override
    public void save(Loan l) {
        Document doc = new Document("_id", l.getId())
                .append("borrowerId", l.getBorrowerId())
                .append("equipmentId", l.getEquipmentId())
                .append("status", l.getStatus().name())
                .append("requestedOn", str(l.getRequestedOn()))
                .append("checkedOutOn", str(l.getCheckedOutOn()))
                .append("dueDate", str(l.getDueDate()))
                .append("returnedOn", str(l.getReturnedOn()))
                .append("rejectionReason", l.getRejectionReason())
                .append("lateFee", l.getLateFee().toPlainString());
        collection.replaceOne(Filters.eq("_id", l.getId()), doc, new ReplaceOptions().upsert(true));
    }

    @Override
    public Optional<Loan> findById(String id) {
        Document d = collection.find(Filters.eq("_id", id)).first();
        return Optional.ofNullable(d).map(MongoLoanRepository::fromDocument);
    }

    @Override public List<Loan> findByBorrowerId(String id) { return query(Filters.eq("borrowerId", id)); }
    @Override public List<Loan> findByEquipmentId(String id) { return query(Filters.eq("equipmentId", id)); }
    @Override public List<Loan> findByStatus(LoanStatus s) { return query(Filters.eq("status", s.name())); }

    @Override
    public List<Loan> findAll() {
        List<Loan> result = new ArrayList<>();
        for (Document d : collection.find()) result.add(fromDocument(d));
        return result;
    }

    private List<Loan> query(Bson filter) {
        List<Loan> result = new ArrayList<>();
        for (Document d : collection.find(filter)) result.add(fromDocument(d));
        return result;
    }

    private static String str(LocalDate d) { return d == null ? null : d.toString(); }

    private static LocalDate date(String s) { return s == null ? null : LocalDate.parse(s); }

    private static Loan fromDocument(Document d) {
        String fee = d.getString("lateFee");
        return Loan.restore(d.getString("_id"), d.getString("borrowerId"), d.getString("equipmentId"),
                LoanStatus.valueOf(d.getString("status")), date(d.getString("requestedOn")),
                date(d.getString("checkedOutOn")), date(d.getString("dueDate")), date(d.getString("returnedOn")),
                d.getString("rejectionReason"), fee == null ? BigDecimal.ZERO : new BigDecimal(fee));
    }
}
