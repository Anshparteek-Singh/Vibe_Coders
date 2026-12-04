package com.campus.loan.repository.mongo;

import com.campus.loan.domain.Borrower;
import com.campus.loan.domain.BorrowerType;
import com.campus.loan.repository.BorrowerRepository;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** MongoDB implementation of {@link BorrowerRepository}; collection "borrowers". */
public class MongoBorrowerRepository implements BorrowerRepository {
    private final MongoCollection<Document> collection;

    public MongoBorrowerRepository(MongoDatabase database) {
        this.collection = database.getCollection("borrowers");
    }

    @Override
    public void save(Borrower b) {
        Document doc = new Document("_id", b.getId())
                .append("name", b.getName())
                .append("email", b.getEmail())
                .append("type", b.getType().name());
        collection.replaceOne(Filters.eq("_id", b.getId()), doc, new ReplaceOptions().upsert(true));
    }

    @Override
    public Optional<Borrower> findById(String id) {
        Document d = collection.find(Filters.eq("_id", id)).first();
        return Optional.ofNullable(d).map(MongoBorrowerRepository::fromDocument);
    }

    @Override
    public List<Borrower> findAll() {
        List<Borrower> result = new ArrayList<>();
        for (Document d : collection.find()) result.add(fromDocument(d));
        return result;
    }

    private static Borrower fromDocument(Document d) {
        return new Borrower(d.getString("_id"), d.getString("name"), d.getString("email"),
                BorrowerType.valueOf(d.getString("type")));
    }
}
